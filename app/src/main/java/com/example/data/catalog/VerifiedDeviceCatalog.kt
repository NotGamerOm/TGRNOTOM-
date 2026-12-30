package com.example.data.catalog

import com.example.data.model.DeviceSpec

object VerifiedDeviceCatalog {
    val brands: List<String> = listOf(
        "Samsung",
        "Redmi",
        "Xiaomi",
        "POCO",
        "Realme",
        "OPPO",
        "Vivo",
        "iPhone",
        "OnePlus",
        "Motorola",
        "iQOO"
    )

    private fun spec(
        id: String,
        brand: String,
        model: String,
        ram: List<Long>,
        hz: Long,
        touch: Long,
        inches: Double,
        chipset: String,
        dpi: Long,
        offset: Long,
        year: Long
    ) = DeviceSpec(
        id = id,
        brand = brand,
        model = model,
        ramOptionsGb = ram,
        refreshRateHz = hz,
        touchSamplingHz = touch,
        screenInches = inches,
        chipset = chipset,
        dpiHint = dpi,
        baseGeneralOffset = offset,
        releaseYear = year,
        source = "VERIFIED"
    )

    val devices: List<DeviceSpec> = listOf(
        // --- Samsung (10) ---
        spec("sam_s25_ultra", "Samsung", "Galaxy S25 Ultra", listOf(12L, 16L), 120L, 240L, 6.9, "Snapdragon 8 Elite", 500L, 4L, 2025L),
        spec("sam_s24_ultra", "Samsung", "Galaxy S24 Ultra", listOf(12L), 120L, 240L, 6.8, "Snapdragon 8 Gen 3", 480L, 4L, 2024L),
        spec("sam_s24", "Samsung", "Galaxy S24", listOf(8L), 120L, 240L, 6.2, "Exynos 2400 / SD 8 Gen 3", 460L, 8L, 2024L),
        spec("sam_s23_ultra", "Samsung", "Galaxy S23 Ultra", listOf(8L, 12L), 120L, 240L, 6.8, "Snapdragon 8 Gen 2", 480L, 4L, 2023L),
        spec("sam_s23_fe", "Samsung", "Galaxy S23 FE", listOf(8L), 120L, 240L, 6.4, "Exynos 2200 / SD 8 Gen 1", 450L, 6L, 2023L),
        spec("sam_a55_5g", "Samsung", "Galaxy A55 5G", listOf(8L, 12L), 120L, 240L, 6.6, "Exynos 1480", 440L, 6L, 2024L),
        spec("sam_a35_5g", "Samsung", "Galaxy A35 5G", listOf(6L, 8L), 120L, 240L, 6.6, "Exynos 1380", 430L, 8L, 2024L),
        spec("sam_a15_5g", "Samsung", "Galaxy A15 5G", listOf(4L, 6L, 8L), 90L, 180L, 6.5, "Dimensity 6100+", 411L, 12L, 2024L),
        spec("sam_m35_5g", "Samsung", "Galaxy M35 5G", listOf(6L, 8L), 120L, 240L, 6.6, "Exynos 1380", 430L, 8L, 2024L),
        spec("sam_f55_5g", "Samsung", "Galaxy F55 5G", listOf(8L, 12L), 120L, 240L, 6.7, "Snapdragon 7 Gen 1", 440L, 6L, 2024L),

        // --- Redmi (8) ---
        spec("red_note14_pp", "Redmi", "Note 14 Pro+ 5G", listOf(8L, 12L), 120L, 240L, 6.67, "Snapdragon 7s Gen 3", 460L, 5L, 2024L),
        spec("red_note13_pp", "Redmi", "Note 13 Pro+ 5G", listOf(8L, 12L, 16L), 120L, 240L, 6.67, "Dimensity 7200 Ultra", 460L, 5L, 2024L),
        spec("red_note13_pro", "Redmi", "Note 13 Pro 5G", listOf(8L, 12L), 120L, 240L, 6.67, "Snapdragon 7s Gen 2", 450L, 6L, 2024L),
        spec("red_note13_5g", "Redmi", "Note 13 5G", listOf(6L, 8L, 12L), 120L, 240L, 6.67, "Dimensity 6080", 430L, 10L, 2024L),
        spec("red_note12_pro", "Redmi", "Note 12 Pro 5G", listOf(6L, 8L, 12L), 120L, 240L, 6.67, "Dimensity 1080", 440L, 8L, 2023L),
        spec("red_13c_5g", "Redmi", "13C 5G", listOf(4L, 6L, 8L), 90L, 180L, 6.74, "Dimensity 6100+", 411L, 14L, 2023L),
        spec("red_12_5g", "Redmi", "12 5G", listOf(4L, 6L, 8L), 90L, 180L, 6.79, "Snapdragon 4 Gen 2", 411L, 13L, 2023L),
        spec("red_k70", "Redmi", "K70", listOf(12L, 16L), 120L, 480L, 6.67, "Snapdragon 8 Gen 2", 480L, -2L, 2023L),

        // --- Xiaomi (6) ---
        spec("xia_15", "Xiaomi", "15", listOf(12L, 16L), 120L, 300L, 6.36, "Snapdragon 8 Elite", 480L, 2L, 2024L),
        spec("xia_14_ultra", "Xiaomi", "14 Ultra", listOf(16L), 120L, 240L, 6.73, "Snapdragon 8 Gen 3", 480L, 2L, 2024L),
        spec("xia_14", "Xiaomi", "14", listOf(12L), 120L, 240L, 6.36, "Snapdragon 8 Gen 3", 470L, 4L, 2024L),
        spec("xia_13_pro", "Xiaomi", "13 Pro", listOf(8L, 12L), 120L, 240L, 6.73, "Snapdragon 8 Gen 2", 470L, 3L, 2023L),
        spec("xia_12_pro", "Xiaomi", "12 Pro", listOf(8L, 12L), 120L, 480L, 6.73, "Snapdragon 8 Gen 1", 460L, -1L, 2022L),
        spec("xia_11t_pro", "Xiaomi", "11T Pro", listOf(8L, 12L), 120L, 480L, 6.67, "Snapdragon 888", 450L, 0L, 2021L),

        // --- POCO (7) ---
        spec("poco_f6_pro", "POCO", "F6 Pro", listOf(12L, 16L), 120L, 480L, 6.67, "Snapdragon 8 Gen 2", 490L, -2L, 2024L),
        spec("poco_f6", "POCO", "F6 5G", listOf(8L, 12L), 120L, 480L, 6.67, "Snapdragon 8s Gen 3", 480L, -1L, 2024L),
        spec("poco_x6_pro", "POCO", "X6 Pro 5G", listOf(8L, 12L), 120L, 480L, 6.67, "Dimensity 8300 Ultra", 480L, -2L, 2024L),
        spec("poco_x6_5g", "POCO", "X6 5G", listOf(8L, 12L), 120L, 240L, 6.67, "Snapdragon 7s Gen 2", 450L, 6L, 2024L),
        spec("poco_f5_5g", "POCO", "F5 5G", listOf(8L, 12L), 120L, 240L, 6.67, "Snapdragon 7+ Gen 2", 460L, 4L, 2023L),
        spec("poco_m6_pro", "POCO", "M6 Pro 5G", listOf(4L, 6L, 8L), 90L, 240L, 6.79, "Snapdragon 4 Gen 2", 420L, 11L, 2023L),
        spec("poco_x5_pro", "POCO", "X5 Pro 5G", listOf(6L, 8L), 120L, 240L, 6.67, "Snapdragon 778G", 450L, 6L, 2023L),

        // --- Realme (7) ---
        spec("rlm_gt6", "Realme", "GT 6", listOf(8L, 12L, 16L), 120L, 360L, 6.78, "Snapdragon 8s Gen 3", 480L, 0L, 2024L),
        spec("rlm_gt_neo6_se", "Realme", "GT Neo 6 SE", listOf(8L, 12L, 16L), 120L, 360L, 6.78, "Snapdragon 7+ Gen 3", 470L, 0L, 2024L),
        spec("rlm_13_pp", "Realme", "13 Pro+ 5G", listOf(8L, 12L), 120L, 240L, 6.7, "Snapdragon 7s Gen 2", 450L, 6L, 2024L),
        spec("rlm_12_pp", "Realme", "12 Pro+ 5G", listOf(8L, 12L), 120L, 240L, 6.7, "Snapdragon 7s Gen 2", 450L, 6L, 2024L),
        spec("rlm_narzo_70p", "Realme", "Narzo 70 Pro 5G", listOf(8L), 120L, 240L, 6.67, "Dimensity 7050", 440L, 7L, 2024L),
        spec("rlm_p1_pro", "Realme", "P1 Pro 5G", listOf(8L), 120L, 240L, 6.7, "Snapdragon 6 Gen 1", 435L, 8L, 2024L),
        spec("rlm_c67_5g", "Realme", "C67 5G", listOf(4L, 6L), 120L, 180L, 6.72, "Dimensity 6100+", 411L, 13L, 2023L),

        // --- OPPO (6) ---
        spec("oppo_find_x8p", "OPPO", "Find X8 Pro", listOf(12L, 16L), 120L, 240L, 6.78, "Dimensity 9400", 480L, 2L, 2024L),
        spec("oppo_reno12p", "OPPO", "Reno 12 Pro 5G", listOf(12L), 120L, 240L, 6.7, "Dimensity 7300-Energy", 450L, 6L, 2024L),
        spec("oppo_reno11", "OPPO", "Reno 11 5G", listOf(8L, 12L), 120L, 240L, 6.7, "Dimensity 7050", 440L, 7L, 2024L),
        spec("oppo_f27_pp", "OPPO", "F27 Pro+ 5G", listOf(8L), 120L, 240L, 6.7, "Dimensity 7050", 440L, 7L, 2024L),
        spec("oppo_k12x", "OPPO", "K12x 5G", listOf(6L, 8L), 120L, 240L, 6.67, "Dimensity 6300", 425L, 10L, 2024L),
        spec("oppo_a79", "OPPO", "A79 5G", listOf(8L), 90L, 180L, 6.72, "Dimensity 6020", 411L, 12L, 2023L),

        // --- Vivo (7) ---
        spec("vivo_x200p", "Vivo", "X200 Pro", listOf(12L, 16L), 120L, 240L, 6.78, "Dimensity 9400", 480L, 2L, 2024L),
        spec("vivo_v40p", "Vivo", "V40 Pro 5G", listOf(8L, 12L), 120L, 240L, 6.78, "Dimensity 9200+", 460L, 4L, 2024L),
        spec("vivo_v30", "Vivo", "V30 5G", listOf(8L, 12L), 120L, 240L, 6.78, "Snapdragon 7 Gen 3", 455L, 5L, 2024L),
        spec("vivo_t3_ultra", "Vivo", "T3 Ultra", listOf(8L, 12L), 120L, 300L, 6.78, "Dimensity 9200+", 470L, 2L, 2024L),
        spec("vivo_t3_pro", "Vivo", "T3 Pro 5G", listOf(8L), 120L, 300L, 6.77, "Snapdragon 7 Gen 3", 460L, 4L, 2024L),
        spec("vivo_y200", "Vivo", "Y200 5G", listOf(8L), 120L, 240L, 6.67, "Snapdragon 4 Gen 1", 430L, 10L, 2023L),
        spec("vivo_y28", "Vivo", "Y28 5G", listOf(4L, 6L, 8L), 90L, 180L, 6.56, "Dimensity 6020", 411L, 13L, 2024L),

        // --- iPhone (10) ---
        spec("iph_16_pm", "iPhone", "iPhone 16 Pro Max", listOf(8L), 120L, 240L, 6.9, "Apple A18 Pro", 460L, 0L, 2024L),
        spec("iph_16_p", "iPhone", "iPhone 16 Pro", listOf(8L), 120L, 240L, 6.3, "Apple A18 Pro", 460L, 2L, 2024L),
        spec("iph_16", "iPhone", "iPhone 16", listOf(8L), 60L, 120L, 6.1, "Apple A18", 440L, 10L, 2024L),
        spec("iph_15_pm", "iPhone", "iPhone 15 Pro Max", listOf(8L), 120L, 240L, 6.7, "Apple A17 Pro", 460L, 0L, 2023L),
        spec("iph_15", "iPhone", "iPhone 15", listOf(6L), 60L, 120L, 6.1, "Apple A16 Bionic", 440L, 11L, 2023L),
        spec("iph_14_p", "iPhone", "iPhone 14 Pro", listOf(6L), 120L, 240L, 6.1, "Apple A16 Bionic", 450L, 4L, 2022L),
        spec("iph_13", "iPhone", "iPhone 13", listOf(4L), 60L, 120L, 6.1, "Apple A15 Bionic", 440L, 12L, 2021L),
        spec("iph_12", "iPhone", "iPhone 12", listOf(4L), 60L, 120L, 6.1, "Apple A14 Bionic", 435L, 13L, 2020L),
        spec("iph_11", "iPhone", "iPhone 11", listOf(4L), 60L, 120L, 6.1, "Apple A13 Bionic", 425L, 15L, 2019L),
        spec("iph_se3", "iPhone", "iPhone SE (3rd Gen)", listOf(4L), 60L, 120L, 4.7, "Apple A15 Bionic", 411L, 18L, 2022L),

        // --- OnePlus (7) ---
        spec("op_13", "OnePlus", "OnePlus 13", listOf(12L, 16L, 24L), 120L, 360L, 6.82, "Snapdragon 8 Elite", 490L, -1L, 2025L),
        spec("op_12", "OnePlus", "OnePlus 12", listOf(12L, 16L), 120L, 360L, 6.82, "Snapdragon 8 Gen 3", 485L, 0L, 2024L),
        spec("op_12r", "OnePlus", "OnePlus 12R", listOf(8L, 16L), 120L, 360L, 6.78, "Snapdragon 8 Gen 2", 480L, 0L, 2024L),
        spec("op_nord4", "OnePlus", "Nord 4 5G", listOf(8L, 12L), 120L, 240L, 6.74, "Snapdragon 7+ Gen 3", 465L, 4L, 2024L),
        spec("op_nord_ce4", "OnePlus", "Nord CE 4 5G", listOf(8L), 120L, 240L, 6.7, "Snapdragon 7 Gen 3", 455L, 5L, 2024L),
        spec("op_11r", "OnePlus", "11R 5G", listOf(8L, 16L), 120L, 360L, 6.74, "Snapdragon 8+ Gen 1", 475L, 0L, 2023L),
        spec("op_ce3_lite", "OnePlus", "Nord CE 3 Lite 5G", listOf(8L), 120L, 240L, 6.72, "Snapdragon 695", 435L, 9L, 2023L),

        // --- Motorola (6) ---
        spec("moto_e50_ultra", "Motorola", "Edge 50 Ultra", listOf(12L), 144L, 360L, 6.7, "Snapdragon 8s Gen 3", 485L, -3L, 2024L),
        spec("moto_e50_pro", "Motorola", "Edge 50 Pro", listOf(8L, 12L), 144L, 360L, 6.7, "Snapdragon 7 Gen 3", 470L, -2L, 2024L),
        spec("moto_e50_fus", "Motorola", "Edge 50 Fusion", listOf(8L, 12L), 144L, 360L, 6.7, "Snapdragon 7s Gen 2", 465L, -1L, 2024L),
        spec("moto_e40_neo", "Motorola", "Edge 40 Neo", listOf(8L, 12L), 144L, 360L, 6.55, "Dimensity 7030", 460L, 0L, 2023L),
        spec("moto_g85", "Motorola", "Moto G85 5G", listOf(8L, 12L), 120L, 240L, 6.67, "Snapdragon 6s Gen 3", 440L, 7L, 2024L),
        spec("moto_g64", "Motorola", "Moto G64 5G", listOf(8L, 12L), 120L, 240L, 6.5, "Dimensity 7025", 435L, 9L, 2024L),

        // --- iQOO (7) ---
        spec("iqoo_13", "iQOO", "iQOO 13", listOf(12L, 16L), 144L, 360L, 6.82, "Snapdragon 8 Elite", 500L, -4L, 2024L),
        spec("iqoo_12", "iQOO", "iQOO 12", listOf(12L, 16L), 144L, 360L, 6.78, "Snapdragon 8 Gen 3", 495L, -3L, 2023L),
        spec("iqoo_neo9p", "iQOO", "Neo 9 Pro", listOf(8L, 12L), 144L, 360L, 6.78, "Snapdragon 8 Gen 2", 490L, -3L, 2024L),
        spec("iqoo_z9s_p", "iQOO", "Z9s Pro 5G", listOf(8L, 12L), 120L, 300L, 6.77, "Snapdragon 7 Gen 3", 465L, 2L, 2024L),
        spec("iqoo_z9_turbo", "iQOO", "Z9 Turbo", listOf(12L, 16L), 144L, 360L, 6.78, "Snapdragon 8s Gen 3", 485L, -2L, 2024L),
        spec("iqoo_z9_5g", "iQOO", "Z9 5G", listOf(8L), 120L, 300L, 6.67, "Dimensity 7200", 455L, 3L, 2024L),
        spec("iqoo_neo7p", "iQOO", "Neo 7 Pro", listOf(8L, 12L), 120L, 360L, 6.78, "Snapdragon 8+ Gen 1", 480L, -1L, 2023L)
    )
}
