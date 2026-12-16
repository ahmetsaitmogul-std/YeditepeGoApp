package com.yeditepe.go.data

import com.yeditepe.go.R
import com.yeditepe.go.model.Building
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.model.CardColor
import com.yeditepe.go.model.PlantSpot
import com.yeditepe.go.model.PlantTrait

private val Native = PlantTrait.NATIVE
private val Shade = PlantTrait.SHADE_TREE
private val Autumn = PlantTrait.AUTUMN_COLOUR
private val Bird = PlantTrait.BIRD_FRIENDLY
private val Bee = PlantTrait.BEE_FRIENDLY
private val Evergreen = PlantTrait.EVERGREEN
private val Fragrant = PlantTrait.FRAGRANT
private val Poison = PlantTrait.POISONOUS
private val Edible = PlantTrait.EDIBLE

object DataSource {
    val plants = listOf(
        CampusPlant(
            9, "Betula pendula", "Huş", R.string.plant_9_name, R.string.plant_9_desc,
            listOf(Native, Autumn, Bird),
            PlantSpot(40.971886, 29.151146, 78f, 181f),
            drawing = R.drawable.drawing_betula_pendula,
            cardColor = CardColor.GREEN,
        ),
        CampusPlant(
            10, "Hedera colchica", "Kafkas Sarmaşığı", R.string.plant_10_name, R.string.plant_10_desc,
            listOf(Native, Evergreen, Bee, Bird, Poison),
            PlantSpot(40.973312, 29.151270, 175f, 88f),
            drawing = R.drawable.drawing_hedera_colchica,
            cardColor = CardColor.BLUE,
        ),
        CampusPlant(
            12, "Liriodendron tulipifera", "Lale Ağacı", R.string.plant_12_name, R.string.plant_12_desc,
            listOf(Shade, Autumn, Bee),
            PlantSpot(40.972061, 29.150879, 76f, 155f),
            drawing = R.drawable.drawing_liriodendron_tulipifera,
            cardColor = CardColor.BLUE,
        ),
        CampusPlant(
            14, "Carpinus betulus", "Gürgen", R.string.plant_14_name, R.string.plant_14_desc,
            listOf(Native, Shade, Autumn, Bird),
            PlantSpot(40.972290, 29.151691, 134f, 180f),
            drawing = R.drawable.drawing_carpinus_betulus,
            cardColor = CardColor.GREEN,
        ),
        CampusPlant(
            15, "Prunus laurocerasus", "Karayemiş", R.string.plant_15_name, R.string.plant_15_desc,
            listOf(Native, Evergreen, Bee, Edible, Poison),
            PlantSpot(40.972820, 29.151470, 158f, 132f),
            drawing = R.drawable.drawing_prunus_laurocerasus,
        ),
        CampusPlant(
            16, "Laurus nobilis", "Defne", R.string.plant_16_name, R.string.plant_16_desc,
            listOf(Native, Evergreen, Bee, Fragrant, Edible),
            PlantSpot(40.972187, 29.150909, 85f, 148f),
            drawing = R.drawable.drawing_laurus_nobilis,
        ),
        CampusPlant(
            17, "Acer palmatum", "Japon Akçaağacı", R.string.plant_17_name, R.string.plant_17_desc,
            listOf(Autumn, Bird),
            PlantSpot(40.969635, 29.154760, 123f, 519f),
            drawing = R.drawable.drawing_acer_palmatum,
            cardColor = CardColor.PINK,
        ),
        CampusPlant(
            18, "Ilex aquifolium", "Çoban Püskülü", R.string.plant_18_name, R.string.plant_18_desc,
            listOf(Native, Evergreen, Bee, Bird, Poison),
            PlantSpot(40.970833, 29.153894, 153f, 392f),
            drawing = R.drawable.drawing_ilex_aquifolium,
        ),
        CampusPlant(
            19, "Cedrus deodara", "Himalaya Sediri", R.string.plant_19_name, R.string.plant_19_desc,
            listOf(Evergreen, Shade, Bird, Fragrant),
            PlantSpot(40.971134, 29.152376, 90f, 295f),
            drawing = R.drawable.drawing_cedrus_deodara,
        ),
        CampusPlant(
            20, "Abelia grandiflora", "Abelya", R.string.plant_20_name, R.string.plant_20_desc,
            listOf(Evergreen, Bee, Fragrant),
            PlantSpot(40.972126, 29.152733, 175f, 243f),
            drawing = R.drawable.drawing_abelia_grandiflora,
        ),
        CampusPlant(
            21, "Magnolia grandiflora", "Manolya", R.string.plant_21_name, R.string.plant_21_desc,
            listOf(Evergreen, Shade, Bee, Fragrant),
            PlantSpot(40.971786, 29.152370, 136f, 249f),
            drawing = R.drawable.drawing_magnolia_grandiflora,
        ),
        CampusPlant(
            22, "Aesculus hippocastanum", "At Kestanesi", R.string.plant_22_name, R.string.plant_22_desc,
            listOf(Shade, Autumn, Bee, Poison),
            PlantSpot(40.972710, 29.151831, 178f, 163f),
            drawing = R.drawable.drawing_aesculus_hippocastanum,
        ),
        CampusPlant(
            23, "Albizia julibrissin", "Gülibrişim", R.string.plant_23_name, R.string.plant_23_desc,
            listOf(Shade, Bee, Fragrant),
            PlantSpot(40.971626, 29.152117, 109f, 245f),
            drawing = R.drawable.drawing_albizia_julibrissin,
        ),
        CampusPlant(
            24, "Populus alba", "Ak Kavak", R.string.plant_24_name, R.string.plant_24_desc,
            listOf(Native, Shade, Autumn),
            PlantSpot(40.970116, 29.153824, 107f, 441f),
            drawing = R.drawable.drawing_populus_alba,
        ),
        CampusPlant(
            25, "Ginkgo biloba", "Ginkgo", R.string.plant_25_name, R.string.plant_25_desc,
            listOf(Shade, Autumn, Poison),
            PlantSpot(40.970112, 29.153753, 99f, 433f),
            drawing = R.drawable.drawing_ginkgo_biloba,
        ),
        CampusPlant(
            26, "Tilia cordata", "Ihlamur", R.string.plant_26_name, R.string.plant_26_desc,
            listOf(Native, Shade, Bee, Fragrant, Edible),
            PlantSpot(40.971943, 29.153385, 198f, 289f),
            drawing = R.drawable.drawing_tilia_cordata,
        ),
        CampusPlant(
            27, "Quercus rubra", "Kırmızı Meşe", R.string.plant_27_name, R.string.plant_27_desc,
            listOf(Shade, Autumn, Bird),
            PlantSpot(40.971279, 29.152040, 86f, 268f),
            drawing = R.drawable.drawing_quercus_rubra,
        ),
        CampusPlant(
            28, "Pinus sylvestris", "Sarıçam", R.string.plant_28_name, R.string.plant_28_desc,
            listOf(Native, Evergreen, Bird, Fragrant),
            PlantSpot(40.970203, 29.153605, 94f, 421f),
            drawing = R.drawable.drawing_pinus_sylvestris,
        ),
        CampusPlant(
            29, "Celtis australis", "Çitlembik", R.string.plant_29_name, R.string.plant_29_desc,
            listOf(Native, Shade, Bird, Edible),
            PlantSpot(40.970219, 29.153652, 105f, 423f),
            drawing = R.drawable.drawing_celtis_australis,
        ),
        CampusPlant(
            30, "Picea abies", "Avrupa Ladini", R.string.plant_30_name, R.string.plant_30_desc,
            listOf(Evergreen, Bird),
            PlantSpot(40.974010, 29.153410, 332f, 145f),
            drawing = R.drawable.drawing_picea_abies,
        ),
        CampusPlant(
            31, "Picea pungens", "Mavi Ladin", R.string.plant_31_name, R.string.plant_31_desc,
            listOf(Evergreen, Bird),
            PlantSpot(40.971317, 29.153276, 153f, 327f),
            drawing = R.drawable.drawing_picea_pungens,
        ),
        CampusPlant(
            32, "Acer negundo", "Dişbudak Yapraklı Akçaağaç", R.string.plant_32_name, R.string.plant_32_desc,
            listOf(Autumn, Bee, Bird),
            PlantSpot(40.972164, 29.152584, 171f, 233f),
            drawing = R.drawable.drawing_acer_negundo,
        ),
        CampusPlant(
            33, "Quercus ilex", "Pırnal Meşesi", R.string.plant_33_name, R.string.plant_33_desc,
            listOf(Native, Evergreen, Shade, Bird),
            PlantSpot(40.972847, 29.150949, 129f, 105f),
            drawing = R.drawable.drawing_quercus_ilex,
        ),
        CampusPlant(
            34, "Cedrus atlantica", "Atlas Sediri", R.string.plant_34_name, R.string.plant_34_desc,
            listOf(Evergreen, Shade, Bird, Fragrant),
            PlantSpot(40.972458, 29.151800, 147f, 180f),
            drawing = R.drawable.drawing_cedrus_atlantica,
        ),
        CampusPlant(
            35, "Lagerstroemia indica", "Oya Ağacı", R.string.plant_35_name, R.string.plant_35_desc,
            listOf(Autumn, Bee),
            PlantSpot(40.972229, 29.152390, 165f, 219f),
            drawing = R.drawable.drawing_lagerstroemia_indica,
        ),
        CampusPlant(
            36, "Cedrus libani", "Toros Sediri", R.string.plant_36_name, R.string.plant_36_desc,
            listOf(Native, Evergreen, Shade, Fragrant),
            PlantSpot(40.972565, 29.151716, 155f, 186f),
            drawing = R.drawable.drawing_cedrus_libani,
        ),
        CampusPlant(
            37, "Picea orientalis", "Doğu Ladini", R.string.plant_37_name, R.string.plant_37_desc,
            listOf(Native, Evergreen, Bird),
            PlantSpot(40.970676, 29.152956, 96f, 356f),
            drawing = R.drawable.drawing_picea_orientalis,
        ),
        CampusPlant(
            38, "Pinus nigra", "Karaçam", R.string.plant_38_name, R.string.plant_38_desc,
            listOf(Native, Evergreen, Shade, Bird),
            PlantSpot(40.971142, 29.153231, 139f, 337f),
            drawing = R.drawable.drawing_pinus_nigra,
        ),
        CampusPlant(
            39, "Camellia japonica", "Kamelya", R.string.plant_39_name, R.string.plant_39_desc,
            listOf(Evergreen, Bee),
            PlantSpot(40.972416, 29.152365, 175f, 205f),
            drawing = R.drawable.drawing_camellia_japonica,
        ),
        CampusPlant(
            40, "Acer campestre", "Ova Akçaağacı", R.string.plant_40_name, R.string.plant_40_desc,
            listOf(Native, Autumn, Bee, Bird),
            PlantSpot(40.971138, 29.153624, 160f, 357f),
            drawing = R.drawable.drawing_acer_campestre,
        ),
        CampusPlant(
            41, "Sequoia sempervirens", "Sekoya", R.string.plant_41_name, R.string.plant_41_desc,
            listOf(Evergreen, Shade),
            PlantSpot(40.970917, 29.152731, 98f, 327f),
            drawing = R.drawable.drawing_sequoia_sempervirens,
        ),
        CampusPlant(
            42, "Taxus baccata", "Porsuk", R.string.plant_42_name, R.string.plant_42_desc,
            listOf(Native, Evergreen, Bird, Poison),
            PlantSpot(40.971272, 29.153454, 159f, 340f),
            drawing = R.drawable.drawing_taxus_baccata,
        ),
        CampusPlant(
            43, "Liquidambar styraciflua", "Amber Ağacı", R.string.plant_43_name, R.string.plant_43_desc,
            listOf(Shade, Autumn, Fragrant),
            PlantSpot(40.971905, 29.152380, 144f, 242f),
            drawing = R.drawable.drawing_liquidambar_styraciflua,
        ),
        CampusPlant(
            44, "Punica granatum", "Nar", R.string.plant_44_name, R.string.plant_44_desc,
            listOf(Autumn, Bee, Bird, Edible),
            PlantSpot(40.972500, 29.150711, 95f, 116f),
            drawing = R.drawable.drawing_punica_granatum,
        ),
        CampusPlant(
            45, "Taxodium distichum", "Bataklık Servisi", R.string.plant_45_name, R.string.plant_45_desc,
            listOf(Autumn, Bird),
            PlantSpot(40.970940, 29.152842, 107f, 333f),
            drawing = R.drawable.drawing_taxodium_distichum,
        ),
        CampusPlant(
            46, "Salix babylonica", "Salkım Söğüt", R.string.plant_46_name, R.string.plant_46_desc,
            listOf(Shade, Bee),
            PlantSpot(40.973122, 29.151009, 150f, 89f),
            drawing = R.drawable.drawing_salix_babylonica,
        ),
        CampusPlant(
            47, "Castanea sativa", "Kestane", R.string.plant_47_name, R.string.plant_47_desc,
            listOf(Native, Shade, Autumn, Bee, Edible),
            PlantSpot(40.972252, 29.151861, 139f, 191f),
            drawing = R.drawable.drawing_castanea_sativa,
        ),
        CampusPlant(
            48, "Diospyros kaki", "Trabzon Hurması", R.string.plant_48_name, R.string.plant_48_desc,
            listOf(Autumn, Bird, Edible),
            PlantSpot(40.972870, 29.150829, 124f, 95f),
            drawing = R.drawable.drawing_diospyros_kaki,
        ),
        CampusPlant(
            49, "Nerium oleander", "Zakkum", R.string.plant_49_name, R.string.plant_49_desc,
            listOf(Native, Evergreen, Fragrant, Poison),
            PlantSpot(40.973244, 29.151081, 161f, 88f),
            drawing = R.drawable.drawing_nerium_oleander,
        ),
        CampusPlant(
            50, "Ficus carica", "İncir", R.string.plant_50_name, R.string.plant_50_desc,
            listOf(Native, Shade, Bird, Edible),
            PlantSpot(40.973099, 29.151161, 156f, 98f),
            drawing = R.drawable.drawing_ficus_carica,
        ),
    )

    val plantIds: Set<Int> = plants.map { it.id }.toSet()

    val buildings = listOf(
        Building(
            R.string.building_west_gate,
            listOf(52.5f, 59.7f, 50.6f, 66.7f, 45.5f, 71.8f, 38.5f, 73.7f, 31.5f, 71.8f, 26.4f, 66.7f, 24.5f, 59.7f, 26.4f, 52.7f, 31.5f, 47.6f, 38.5f, 45.7f, 45.5f, 47.6f, 50.6f, 52.7f),
        ),
        Building(
            R.string.building_main_gate,
            listOf(393.5f, 85.1f, 391.6f, 92.1f, 386.5f, 97.2f, 379.5f, 99.1f, 372.5f, 97.2f, 367.4f, 92.1f, 365.5f, 85.1f, 367.4f, 78.1f, 372.5f, 73.0f, 379.5f, 71.1f, 386.5f, 73.0f, 391.6f, 78.1f),
        ),
        Building(
            R.string.building_pharmacy,
            listOf(180.0f, 140.3f, 156.7f, 134.7f, 156.0f, 125.7f, 140.7f, 123.3f, 119.7f, 125.7f, 100.3f, 132.3f, 99.0f, 140.3f, 101.7f, 140.3f, 105.3f, 147.7f, 82.3f, 171.3f, 81.0f, 180.7f, 83.3f, 177.0f, 112.0f, 190.7f, 132.3f, 177.0f, 133.0f, 172.7f, 171.3f, 179.0f, 174.0f, 177.3f, 171.7f, 172.0f, 175.0f, 173.0f),
        ),
        Building(
            R.string.building_otag,
            listOf(231.3f, 124.7f, 226.3f, 131.0f, 227.0f, 140.0f, 232.7f, 143.7f, 241.7f, 142.7f, 245.7f, 138.0f, 244.7f, 128.0f, 240.0f, 124.3f),
        ),
        Building(
            R.string.building_rectorate,
            listOf(208.3f, 138.3f, 208.0f, 172.0f, 221.3f, 178.7f, 226.0f, 191.3f, 220.7f, 202.0f, 207.7f, 208.7f, 208.3f, 242.7f, 236.0f, 235.7f, 248.7f, 224.7f, 258.0f, 211.3f, 260.0f, 182.3f, 255.3f, 168.3f, 238.7f, 147.3f, 229.0f, 142.3f),
        ),
        Building(
            R.string.building_law,
            listOf(179.7f, 241.0f, 152.3f, 265.7f, 159.3f, 277.0f, 168.3f, 274.3f, 171.3f, 295.3f, 165.7f, 296.7f, 165.7f, 312.3f, 195.3f, 316.0f, 195.0f, 294.3f, 186.7f, 294.3f, 180.0f, 268.0f, 190.3f, 262.0f, 193.0f, 265.0f, 193.0f, 259.0f, 182.7f, 241.3f),
        ),
        Building(
            R.string.building_social,
            listOf(93.0f, 251.3f, 95.7f, 269.3f, 90.0f, 273.3f, 92.3f, 299.3f, 94.7f, 298.7f, 101.0f, 307.3f, 109.0f, 306.0f, 119.0f, 331.3f, 146.3f, 320.7f, 148.7f, 324.7f, 141.3f, 299.0f, 139.0f, 276.0f, 128.0f, 262.3f, 129.3f, 252.3f, 123.7f, 244.0f, 112.0f, 244.0f, 109.7f, 247.3f),
        ),
        Building(
            R.string.building_fine_arts,
            listOf(116.3f, 354.0f, 117.0f, 379.7f, 132.3f, 381.7f, 127.0f, 384.0f, 128.3f, 399.3f, 120.0f, 397.0f, 107.3f, 424.7f, 124.7f, 436.0f, 121.0f, 444.7f, 134.0f, 455.0f, 138.3f, 453.0f, 145.7f, 457.7f, 151.0f, 451.3f, 155.3f, 452.0f, 161.3f, 442.3f, 174.7f, 387.7f, 158.3f, 382.3f, 149.7f, 405.7f, 141.3f, 403.3f, 144.7f, 372.0f, 137.7f, 369.3f, 134.3f, 349.7f),
        ),
        Building(
            R.string.building_north_prep,
            listOf(151.3f, 488.3f, 137.3f, 529.3f, 155.3f, 534.7f, 168.0f, 503.7f, 168.7f, 493.7f),
        ),
        Building(
            R.string.building_guest_houses,
            listOf(118.3f, 602.0f, 112.3f, 620.3f, 126.7f, 624.7f, 132.0f, 614.0f, 132.0f, 606.0f),
        ),
        Building(
            R.string.building_guest_houses,
            listOf(124.3f, 626.0f, 114.3f, 623.7f, 111.0f, 640.7f, 113.3f, 636.3f, 123.0f, 638.3f),
        ),
        Building(
            R.string.building_west_dorms,
            listOf(240.7f, 80.3f, 217.0f, 73.3f, 187.3f, 69.7f, 183.7f, 65.0f, 153.7f, 69.7f, 136.0f, 68.3f, 130.0f, 71.0f, 103.0f, 72.7f, 96.7f, 70.3f, 96.0f, 73.0f, 49.7f, 74.7f, 51.3f, 99.0f, 64.0f, 99.0f, 65.0f, 87.3f, 168.3f, 80.0f, 211.0f, 84.3f, 240.7f, 92.7f),
        ),
        Building(
            R.string.building_commercial,
            listOf(278.7f, 57.3f, 270.3f, 54.0f, 249.0f, 62.0f, 241.3f, 61.7f, 241.0f, 71.7f, 253.7f, 72.7f, 255.3f, 84.0f, 252.0f, 80.7f, 239.0f, 80.3f, 239.0f, 92.7f, 257.0f, 98.3f, 282.7f, 93.0f),
        ),
        Building(
            R.string.building_north_dorms,
            listOf(242.3f, 254.7f, 239.0f, 257.0f, 239.0f, 264.7f, 229.7f, 289.3f, 226.7f, 291.0f, 201.7f, 365.3f, 202.0f, 372.3f, 178.3f, 437.0f, 178.0f, 446.3f, 165.7f, 474.7f, 171.3f, 479.7f, 186.7f, 443.3f, 212.0f, 369.0f, 211.0f, 364.3f, 248.7f, 257.0f),
        ),
        Building(
            R.string.building_h_block,
            listOf(140.3f, 535.3f, 133.0f, 556.7f, 125.7f, 555.7f, 120.7f, 570.0f, 126.0f, 575.3f, 119.0f, 598.3f, 131.7f, 601.7f, 153.3f, 543.7f, 152.7f, 538.0f),
        ),
    )
}
