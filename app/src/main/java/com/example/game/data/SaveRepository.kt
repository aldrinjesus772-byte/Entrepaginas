package com.example.game.data

import android.content.Context
import android.net.Uri
import com.example.game.model.CustomMemoryOverride
import com.example.game.model.MemoryPhoto
import com.example.game.model.ProgressStats
import com.example.game.model.SaveState
import com.example.game.model.SecretItem
import com.example.game.model.ShaderPreset
import com.example.game.model.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

class SaveRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<SaveState> = _state.asStateFlow()

    private fun loadState(): SaveState {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return SaveState()
        return runCatching {
            val obj = JSONObject(raw)
            val unlocked = obj.optJSONArray("unlockedZones")?.toStringSet()
                ?.map { ZoneId.fromKey(it) }
                ?.toSet()
                ?.ifEmpty { setOf(ZoneId.CASA) }
                ?: setOf(ZoneId.CASA)

            val customMap = mutableMapOf<String, CustomMemoryOverride>()
            val customObj = obj.optJSONObject("customMemories")
            if (customObj != null) {
                val keys = customObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val item = customObj.optJSONObject(key) ?: continue
                    customMap[key] = CustomMemoryOverride(
                        title = item.optString("title").takeIf { it.isNotBlank() },
                        dateLabel = item.optString("dateLabel").takeIf { it.isNotBlank() },
                        message = item.optString("message").takeIf { it.isNotBlank() },
                        customImagePath = item.optString("customImagePath").takeIf { it.isNotBlank() }
                    )
                }
            }

            SaveState(
                currentZone = ZoneId.fromKey(obj.optString("currentZone", ZoneId.CASA.key)),
                unlockedZones = unlocked,
                foundPhotoIds = obj.optJSONArray("foundPhotoIds")?.toStringSet() ?: emptySet(),
                foundFragmentIds = obj.optJSONArray("foundFragmentIds")?.toStringSet() ?: emptySet(),
                reconstructedIds = obj.optJSONArray("reconstructedIds")?.toStringSet() ?: emptySet(),
                foundSecretIds = obj.optJSONArray("foundSecretIds")?.toStringSet() ?: emptySet(),
                prologueCompleted = obj.optBoolean("prologueCompleted", false),
                storyCompleted = obj.optBoolean("storyCompleted", false),
                activatedSwitches = obj.optJSONArray("activatedSwitches")?.toStringSet() ?: emptySet(),
                customMemories = customMap,
                shaderPreset = ShaderPreset.fromKey(obj.optString("shaderPreset", ShaderPreset.BIT_16.key))
            )
        }.getOrDefault(SaveState())
    }

    private fun persist(newState: SaveState) {
        _state.value = newState
        val obj = JSONObject().apply {
            put("currentZone", newState.currentZone.key)
            put("unlockedZones", JSONArray(newState.unlockedZones.map { it.key }))
            put("foundPhotoIds", JSONArray(newState.foundPhotoIds.toList()))
            put("foundFragmentIds", JSONArray(newState.foundFragmentIds.toList()))
            put("reconstructedIds", JSONArray(newState.reconstructedIds.toList()))
            put("foundSecretIds", JSONArray(newState.foundSecretIds.toList()))
            put("prologueCompleted", newState.prologueCompleted)
            put("storyCompleted", newState.storyCompleted)
            put("activatedSwitches", JSONArray(newState.activatedSwitches.toList()))
            put("shaderPreset", newState.shaderPreset.key)
            val customObj = JSONObject()
            newState.customMemories.forEach { (id, override) ->
                customObj.put(
                    id,
                    JSONObject().apply {
                        override.title?.let { put("title", it) }
                        override.dateLabel?.let { put("dateLabel", it) }
                        override.message?.let { put("message", it) }
                        override.customImagePath?.let { put("customImagePath", it) }
                    }
                )
            }
            put("customMemories", customObj)
        }
        prefs.edit().putString(KEY_SAVE_JSON, obj.toString()).apply()
    }

    fun getState(): SaveState = _state.value

    fun resetJourney(keepCustomizations: Boolean = true) {
        val current = _state.value
        persist(
            SaveState(
                customMemories = if (keepCustomizations) current.customMemories else emptyMap(),
                shaderPreset = current.shaderPreset
            )
        )
    }

    fun setCurrentZone(zoneId: ZoneId) {
        val current = _state.value
        persist(
            current.copy(
                currentZone = zoneId,
                unlockedZones = current.unlockedZones + zoneId
            )
        )
    }

    fun setShaderPreset(preset: ShaderPreset) {
        persist(_state.value.copy(shaderPreset = preset))
    }

    fun markPrologueCompleted() {
        val current = _state.value
        if (!current.prologueCompleted) {
            persist(
                current.copy(
                    prologueCompleted = true,
                    unlockedZones = current.unlockedZones + ZoneId.FOTOGRAFIAS
                )
            )
        }
    }

    fun markStoryCompleted() {
        val current = _state.value
        persist(
            current.copy(
                storyCompleted = true,
                foundPhotoIds = current.foundPhotoIds + "mem-final-hidden"
            )
        )
    }

    fun activateSwitch(switchId: String): Boolean {
        val current = _state.value
        if (switchId in current.activatedSwitches) return false
        persist(current.copy(activatedSwitches = current.activatedSwitches + switchId))
        return true
    }

    fun isSwitchActivated(switchId: String): Boolean = switchId in _state.value.activatedSwitches

    fun collectPhoto(memoryId: String): MemoryPhoto? {
        val current = _state.value
        if (memoryId in current.foundPhotoIds) return null
        val mem = getMemoryById(memoryId) ?: return null
        persist(current.copy(foundPhotoIds = current.foundPhotoIds + memoryId))
        return mem
    }

    fun hasPhoto(memoryId: String): Boolean = memoryId in _state.value.foundPhotoIds

    data class FragmentResult(
        val added: Boolean,
        val reconstructedMemory: MemoryPhoto?,
        val countForMemory: Int
    )

    fun collectFragment(fragmentId: String, memoryId: String, needed: Int = 2): FragmentResult {
        val current = _state.value
        if (fragmentId in current.foundFragmentIds) {
            return FragmentResult(false, null, needed)
        }
        val nextFragments = current.foundFragmentIds + fragmentId
        val prefix = "frag-${memoryId.removePrefix("mem-")}"
        val count = nextFragments.count { it.startsWith(prefix) }
        var reconstructed: MemoryPhoto? = null
        var nextReconstructed = current.reconstructedIds
        var nextPhotos = current.foundPhotoIds
        if (count >= needed && memoryId !in current.reconstructedIds) {
            nextReconstructed = current.reconstructedIds + memoryId
            nextPhotos = current.foundPhotoIds + memoryId
            reconstructed = getMemoryById(memoryId)
        }
        persist(
            current.copy(
                foundFragmentIds = nextFragments,
                reconstructedIds = nextReconstructed,
                foundPhotoIds = nextPhotos
            )
        )
        return FragmentResult(true, reconstructed, count)
    }

    fun hasFragment(fragmentId: String): Boolean = fragmentId in _state.value.foundFragmentIds

    fun isMemoryReconstructed(memoryId: String): Boolean = memoryId in _state.value.reconstructedIds

    fun collectSecret(secretId: String): SecretItem? {
        val current = _state.value
        if (secretId in current.foundSecretIds) return null
        val secret = GameContent.secrets.find { it.id == secretId } ?: return null
        persist(current.copy(foundSecretIds = current.foundSecretIds + secretId))
        return secret
    }

    fun getAllMemories(): List<MemoryPhoto> {
        val overrides = _state.value.customMemories
        return GameContent.memories.map { mem ->
            val ov = overrides[mem.id]
            if (ov == null) mem else mem.copy(
                title = ov.title ?: mem.title,
                dateLabel = ov.dateLabel ?: mem.dateLabel,
                message = ov.message ?: mem.message,
                customImagePath = ov.customImagePath ?: mem.customImagePath
            )
        }
    }

    fun getMemoryById(id: String): MemoryPhoto? = getAllMemories().find { it.id == id }

    fun updateCustomMemory(
        memoryId: String,
        title: String? = null,
        dateLabel: String? = null,
        message: String? = null,
        customImagePath: String? = null
    ) {
        val current = _state.value
        val existing = current.customMemories[memoryId] ?: CustomMemoryOverride()
        val updated = existing.copy(
            title = title ?: existing.title,
            dateLabel = dateLabel ?: existing.dateLabel,
            message = message ?: existing.message,
            customImagePath = customImagePath ?: existing.customImagePath
        )
        persist(current.copy(customMemories = current.customMemories + (memoryId to updated)))
    }

    fun saveCustomPhotoFromUri(memoryId: String, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "custom_memories").apply { mkdirs() }
            val outFile = File(dir, "${memoryId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            updateCustomMemory(memoryId = memoryId, customImagePath = outFile.absolutePath)
            outFile.absolutePath
        }.getOrNull()
    }

    fun getStats(saveState: SaveState = _state.value): ProgressStats {
        val photosTotal = GameContent.memories.size
        val secretsTotal = GameContent.secrets.size
        val reconstructedTotal = GameContent.memories.count { it.isReconstructed }
        val photosFound = saveState.foundPhotoIds.size
        val secretsFound = saveState.foundSecretIds.size
        val reconstructedFound = saveState.reconstructedIds.size
        val total = photosTotal + secretsTotal
        val percent = (((photosFound + secretsFound).toFloat() / total.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
        return ProgressStats(
            photosFound = photosFound,
            photosTotal = photosTotal,
            secretsFound = secretsFound,
            secretsTotal = secretsTotal,
            reconstructedFound = reconstructedFound,
            reconstructedTotal = reconstructedTotal,
            completionPercent = percent
        )
    }

    private fun JSONArray.toStringSet(): Set<String> {
        val set = mutableSetOf<String>()
        for (i in 0 until length()) {
            val v = optString(i)
            if (v.isNotEmpty()) set.add(v)
        }
        return set
    }

    companion object {
        private const val PREFS_NAME = "entre_paginas_jesus_wes_v1"
        private const val KEY_SAVE_JSON = "save_state_json"
    }
}
