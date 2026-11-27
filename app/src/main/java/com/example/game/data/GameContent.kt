package com.example.game.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.game.model.FragmentSpawn
import com.example.game.model.KittenAnimState
import com.example.game.model.MemoryPhoto
import com.example.game.model.MicroMemoryType
import com.example.game.model.PhotoSpawn
import com.example.game.model.PlatformDef
import com.example.game.model.PlatformStyle
import com.example.game.model.PortalDef
import com.example.game.model.PropDef
import com.example.game.model.PropInteraction
import com.example.game.model.PropKind
import com.example.game.model.PushableDef
import com.example.game.model.PushableKind
import com.example.game.model.SecretItem
import com.example.game.model.ZoneId
import com.example.game.model.ZoneLayout
import com.example.game.model.ZoneTheme

object GameContent {

    val zoneThemes: Map<ZoneId, ZoneTheme> = mapOf(
        ZoneId.CASA to ZoneTheme(
            id = ZoneId.CASA,
            title = "Zona 1 · La Casa",
            shortTitle = "La Casa",
            subtitle = "Una tarde tranquila mientras Jesús y Wes están de viaje",
            skyBandColors = listOf(Color(0xFFD69A87), Color(0xFFE5AE94), Color(0xFFF2C8A8), Color(0xFFF8DBBA)),
            accentColor = Color(0xFFE591A3),
            floorColor = Color(0xFF9C694C),
            floorTopColor = Color(0xFFC99269),
            floorHighlight = Color(0xFFE8BC90),
            floorLine = Color(0xFF6B4435),
            platformColor = Color(0xFFC8916A),
            platformBorder = Color(0xFF5A3B38),
            particleColor = Color(0xFFFFF3D4)
        ),
        ZoneId.FOTOGRAFIAS to ZoneTheme(
            id = ZoneId.FOTOGRAFIAS,
            title = "Zona 2 · El Mundo de las Fotografías",
            shortTitle = "Fotografías",
            subtitle = "Páginas sueltas suspendidas entre nubes lavanda",
            skyBandColors = listOf(Color(0xFF6B5C9E), Color(0xFF937AB5), Color(0xFFC898C0), Color(0xFFF2C1B8)),
            accentColor = Color(0xFFF29CAE),
            floorColor = Color(0xFF7B6378),
            floorTopColor = Color(0xFF8AA876),
            floorHighlight = Color(0xFFB3CC8E),
            floorLine = Color(0xFF4F384A),
            platformColor = Color(0xFFFDF2DF),
            platformBorder = Color(0xFF6E5368),
            particleColor = Color(0xFFFFEAB0)
        ),
        ZoneId.DIFICILES to ZoneTheme(
            id = ZoneId.DIFICILES,
            title = "Zona 3 · Los Recuerdos Difíciles",
            shortTitle = "Recuerdos Difíciles",
            subtitle = "Días de lluvia que también forman parte de nuestra historia",
            skyBandColors = listOf(Color(0xFF3E3B59), Color(0xFF534F73), Color(0xFF6B678C), Color(0xFF8783A3)),
            accentColor = Color(0xFFB4A9E5),
            floorColor = Color(0xFF474463),
            floorTopColor = Color(0xFF6D6A8A),
            floorHighlight = Color(0xFF9F9CBF),
            floorLine = Color(0xFF2D2A42),
            platformColor = Color(0xFF797696),
            platformBorder = Color(0xFF3B3852),
            particleColor = Color(0xFFD6D2F0),
            isRainy = true
        ),
        ZoneId.FELICES to ZoneTheme(
            id = ZoneId.FELICES,
            title = "Zona 4 · Los Recuerdos Felices",
            shortTitle = "Recuerdos Felices",
            subtitle = "Un jardín luminoso de rosas, risas y promesas en voz baja",
            skyBandColors = listOf(Color(0xFF8E8BC7), Color(0xFFBFA1CC), Color(0xFFECC1C5), Color(0xFFFCE2B8)),
            accentColor = Color(0xFFF29CAE),
            floorColor = Color(0xFF8C7362),
            floorTopColor = Color(0xFF8FB078),
            floorHighlight = Color(0xFFC7DF9B),
            floorLine = Color(0xFF5C4B42),
            platformColor = Color(0xFFF8E8D4),
            platformBorder = Color(0xFF6F564F),
            particleColor = Color(0xFFFFF0BC)
        ),
        ZoneId.ULTIMO to ZoneTheme(
            id = ZoneId.ULTIMO,
            title = "Zona 5 · El Último Recuerdo",
            shortTitle = "El Último Recuerdo",
            subtitle = "El camino de regreso bajo estrellas antes de que gire la llave",
            skyBandColors = listOf(Color(0xFF362A54), Color(0xFF67477A), Color(0xFFB5728E), Color(0xFFEBA599), Color(0xFFFCD6A7)),
            accentColor = Color(0xFFF5B67C),
            floorColor = Color(0xFF59435A),
            floorTopColor = Color(0xFFAE8376),
            floorHighlight = Color(0xFFF5C9A8),
            floorLine = Color(0xFF372738),
            platformColor = Color(0xFFF7E7D2),
            platformBorder = Color(0xFF5D4150),
            particleColor = Color(0xFFFFE5A6)
        )
    )

    val memories: List<MemoryPhoto> = listOf(
        MemoryPhoto(
            id = "mem-casa-1",
            order = 1,
            zone = ZoneId.CASA,
            title = "Dos tazas en la mesa",
            dateLabel = "Una tarde cualquiera",
            message = "Probablemente para cualquier otra persona fue un día normal. Para nosotros terminó convirtiéndose en uno de esos días que no queremos olvidar.",
            bundledDrawableRes = R.drawable.memory_first_afternoon,
            artworkPreset = "mugs"
        ),
        MemoryPhoto(
            id = "mem-casa-2",
            order = 2,
            zone = ZoneId.CASA,
            title = "El día en que llegaron las llaves",
            dateLabel = "Nuestro primer hogar",
            message = "Todavía había cajas sin abrir en el pasillo y ya sabíamos exactamente dónde íbamos a sentarnos a tomar café cada mañana.",
            artworkPreset = "first-keys"
        ),
        MemoryPhoto(
            id = "mem-fotos-1",
            order = 3,
            zone = ZoneId.FOTOGRAFIAS,
            title = "Película a medias en el sofá",
            dateLabel = "Viernes por la noche",
            message = "Nunca recordamos cómo terminaba la película, pero sí cómo nos reímos tratando de no despertar a la gatita que dormía entre los dos.",
            artworkPreset = "sofa-movie"
        ),
        MemoryPhoto(
            id = "mem-fotos-2",
            order = 4,
            zone = ZoneId.FOTOGRAFIAS,
            title = "Cocinar tarde y sin receta",
            dateLabel = "Un martes improvisado",
            message = "Wes medía todo al ojo y Jesús probaba antes de tiempo. Al final quedó mejor que cualquier restaurante, quizá porque estábamos juntos.",
            artworkPreset = "kitchen-midnight"
        ),
        MemoryPhoto(
            id = "mem-fotos-3",
            order = 5,
            zone = ZoneId.FOTOGRAFIAS,
            title = "La ventana del tren",
            dateLabel = "Escapada de fin de semana",
            message = "Dos auriculares compartidos, paisajes borrosos pasando rápido y la sensación tranquila de que no hacía falta decir nada para estar bien.",
            artworkPreset = "train-window"
        ),
        MemoryPhoto(
            id = "mem-fotos-4",
            order = 6,
            zone = ZoneId.FOTOGRAFIAS,
            title = "La librería pequeña de la esquina",
            dateLabel = "Sábado de otoño",
            message = "Entramos solo a mirar cinco minutos y salimos una hora después con libros prestados, recomendaciones mutuas y las manos tibias.",
            artworkPreset = "bookshop"
        ),
        MemoryPhoto(
            id = "mem-fotos-secret",
            order = 7,
            zone = ZoneId.FOTOGRAFIAS,
            title = "Foto borrosa desde el suelo",
            dateLabel = "Recuerdo secreto",
            message = "Alguien dejó el teléfono apoyado demasiado bajo y la gatita decidió que era su turno de salir en primer plano.",
            artworkPreset = "kitten-adoption",
            isSecretPhoto = true
        ),
        MemoryPhoto(
            id = "mem-dif-1",
            order = 8,
            zone = ZoneId.DIFICILES,
            title = "Caminar bajo la lluvia",
            dateLabel = "Un día gris",
            message = "También tuvimos momentos difíciles, pero forman parte de nuestra historia. Ese día aprendimos que un solo paraguas alcanza si caminamos cerca.",
            bundledDrawableRes = R.drawable.memory_rainy_walk,
            artworkPreset = "rainy-walk",
            isReconstructed = true,
            fragmentCount = 2
        ),
        MemoryPhoto(
            id = "mem-dif-2",
            order = 9,
            zone = ZoneId.DIFICILES,
            title = "La conversación en voz baja",
            dateLabel = "Cuando tocó escucharnos",
            message = "No siempre es fácil decir lo que duele sin miedo. Pero quedarnos en la mesa hasta entendernos nos volvió más honestos y más fuertes.",
            artworkPreset = "quiet-talk",
            isReconstructed = true,
            fragmentCount = 2
        ),
        MemoryPhoto(
            id = "mem-dif-3",
            order = 10,
            zone = ZoneId.DIFICILES,
            title = "Un té caliente a medianoche",
            dateLabel = "Después del cansancio",
            message = "Había días en los que el mundo pesaba demasiado. Bastaba una taza caliente sin preguntas para recordar que no estábamos solos.",
            artworkPreset = "stovetop-tea",
            isReconstructed = true,
            fragmentCount = 2
        ),
        MemoryPhoto(
            id = "mem-dif-4",
            order = 11,
            zone = ZoneId.DIFICILES,
            title = "Cuando vuelve a salir la luz",
            dateLabel = "Al día siguiente",
            message = "Querer de verdad no es no equivocarse nunca; es elegir volver a intentarlo, aprender a cuidar mejor y seguir caminando del mismo lado.",
            artworkPreset = "after-storm",
            isReconstructed = true,
            fragmentCount = 2
        ),
        MemoryPhoto(
            id = "mem-fel-1",
            order = 12,
            zone = ZoneId.FELICES,
            title = "Luces en la terraza al atardecer",
            dateLabel = "Nuestro atardecer favorito",
            message = "Colgamos esas luces pensando que era solo un detalle pequeño. Terminó siendo el rincón donde planeamos casi toda nuestra vida juntos.",
            bundledDrawableRes = R.drawable.memory_golden_evening,
            artworkPreset = "golden-balcony",
            microMemoryType = MicroMemoryType.TERRACE_LIGHTS
        ),
        MemoryPhoto(
            id = "mem-fel-2",
            order = 13,
            zone = ZoneId.FELICES,
            title = "Brindis de café por la mañana",
            dateLabel = "Domingo sin alarma",
            message = "Chocar las tazas antes de hablar siquiera. Si existiera una medida exacta de la felicidad, probablemente sonaría así.",
            bundledDrawableRes = R.drawable.memory_coffee,
            artworkPreset = "mugs",
            microMemoryType = MicroMemoryType.COFFEE_CLINK
        ),
        MemoryPhoto(
            id = "mem-fel-3",
            order = 14,
            zone = ZoneId.FELICES,
            title = "Pequeñas notas escondidas",
            dateLabel = "Mensajes entre libros",
            message = "A veces aparecía una nota en una mochila, junto a la taza o dentro de un cuaderno. Pequeñas formas de decir «estoy pensando en ti».",
            artworkPreset = "letters",
            microMemoryType = MicroMemoryType.STARLIGHT_NOTES
        ),
        MemoryPhoto(
            id = "mem-fel-4",
            order = 15,
            zone = ZoneId.FELICES,
            title = "El día que llegaste a nuestra familia",
            dateLabel = "Tres en casa",
            message = "Desde la primera noche te subiste a la manta como si esa casa siempre hubiera sido tuya. Y tenías razón: contigo el hogar quedó completo.",
            artworkPreset = "sunday-nap"
        ),
        MemoryPhoto(
            id = "mem-fel-secret",
            order = 16,
            zone = ZoneId.FELICES,
            title = "Pastel improvisado con una vela",
            dateLabel = "Recuerdo secreto",
            message = "No hacía falta una fiesta enorme; solo una vela torcida, dos deseos parecidos y una gatita mirando fijamente la crema.",
            artworkPreset = "birthday-cake",
            isSecretPhoto = true
        ),
        MemoryPhoto(
            id = "mem-ultimo-1",
            order = 17,
            zone = ZoneId.ULTIMO,
            title = "De vuelta a casa",
            dateLabel = "Justo ahora",
            message = "Esta fotografía no es del pasado. Muestra a Jesús y a Wes caminando con sus maletas de regreso a casa… y trayendo un pequeño juguete nuevo.",
            artworkPreset = "coming-home"
        ),
        MemoryPhoto(
            id = "mem-final-hidden",
            order = 18,
            zone = ZoneId.ULTIMO,
            title = "Frente al portal de los recuerdos",
            dateLabel = "Una página nueva",
            message = "Gracias por dejarme formar parte de su historia.",
            bundledDrawableRes = R.drawable.memory_portal_final,
            artworkPreset = "portal-kitten",
            isFinalHiddenPage = true
        )
    )

    val secrets: List<SecretItem> = listOf(
        SecretItem(
            id = "sec-casa-box",
            zone = ZoneId.CASA,
            title = "La caja perfecta",
            note = "La gatita ha encontrado su verdadera casa. Ni el sillón más caro compite con una caja de cartón tibia.",
            kind = "box"
        ),
        SecretItem(
            id = "sec-casa-nap",
            zone = ZoneId.CASA,
            title = "Siesta en la cama grande",
            note = "Probablemente el lugar más importante de toda la casa. Todavía huele a las mañanas de Jesús y Wes.",
            kind = "nap"
        ),
        SecretItem(
            id = "sec-fotos-alcove",
            zone = ZoneId.FOTOGRAFIAS,
            title = "El escondite detrás de la página",
            note = "Una fotografía borrosa que nadie se atrevió a borrar porque hacía reír demasiado a Wes.",
            kind = "alcove"
        ),
        SecretItem(
            id = "sec-fotos-box",
            zone = ZoneId.FOTOGRAFIAS,
            title = "Caja flotante de mudanza",
            note = "Incluso en el mundo de los recuerdos, una caja vacía es una invitación irresistible.",
            kind = "box"
        ),
        SecretItem(
            id = "sec-dif-umbrella",
            zone = ZoneId.DIFICILES,
            title = "El paraguas amarillo olvidado",
            note = "Tiene una varilla un poco doblada, pero Jesús nunca quiso tirarlo por el día en que los cubrió a los dos.",
            kind = "keepsake"
        ),
        SecretItem(
            id = "sec-fel-toy",
            zone = ZoneId.FELICES,
            title = "El ratoncito de tela remendado",
            note = "Wes lo cosió a mano dos veces para que la gatita no perdiera su juguete favorito.",
            kind = "toy"
        ),
        SecretItem(
            id = "sec-fel-nap",
            zone = ZoneId.FELICES,
            title = "Cojín tibio bajo las guirnaldas",
            note = "El rayo de sol más cálido de todo el álbum cae justo aquí.",
            kind = "nap"
        ),
        SecretItem(
            id = "sec-ultimo-ribbon",
            zone = ZoneId.ULTIMO,
            title = "El listón del álbum",
            note = "Un pequeño marcador de tela dorada que mantiene unidas todas las páginas cuando el viento sopla fuerte.",
            kind = "keepsake"
        )
    )

    val propInteractions: Map<String, PropInteraction> = mapOf(
        "plant_fern" to PropInteraction(
            "plant_fern", "Planta del salón",
            "Definitivamente no debería comerse esto. (Aunque las hojas se mueven muy provocadoramente.)",
            KittenAnimState.SNIFF
        ),
        "plant_window" to PropInteraction(
            "plant_window", "Lavanda de la ventana",
            "Huele a tarde de domingo y a la paciencia con la que Jesús riega cada maceta.",
            KittenAnimState.SNIFF
        ),
        "mug_wes" to PropInteraction(
            "mug_wes", "Taza azul de cerámica",
            "Wes dice que esta es su taza. Nadie más tiene permiso oficial de usarla… excepto si se descuida.",
            KittenAnimState.SNIFF
        ),
        "mug_jesus" to PropInteraction(
            "mug_jesus", "Taza con flores pintadas",
            "La taza de Jesús. Siempre queda tibia un rato más largo porque se distrae conversando.",
            KittenAnimState.MEOW
        ),
        "sofa_living" to PropInteraction(
            "sofa_living", "Sofá de la sala",
            "El sofá donde dos humanos juran ver «solo un capítulo más» y terminan dormidos abrazados.",
            KittenAnimState.CLEAN
        ),
        "bed_home" to PropInteraction(
            "bed_home", "Cama de Jesús y Wes",
            "Probablemente el lugar más importante de toda la casa. La gatita decide probarlo cinco segunditos.",
            KittenAnimState.SLEEP
        ),
        "box_home" to PropInteraction(
            "box_home", "Caja de cartón",
            "La gatita ha encontrado su verdadera casa. Regla universal: si quepo, me quedo.",
            KittenAnimState.BOX
        ),
        "books_shelf" to PropInteraction(
            "books_shelf", "Libros apilados",
            "Hay boletos de cine y notitas usadas como separadores entre las páginas.",
            KittenAnimState.SNIFF
        ),
        "clothes_chair" to PropInteraction(
            "clothes_chair", "Suéter de Wes en la silla",
            "Un suéter dejado «un momento» sobre la silla hace tres días. Es la cama oficial de reserva.",
            KittenAnimState.SLEEP
        ),
        "toy_mouse" to PropInteraction(
            "toy_mouse", "Ratoncito de tela",
            "Un juguete ligeramente mordisqueado que siempre termina misteriosamente debajo del sofá.",
            KittenAnimState.EXCITED
        ),
        "album_table" to PropInteraction(
            "album_table", "Álbum de recuerdos",
            "El álbum de lino de Jesús y Wes. Está justo en la orilla de la mesa… ¡cuidado con esa patita!",
            KittenAnimState.STARTLED
        ),
        "box_dream" to PropInteraction(
            "box_dream", "Caja flotante",
            "La gatita ha encontrado su verdadera casa… versión flotante.",
            KittenAnimState.BOX
        ),
        "umbrella_secret" to PropInteraction(
            "umbrella_secret", "Paraguas amarillo",
            "Un paraguas un poco doblado por el viento. Guardarlo siempre significó no dejar de caminar juntos.",
            KittenAnimState.MEOW
        ),
        "switch_bridge" to PropInteraction(
            "switch_bridge", "Marcapáginas luminoso",
            "Al pisarlo con cuidado, varias páginas del álbum se despliegan formando un puente de luz.",
            KittenAnimState.EXCITED
        ),
        "chat_bubble_1" to PropInteraction(
            "chat_bubble_1", "Conversación flotante",
            "«¿Y si algún día tenemos un lugar chiquito con mucha luz y una gatita?» — «Sí, por favor.»",
            KittenAnimState.MEOW
        ),
        "chat_bubble_2" to PropInteraction(
            "chat_bubble_2", "Conversación flotante",
            "«Gracias por quedarte incluso en los días en que me cuesta hablar.» — «Siempre voy a quedarme.»",
            KittenAnimState.CLEAN
        ),
        "cushion_felices" to PropInteraction(
            "cushion_felices", "Cojín tibio",
            "Un rayo de sol tibio cae justo sobre este cojín. La gatita ronronea bajito.",
            KittenAnimState.SLEEP
        ),
        "ribbon_ultimo" to PropInteraction(
            "ribbon_ultimo", "Listón dorado del álbum",
            "El listón que sostiene todo el libro. Mientras siga atado, ningún recuerdo se perderá.",
            KittenAnimState.EXCITED
        )
    )

    val zoneLayouts: Map<ZoneId, ZoneLayout> = mapOf(
        ZoneId.CASA to ZoneLayout(
            id = ZoneId.CASA,
            worldWidth = 2350f,
            worldHeight = 720f,
            spawnX = 160f,
            spawnY = 540f,
            floorY = 600f,
            introCaption = "Jesús y Wes salieron de viaje por unos días. La casa está silenciosa, tibia… y llena de rincones por curiosear.",
            platforms = listOf(
                PlatformDef("casa-bed-top", 320f, 532f, 224f, 18f, PlatformStyle.WOOD),
                PlatformDef("casa-shelf-1", 490f, 442f, 180f, 18f, PlatformStyle.SHELF),
                PlatformDef("casa-sofa-top", 870f, 528f, 234f, 18f, PlatformStyle.WOOD),
                PlatformDef("casa-shelf-2", 1090f, 438f, 196f, 18f, PlatformStyle.SHELF),
                PlatformDef("casa-shelf-high", 1310f, 352f, 190f, 18f, PlatformStyle.SHELF),
                PlatformDef("casa-kitchen-table", 1580f, 512f, 214f, 18f, PlatformStyle.TABLE),
                PlatformDef("casa-album-step", 1875f, 526f, 132f, 18f, PlatformStyle.WOOD),
                PlatformDef("casa-album-table", 2070f, 458f, 214f, 20f, PlatformStyle.TABLE)
            ),
            props = listOf(
                PropDef("p-bed", 320f, 565f, PropKind.BED, "bed_home", "sec-casa-nap"),
                PropDef("p-box-1", 640f, 576f, PropKind.BOX, "box_home", "sec-casa-box"),
                PropDef("p-plant-1", 740f, 572f, PropKind.PLANT, "plant_fern"),
                PropDef("p-sofa", 870f, 560f, PropKind.SOFA, "sofa_living"),
                PropDef("p-toy", 1030f, 584f, PropKind.TOY, "toy_mouse"),
                PropDef("p-clothes", 1180f, 572f, PropKind.CLOTHES, "clothes_chair"),
                PropDef("p-books", 1310f, 330f, PropKind.BOOKS, "books_shelf"),
                PropDef("p-mug-wes", 1535f, 490f, PropKind.MUG, "mug_wes"),
                PropDef("p-mug-jesus", 1620f, 490f, PropKind.MUG, "mug_jesus"),
                PropDef("p-plant-2", 1760f, 572f, PropKind.PLANT, "plant_window"),
                PropDef("p-album", 2085f, 436f, PropKind.ALBUM_TABLE, "album_table")
            ),
            pushables = listOf(
                PushableDef("push-stool-1", 1410f, 568f, 52f, 46f, PushableKind.STOOL)
            ),
            photos = listOf(
                PhotoSpawn("mem-casa-1", 1580f, 452f),
                PhotoSpawn("mem-casa-2", 1310f, 290f)
            ),
            fragments = emptyList(),
            portal = PortalDef(
                x = 2085f,
                y = 550f,
                targetZone = ZoneId.FOTOGRAFIAS,
                label = "Entrar al portal de los recuerdos",
                hiddenUntilCutscene = true
            )
        ),
        ZoneId.FOTOGRAFIAS to ZoneLayout(
            id = ZoneId.FOTOGRAFIAS,
            worldWidth = 2700f,
            worldHeight = 740f,
            spawnX = 150f,
            spawnY = 540f,
            floorY = 615f,
            introCaption = "El álbum se ha vuelto inmenso. Sus páginas flotan en el aire y los recuerdos de Jesús y Wes se han dispersado por todas partes.",
            platforms = listOf(
                PlatformDef("f-page-1", 410f, 528f, 180f, 20f, PlatformStyle.PAGE, 4f),
                PlatformDef("f-page-2", 650f, 452f, 190f, 20f, PlatformStyle.PHOTO, 5f),
                PlatformDef("f-secret-step", 505f, 382f, 145f, 18f, PlatformStyle.PAGE, 4f),
                PlatformDef("f-secret-ledge", 335f, 322f, 185f, 18f, PlatformStyle.PHOTO, 4f),
                PlatformDef("f-page-3", 925f, 392f, 195f, 20f, PlatformStyle.PAGE, 4f),
                PlatformDef("f-switch-plat", 1200f, 472f, 180f, 20f, PlatformStyle.WOOD),
                PlatformDef("f-bridge-1", 1465f, 455f, 165f, 18f, PlatformStyle.BRIDGE, 3f, "switch-fotos"),
                PlatformDef("f-bridge-2", 1685f, 422f, 165f, 18f, PlatformStyle.BRIDGE, 3f, "switch-fotos"),
                PlatformDef("f-low-1", 1520f, 545f, 175f, 18f, PlatformStyle.TABLE),
                PlatformDef("f-mid-1", 1925f, 480f, 200f, 20f, PlatformStyle.PAGE, 4f),
                PlatformDef("f-high-2", 2145f, 395f, 190f, 20f, PlatformStyle.PHOTO, 5f),
                PlatformDef("f-end-step", 2275f, 542f, 130f, 18f, PlatformStyle.PAGE, 3f),
                PlatformDef("f-end-plat", 2450f, 498f, 225f, 22f, PlatformStyle.PAGE)
            ),
            props = listOf(
                PropDef("pf-switch", 1200f, 454f, PropKind.SWITCH, "switch_bridge", unlocksTarget = "switch-fotos"),
                PropDef("pf-box", 1520f, 522f, PropKind.BOX, "box_dream", "sec-fotos-box"),
                PropDef("pf-books", 925f, 370f, PropKind.BOOKS, "books_shelf"),
                PropDef("pf-lantern-1", 650f, 426f, PropKind.LANTERN),
                PropDef("pf-lantern-2", 2145f, 369f, PropKind.LANTERN)
            ),
            pushables = listOf(
                PushableDef("push-book-fotos", 560f, 583f, 54f, 48f, PushableKind.BOOK_STACK)
            ),
            photos = listOf(
                PhotoSpawn("mem-fotos-1", 650f, 394f),
                PhotoSpawn("mem-fotos-2", 1685f, 362f),
                PhotoSpawn("mem-fotos-3", 2145f, 335f),
                PhotoSpawn("mem-fotos-4", 1925f, 422f),
                PhotoSpawn("mem-fotos-secret", 335f, 264f, isSecret = true)
            ),
            fragments = emptyList(),
            portal = PortalDef(
                x = 2485f,
                y = 436f,
                targetZone = ZoneId.DIFICILES,
                label = "Cruzar hacia la lluvia"
            )
        ),
        ZoneId.DIFICILES to ZoneLayout(
            id = ZoneId.DIFICILES,
            worldWidth = 2720f,
            worldHeight = 740f,
            spawnX = 150f,
            spawnY = 540f,
            floorY = 615f,
            introCaption = "Aquí llueve suave y algunas fotografías están partidas en dos. Al reunir sus fragmentos, los caminos rotos vuelven a unirse.",
            platforms = listOf(
                PlatformDef("d-plat-1", 400f, 528f, 180f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-2", 640f, 448f, 185f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-bridge-repaired-1", 910f, 448f, 195f, 18f, PlatformStyle.BRIDGE, unlockedBy = "mem-dif-1"),
                PlatformDef("d-step-mid", 1045f, 548f, 125f, 18f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-3", 1175f, 498f, 195f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-4", 1385f, 405f, 185f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-5", 1660f, 512f, 195f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-6", 1890f, 420f, 185f, 20f, PlatformStyle.STONE_WET),
                PlatformDef("d-bridge-repaired-2", 2135f, 435f, 180f, 18f, PlatformStyle.BRIDGE, unlockedBy = "mem-dif-3"),
                PlatformDef("d-step-end", 2275f, 545f, 125f, 18f, PlatformStyle.STONE_WET),
                PlatformDef("d-plat-end", 2440f, 488f, 240f, 22f, PlatformStyle.STONE_WET)
            ),
            props = listOf(
                PropDef("pd-umbrella", 960f, 586f, PropKind.UMBRELLA, "umbrella_secret", "sec-dif-umbrella"),
                PropDef("pd-chat", 1385f, 372f, PropKind.CHAT_BUBBLE, "chat_bubble_2"),
                PropDef("pd-lantern-1", 400f, 502f, PropKind.LANTERN),
                PropDef("pd-lantern-2", 1660f, 486f, PropKind.LANTERN),
                PropDef("pd-lantern-3", 2440f, 462f, PropKind.LANTERN)
            ),
            pushables = listOf(
                PushableDef("push-dif-1", 1520f, 583f, 54f, 48f, PushableKind.STOOL)
            ),
            photos = emptyList(),
            fragments = listOf(
                FragmentSpawn("frag-dif-1a", "mem-dif-1", 1, 400f, 474f),
                FragmentSpawn("frag-dif-1b", "mem-dif-1", 2, 640f, 394f),
                FragmentSpawn("frag-dif-2a", "mem-dif-2", 1, 1175f, 444f),
                FragmentSpawn("frag-dif-2b", "mem-dif-2", 2, 1385f, 348f),
                FragmentSpawn("frag-dif-3a", "mem-dif-3", 1, 1660f, 456f),
                FragmentSpawn("frag-dif-3b", "mem-dif-3", 2, 1890f, 364f),
                FragmentSpawn("frag-dif-4a", "mem-dif-4", 1, 2135f, 378f),
                FragmentSpawn("frag-dif-4b", "mem-dif-4", 2, 2395f, 432f)
            ),
            portal = PortalDef(
                x = 2498f,
                y = 426f,
                targetZone = ZoneId.FELICES,
                label = "Seguir la luz cálida"
            )
        ),
        ZoneId.FELICES to ZoneLayout(
            id = ZoneId.FELICES,
            worldWidth = 2740f,
            worldHeight = 740f,
            spawnX = 150f,
            spawnY = 540f,
            floorY = 615f,
            introCaption = "El aire vuelve a ser dorado y tibio. Algunas fotografías brillan tanto que puedes entrar un instante dentro del recuerdo.",
            platforms = listOf(
                PlatformDef("fl-plat-1", 420f, 522f, 195f, 20f, PlatformStyle.TERRACE, 3f),
                PlatformDef("fl-plat-2", 695f, 440f, 205f, 20f, PlatformStyle.TERRACE, 4f),
                PlatformDef("fl-plat-3", 1020f, 510f, 195f, 20f, PlatformStyle.PAGE, 3f),
                PlatformDef("fl-plat-4", 1300f, 422f, 205f, 20f, PlatformStyle.TERRACE, 4f),
                PlatformDef("fl-secret-step", 1455f, 362f, 135f, 18f, PlatformStyle.PAGE, 3f),
                PlatformDef("fl-secret-high", 1595f, 304f, 185f, 18f, PlatformStyle.PHOTO, 3f),
                PlatformDef("fl-plat-5", 1750f, 492f, 205f, 20f, PlatformStyle.TERRACE, 3f),
                PlatformDef("fl-plat-6", 2060f, 412f, 205f, 20f, PlatformStyle.PAGE, 4f),
                PlatformDef("fl-end-step", 2265f, 545f, 130f, 18f, PlatformStyle.TERRACE, 2f),
                PlatformDef("fl-plat-end", 2445f, 502f, 240f, 22f, PlatformStyle.TERRACE)
            ),
            props = listOf(
                PropDef("pfl-chat-1", 420f, 490f, PropKind.CHAT_BUBBLE, "chat_bubble_1"),
                PropDef("pfl-cushion", 1020f, 488f, PropKind.CUSHION, "cushion_felices", "sec-fel-nap"),
                PropDef("pfl-toy", 1780f, 590f, PropKind.TOY, "toy_mouse", "sec-fel-toy"),
                PropDef("pfl-lantern-1", 695f, 414f, PropKind.LANTERN),
                PropDef("pfl-lantern-2", 1300f, 396f, PropKind.LANTERN),
                PropDef("pfl-lantern-3", 2060f, 386f, PropKind.LANTERN)
            ),
            pushables = emptyList(),
            photos = listOf(
                PhotoSpawn("mem-fel-1", 695f, 378f),
                PhotoSpawn("mem-fel-2", 1300f, 360f),
                PhotoSpawn("mem-fel-3", 1750f, 434f),
                PhotoSpawn("mem-fel-4", 2060f, 350f),
                PhotoSpawn("mem-fel-secret", 1595f, 246f, isSecret = true)
            ),
            fragments = emptyList(),
            portal = PortalDef(
                x = 2495f,
                y = 440f,
                targetZone = ZoneId.ULTIMO,
                label = "Ir hacia el último recuerdo"
            )
        ),
        ZoneId.ULTIMO to ZoneLayout(
            id = ZoneId.ULTIMO,
            worldWidth = 2250f,
            worldHeight = 740f,
            spawnX = 210f,
            spawnY = 540f,
            floorY = 615f,
            introCaption = "Queda una última fotografía brillando al final del horizonte. El portal de regreso a casa aguarda detrás de ti.",
            platforms = listOf(
                PlatformDef("u-plat-1", 525f, 525f, 185f, 20f, PlatformStyle.PAGE, 3f),
                PlatformDef("u-plat-2", 815f, 462f, 195f, 20f, PlatformStyle.PHOTO, 3f),
                PlatformDef("u-plat-3", 1125f, 428f, 195f, 20f, PlatformStyle.PAGE, 3f),
                PlatformDef("u-plat-4", 1455f, 468f, 195f, 20f, PlatformStyle.PHOTO, 3f),
                PlatformDef("u-plat-final", 1835f, 424f, 265f, 22f, PlatformStyle.TERRACE)
            ),
            props = listOf(
                PropDef("pu-ribbon", 1125f, 406f, PropKind.RIBBON, "ribbon_ultimo", "sec-ultimo-ribbon"),
                PropDef("pu-lantern-1", 525f, 500f, PropKind.LANTERN),
                PropDef("pu-lantern-2", 1835f, 398f, PropKind.LANTERN)
            ),
            pushables = emptyList(),
            photos = listOf(
                PhotoSpawn("mem-ultimo-1", 1835f, 360f)
            ),
            fragments = emptyList(),
            portal = PortalDef(
                x = 190f,
                y = 545f,
                targetZone = null,
                label = "Volver a casa con Jesús y Wes",
                requiresMemoryId = "mem-ultimo-1"
            )
        )
    )

    val starlightNoteMessages: List<String> = listOf(
        "«Te dejé café listo antes de salir. Ten un día bonito.»",
        "«Guarda este boleto: tenemos que volver algún día.»",
        "«Gracias por hacerme reír incluso cuando llego cansado.»"
    )
}
