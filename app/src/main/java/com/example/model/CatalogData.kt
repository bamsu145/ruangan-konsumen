package com.example.model

object CatalogData {

    val presets: List<FurniturePreset> = listOf(
        FurniturePreset(
            id = "sofa_1",
            name = "Sofa 1-Dudukan",
            type = FurnitureType.SOFA_1,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 92f,
            defaultDepthCm = 86f,
            defaultHeightCm = 82f,
            defaultColorLong = FurnitureSwatch.TERRACOTTA.colorLong,
            description = "Sofa single empuk untuk sudut ruang tamu atau pelengkap sofa utama.",
            quickSizes = listOf(
                SizeOption("Ringkas", 80f, 80f, 80f),
                SizeOption("Standar", 92f, 86f, 82f),
                SizeOption("Oversize", 108f, 92f, 84f)
            )
        ),
        FurniturePreset(
            id = "sofa_2",
            name = "Sofa 2-Dudukan",
            type = FurnitureType.SOFA_2,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 155f,
            defaultDepthCm = 88f,
            defaultHeightCm = 82f,
            defaultColorLong = FurnitureSwatch.SAGE.colorLong,
            description = "Pas untuk apartemen, ruang keluarga kecil, atau berhadapan dengan sofa utama.",
            quickSizes = listOf(
                SizeOption("Compact", 138f, 82f, 80f),
                SizeOption("Standar", 155f, 88f, 82f),
                SizeOption("Lebar", 176f, 92f, 84f)
            )
        ),
        FurniturePreset(
            id = "sofa_3",
            name = "Sofa 3-Dudukan",
            type = FurnitureType.SOFA,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 210f,
            defaultDepthCm = 90f,
            defaultHeightCm = 82f,
            defaultColorLong = FurnitureSwatch.LINEN_CREAM.colorLong,
            description = "Ideal untuk ruang tamu ukuran sedang hingga besar.",
            quickSizes = listOf(
                SizeOption("2 Seat", 160f, 85f, 80f),
                SizeOption("3 Seat", 210f, 90f, 82f),
                SizeOption("Jumbo", 250f, 98f, 85f)
            )
        ),
        FurniturePreset(
            id = "sofa_l",
            name = "Sofa L-Shape Sudut",
            type = FurnitureType.SOFA_L,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 240f,
            defaultDepthCm = 160f,
            defaultHeightCm = 82f,
            defaultColorLong = FurnitureSwatch.SLATE_TEAL.colorLong,
            description = "Efisien mengisi sudut ruang tamu agar sisa area tengah lega.",
            quickSizes = listOf(
                SizeOption("Compact", 200f, 140f, 80f),
                SizeOption("Standar", 240f, 160f, 82f),
                SizeOption("Besar", 290f, 185f, 84f)
            )
        ),
        FurniturePreset(
            id = "armchair",
            name = "Kursi Santai",
            type = FurnitureType.ARMCHAIR,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 78f,
            defaultDepthCm = 80f,
            defaultHeightCm = 78f,
            defaultColorLong = FurnitureSwatch.TERRACOTTA.colorLong,
            description = "Kursi aksen nyaman untuk sudut baca atau pendamping sofa.",
            quickSizes = listOf(
                SizeOption("Kecil", 68f, 70f, 75f),
                SizeOption("Standar", 78f, 80f, 78f),
                SizeOption("Lounge", 90f, 92f, 76f)
            )
        ),
        FurniturePreset(
            id = "coffee_table",
            name = "Meja Kopi",
            type = FurnitureType.COFFEE_TABLE,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 110f,
            defaultDepthCm = 60f,
            defaultHeightCm = 42f,
            defaultColorLong = FurnitureSwatch.NATURAL_OAK.colorLong,
            description = "Berikan jarak 40–50 cm dari tepi sofa agar nyaman dilewati.",
            quickSizes = listOf(
                SizeOption("Ringkas", 80f, 50f, 40f),
                SizeOption("Standar", 110f, 60f, 42f),
                SizeOption("Panjang", 135f, 70f, 42f)
            )
        ),
        FurniturePreset(
            id = "tv_stand",
            name = "Rak TV / Credenza",
            type = FurnitureType.TV_STAND,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 160f,
            defaultDepthCm = 40f,
            defaultHeightCm = 50f,
            defaultColorLong = FurnitureSwatch.WALNUT.colorLong,
            description = "Muat TV 50–65 inci dengan ruang laci penyimpanan bawah.",
            quickSizes = listOf(
                SizeOption("120 cm", 120f, 38f, 48f),
                SizeOption("160 cm", 160f, 40f, 50f),
                SizeOption("200 cm", 200f, 45f, 50f)
            )
        ),
        FurniturePreset(
            id = "partition",
            name = "Partisi Ruangan",
            type = FurnitureType.PARTITION,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 140f,
            defaultDepthCm = 18f,
            defaultHeightCm = 190f,
            defaultColorLong = FurnitureSwatch.NATURAL_OAK.colorLong,
            description = "Pembatas ruang tamu kisi-kisi kayu agar area tetap terasa lega dan terang.",
            quickSizes = listOf(
                SizeOption("Ringkas", 100f, 16f, 180f),
                SizeOption("Standar", 140f, 18f, 190f),
                SizeOption("Lebar", 180f, 20f, 200f)
            )
        ),
        FurniturePreset(
            id = "puff_stool",
            name = "Puff / Stool Sofa",
            type = FurnitureType.PUFF_STOOL,
            category = FurnitureCategory.LIVING,
            defaultWidthCm = 60f,
            defaultDepthCm = 60f,
            defaultHeightCm = 44f,
            defaultColorLong = FurnitureSwatch.DUSTY_ROSE.colorLong,
            description = "Kursi tambahan empuk atau sandaran kaki serbaguna untuk area sofa.",
            quickSizes = listOf(
                SizeOption("Mini", 45f, 45f, 42f),
                SizeOption("Standar", 60f, 60f, 44f),
                SizeOption("Ottoman", 95f, 55f, 44f)
            )
        ),
        FurniturePreset(
            id = "bed_queen",
            name = "Tempat Tidur",
            type = FurnitureType.BED,
            category = FurnitureCategory.BEDROOM,
            defaultWidthCm = 160f,
            defaultDepthCm = 200f,
            defaultHeightCm = 105f,
            defaultColorLong = FurnitureSwatch.LINEN_CREAM.colorLong,
            description = "Sesuaikan dengan ukuran kasur Single, Queen, atau King.",
            quickSizes = listOf(
                SizeOption("Single", 100f, 200f, 95f),
                SizeOption("Queen", 160f, 200f, 105f),
                SizeOption("King", 180f, 200f, 110f)
            )
        ),
        FurniturePreset(
            id = "wardrobe",
            name = "Lemari Pakaian",
            type = FurnitureType.WARDROBE,
            category = FurnitureCategory.BEDROOM,
            defaultWidthCm = 150f,
            defaultDepthCm = 60f,
            defaultHeightCm = 210f,
            defaultColorLong = FurnitureSwatch.NATURAL_OAK.colorLong,
            description = "Sisakan minimal 70 cm di depan pintu lemari untuk akses.",
            quickSizes = listOf(
                SizeOption("2 Pintu", 100f, 55f, 200f),
                SizeOption("3 Pintu", 150f, 60f, 210f),
                SizeOption("4 Pintu", 200f, 60f, 220f)
            )
        ),
        FurniturePreset(
            id = "nightstand",
            name = "Nakas Samping",
            type = FurnitureType.NIGHTSTAND,
            category = FurnitureCategory.BEDROOM,
            defaultWidthCm = 48f,
            defaultDepthCm = 40f,
            defaultHeightCm = 52f,
            defaultColorLong = FurnitureSwatch.WALNUT.colorLong,
            description = "Meja kecil rapi untuk lampu tidur di sisi kasur.",
            quickSizes = listOf(
                SizeOption("Slim", 40f, 35f, 50f),
                SizeOption("Standar", 48f, 40f, 52f)
            )
        ),
        FurniturePreset(
            id = "vanity_table",
            name = "Meja Rias",
            type = FurnitureType.VANITY_TABLE,
            category = FurnitureCategory.BEDROOM,
            defaultWidthCm = 100f,
            defaultDepthCm = 45f,
            defaultHeightCm = 142f,
            defaultColorLong = FurnitureSwatch.LINEN_CREAM.colorLong,
            description = "Dilengkapi cermin tegak, laci kosmetik, dan kursi rias kecil.",
            quickSizes = listOf(
                SizeOption("Ringkas", 80f, 42f, 136f),
                SizeOption("Standar", 100f, 45f, 142f),
                SizeOption("Lebar", 120f, 48f, 148f)
            )
        ),
        FurniturePreset(
            id = "dining_table",
            name = "Meja Makan",
            type = FurnitureType.DINING_TABLE,
            category = FurnitureCategory.DINING,
            defaultWidthCm = 160f,
            defaultDepthCm = 90f,
            defaultHeightCm = 75f,
            defaultColorLong = FurnitureSwatch.NATURAL_OAK.colorLong,
            description = "Tambahkan ~80 cm ruang tarik kursi di tiap sisi meja.",
            quickSizes = listOf(
                SizeOption("4 Orang", 120f, 80f, 75f),
                SizeOption("6 Orang", 160f, 90f, 75f),
                SizeOption("8 Orang", 220f, 100f, 75f)
            )
        ),
        FurniturePreset(
            id = "dining_chair",
            name = "Kursi Makan",
            type = FurnitureType.DINING_CHAIR,
            category = FurnitureCategory.DINING,
            defaultWidthCm = 46f,
            defaultDepthCm = 50f,
            defaultHeightCm = 82f,
            defaultColorLong = FurnitureSwatch.CHARCOAL.colorLong,
            description = "Kursi ergonomis ringkas untuk meja makan atau meja kerja.",
            quickSizes = listOf(
                SizeOption("Slim", 42f, 46f, 80f),
                SizeOption("Standar", 46f, 50f, 82f)
            )
        ),
        FurniturePreset(
            id = "desk",
            name = "Meja Kerja",
            type = FurnitureType.DESK,
            category = FurnitureCategory.WORK,
            defaultWidthCm = 140f,
            defaultDepthCm = 65f,
            defaultHeightCm = 75f,
            defaultColorLong = FurnitureSwatch.NATURAL_OAK.colorLong,
            description = "Luas untuk monitor kerja, laptop, dan catatan harian.",
            quickSizes = listOf(
                SizeOption("100 cm", 100f, 55f, 75f),
                SizeOption("140 cm", 140f, 65f, 75f),
                SizeOption("180 cm", 180f, 75f, 75f)
            )
        ),
        FurniturePreset(
            id = "bookshelf",
            name = "Rak Buku Tinggi",
            type = FurnitureType.BOOKSHELF,
            category = FurnitureCategory.WORK,
            defaultWidthCm = 90f,
            defaultDepthCm = 35f,
            defaultHeightCm = 185f,
            defaultColorLong = FurnitureSwatch.WALNUT.colorLong,
            description = "Memaksimalkan penyimpanan vertikal tanpa makan luas lantai.",
            quickSizes = listOf(
                SizeOption("Kecil", 70f, 30f, 150f),
                SizeOption("Standar", 90f, 35f, 185f),
                SizeOption("Lebar", 140f, 38f, 195f)
            )
        ),
        FurniturePreset(
            id = "rug",
            name = "Karpet Area",
            type = FurnitureType.RUG,
            category = FurnitureCategory.DECOR,
            defaultWidthCm = 240f,
            defaultDepthCm = 160f,
            defaultHeightCm = 2f,
            defaultColorLong = FurnitureSwatch.DUSTY_ROSE.colorLong,
            description = "Menyatukan zona duduk tanpa menghalangi jalur jalan.",
            quickSizes = listOf(
                SizeOption("160×120", 160f, 120f, 2f),
                SizeOption("240×160", 240f, 160f, 2f),
                SizeOption("300×200", 300f, 200f, 2f)
            )
        ),
        FurniturePreset(
            id = "plant",
            name = "Tanaman Sudut",
            type = FurnitureType.PLANT,
            category = FurnitureCategory.DECOR,
            defaultWidthCm = 45f,
            defaultDepthCm = 45f,
            defaultHeightCm = 130f,
            defaultColorLong = FurnitureSwatch.SAGE.colorLong,
            description = "Sentuhan hijau segar untuk mengisi sudut kosong ruangan.",
            quickSizes = listOf(
                SizeOption("Kecil", 35f, 35f, 80f),
                SizeOption("Sedang", 45f, 45f, 130f),
                SizeOption("Tinggi", 55f, 55f, 170f)
            )
        )
    )

    val starterRooms: List<RoomConfig> = listOf(
        RoomConfig(
            id = "tpl_living",
            name = "Ruang Tamu Minimalis",
            widthCm = 400f,
            depthCm = 350f,
            heightCm = 280f,
            isTemplate = true,
            fixtures = listOf(
                RoomFixture("d1", FixtureType.DOOR, WallSide.RIGHT, 0.78f, 90f, 210f),
                RoomFixture("w1", FixtureType.WINDOW, WallSide.BACK, 0.50f, 170f, 130f)
            ),
            items = listOf(
                PlacedFurniture(
                    id = "i_rug",
                    name = "Karpet Area",
                    type = FurnitureType.RUG,
                    xCm = 195f,
                    zCm = 170f,
                    widthCm = 250f,
                    depthCm = 180f,
                    heightCm = 2f,
                    colorLong = 0xFFD9CDB8
                ),
                PlacedFurniture(
                    id = "i_sofa",
                    name = "Sofa 3-Dudukan",
                    type = FurnitureType.SOFA,
                    xCm = 190f,
                    zCm = 75f,
                    widthCm = 220f,
                    depthCm = 90f,
                    heightCm = 82f,
                    colorLong = FurnitureSwatch.LINEN_CREAM.colorLong
                ),
                PlacedFurniture(
                    id = "i_coffee",
                    name = "Meja Kopi",
                    type = FurnitureType.COFFEE_TABLE,
                    xCm = 190f,
                    zCm = 175f,
                    widthCm = 110f,
                    depthCm = 60f,
                    heightCm = 42f,
                    colorLong = FurnitureSwatch.NATURAL_OAK.colorLong
                ),
                PlacedFurniture(
                    id = "i_arm",
                    name = "Kursi Santai",
                    type = FurnitureType.ARMCHAIR,
                    xCm = 70f,
                    zCm = 185f,
                    widthCm = 76f,
                    depthCm = 78f,
                    heightCm = 78f,
                    rotationDeg = 60f,
                    colorLong = FurnitureSwatch.TERRACOTTA.colorLong
                ),
                PlacedFurniture(
                    id = "i_tv",
                    name = "Rak TV",
                    type = FurnitureType.TV_STAND,
                    xCm = 195f,
                    zCm = 315f,
                    widthCm = 160f,
                    depthCm = 42f,
                    heightCm = 50f,
                    rotationDeg = 180f,
                    colorLong = FurnitureSwatch.WALNUT.colorLong
                ),
                PlacedFurniture(
                    id = "i_plant",
                    name = "Tanaman Sudut",
                    type = FurnitureType.PLANT,
                    xCm = 45f,
                    zCm = 50f,
                    widthCm = 48f,
                    depthCm = 48f,
                    heightCm = 140f,
                    colorLong = FurnitureSwatch.SAGE.colorLong
                )
            )
        ),
        RoomConfig(
            id = "tpl_bedroom",
            name = "Kamar Tidur Utama",
            widthCm = 360f,
            depthCm = 320f,
            heightCm = 280f,
            isTemplate = true,
            fixtures = listOf(
                RoomFixture("d2", FixtureType.DOOR, WallSide.LEFT, 0.78f, 85f, 210f),
                RoomFixture("w2", FixtureType.WINDOW, WallSide.BACK, 0.45f, 140f, 120f)
            ),
            items = listOf(
                PlacedFurniture(
                    id = "b_bed",
                    name = "Kasur Queen",
                    type = FurnitureType.BED,
                    xCm = 160f,
                    zCm = 115f,
                    widthCm = 160f,
                    depthCm = 200f,
                    heightCm = 105f,
                    colorLong = FurnitureSwatch.LINEN_CREAM.colorLong
                ),
                PlacedFurniture(
                    id = "b_n1",
                    name = "Nakas Kiri",
                    type = FurnitureType.NIGHTSTAND,
                    xCm = 48f,
                    zCm = 38f,
                    widthCm = 48f,
                    depthCm = 40f,
                    heightCm = 52f,
                    colorLong = FurnitureSwatch.NATURAL_OAK.colorLong
                ),
                PlacedFurniture(
                    id = "b_n2",
                    name = "Nakas Kanan",
                    type = FurnitureType.NIGHTSTAND,
                    xCm = 272f,
                    zCm = 38f,
                    widthCm = 48f,
                    depthCm = 40f,
                    heightCm = 52f,
                    colorLong = FurnitureSwatch.NATURAL_OAK.colorLong
                ),
                PlacedFurniture(
                    id = "b_ward",
                    name = "Lemari 3 Pintu",
                    type = FurnitureType.WARDROBE,
                    xCm = 320f,
                    zCm = 210f,
                    widthCm = 150f,
                    depthCm = 58f,
                    heightCm = 210f,
                    rotationDeg = 270f,
                    colorLong = FurnitureSwatch.WALNUT.colorLong
                )
            )
        ),
        RoomConfig(
            id = "tpl_studio",
            name = "Apartemen Studio",
            widthCm = 500f,
            depthCm = 380f,
            heightCm = 280f,
            isTemplate = true,
            fixtures = listOf(
                RoomFixture("d3", FixtureType.DOOR, WallSide.LEFT, 0.80f, 90f, 210f),
                RoomFixture("w3", FixtureType.WINDOW, WallSide.BACK, 0.55f, 220f, 140f)
            ),
            items = listOf(
                PlacedFurniture(
                    id = "s_bed",
                    name = "Kasur Queen",
                    type = FurnitureType.BED,
                    xCm = 105f,
                    zCm = 115f,
                    widthCm = 160f,
                    depthCm = 200f,
                    heightCm = 100f,
                    colorLong = FurnitureSwatch.LINEN_CREAM.colorLong
                ),
                PlacedFurniture(
                    id = "s_sofa",
                    name = "Sofa 2-Dudukan",
                    type = FurnitureType.SOFA,
                    xCm = 345f,
                    zCm = 75f,
                    widthCm = 180f,
                    depthCm = 85f,
                    heightCm = 80f,
                    colorLong = FurnitureSwatch.SLATE_TEAL.colorLong
                ),
                PlacedFurniture(
                    id = "s_desk",
                    name = "Meja Kerja",
                    type = FurnitureType.DESK,
                    xCm = 390f,
                    zCm = 320f,
                    widthCm = 140f,
                    depthCm = 62f,
                    heightCm = 75f,
                    rotationDeg = 180f,
                    colorLong = FurnitureSwatch.NATURAL_OAK.colorLong
                ),
                PlacedFurniture(
                    id = "s_shelf",
                    name = "Rak Buku",
                    type = FurnitureType.BOOKSHELF,
                    xCm = 222f,
                    zCm = 65f,
                    widthCm = 40f,
                    depthCm = 90f,
                    heightCm = 180f,
                    colorLong = FurnitureSwatch.WALNUT.colorLong
                ),
                PlacedFurniture(
                    id = "s_plant",
                    name = "Tanaman Sudut",
                    type = FurnitureType.PLANT,
                    xCm = 468f,
                    zCm = 58f,
                    widthCm = 45f,
                    depthCm = 45f,
                    heightCm = 135f,
                    colorLong = FurnitureSwatch.SAGE.colorLong
                )
            )
        ),
        RoomConfig(
            id = "tpl_dining",
            name = "Ruang Makan Keluarga",
            widthCm = 350f,
            depthCm = 300f,
            heightCm = 280f,
            isTemplate = true,
            fixtures = listOf(
                RoomFixture("d4", FixtureType.DOOR, WallSide.RIGHT, 0.72f, 88f, 210f),
                RoomFixture("w4", FixtureType.WINDOW, WallSide.BACK, 0.50f, 150f, 120f)
            ),
            items = listOf(
                PlacedFurniture(
                    id = "dn_tbl",
                    name = "Meja Makan 6 Orang",
                    type = FurnitureType.DINING_TABLE,
                    xCm = 175f,
                    zCm = 150f,
                    widthCm = 160f,
                    depthCm = 90f,
                    heightCm = 75f,
                    colorLong = FurnitureSwatch.NATURAL_OAK.colorLong
                ),
                PlacedFurniture(
                    id = "dn_c1",
                    name = "Kursi Makan",
                    type = FurnitureType.DINING_CHAIR,
                    xCm = 135f,
                    zCm = 80f,
                    widthCm = 46f,
                    depthCm = 50f,
                    heightCm = 82f,
                    colorLong = FurnitureSwatch.CHARCOAL.colorLong
                ),
                PlacedFurniture(
                    id = "dn_c2",
                    name = "Kursi Makan",
                    type = FurnitureType.DINING_CHAIR,
                    xCm = 215f,
                    zCm = 80f,
                    widthCm = 46f,
                    depthCm = 50f,
                    heightCm = 82f,
                    colorLong = FurnitureSwatch.CHARCOAL.colorLong
                ),
                PlacedFurniture(
                    id = "dn_c3",
                    name = "Kursi Makan",
                    type = FurnitureType.DINING_CHAIR,
                    xCm = 135f,
                    zCm = 220f,
                    widthCm = 46f,
                    depthCm = 50f,
                    heightCm = 82f,
                    rotationDeg = 180f,
                    colorLong = FurnitureSwatch.CHARCOAL.colorLong
                ),
                PlacedFurniture(
                    id = "dn_c4",
                    name = "Kursi Makan",
                    type = FurnitureType.DINING_CHAIR,
                    xCm = 215f,
                    zCm = 220f,
                    widthCm = 46f,
                    depthCm = 50f,
                    heightCm = 82f,
                    rotationDeg = 180f,
                    colorLong = FurnitureSwatch.CHARCOAL.colorLong
                ),
                PlacedFurniture(
                    id = "dn_plant",
                    name = "Tanaman Sudut",
                    type = FurnitureType.PLANT,
                    xCm = 45f,
                    zCm = 45f,
                    widthCm = 45f,
                    depthCm = 45f,
                    heightCm = 130f,
                    colorLong = FurnitureSwatch.SAGE.colorLong
                )
            )
        )
    )
}
