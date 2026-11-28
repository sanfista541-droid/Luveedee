package com.example.data.catalog

import com.example.data.model.ColorOption
import com.example.data.model.DeviceSpecs
import com.example.data.model.ProductCategory
import com.example.data.model.StorageOption
import com.example.data.model.StoreProduct

data class TradeInEligibleDevice(
    val modelName: String,
    val brand: String,
    val baseMintValue: Double
)

object StoreCatalog {

    val freeGifts: List<String> = listOf(
        "Clear MagSafe Armor Case",
        "Tempered Sapphire Screen Protector",
        "Braided 100W USB-C Fast Cable",
        "20W USB-C GaN Wall Charger"
    )

    val brands: List<String> = listOf(
        "All",
        "Apple",
        "Samsung",
        "Google",
        "Xiaomi",
        "OnePlus",
        "OPPO",
        "Vivo",
        "Motorola",
        "Sony",
        "Nothing",
        "Asus",
        "Honor",
        "Realme",
        "Huawei",
        "VoltGear"
    )

    val tradeInDevices: List<TradeInEligibleDevice> = listOf(
        TradeInEligibleDevice("iPhone 15 Pro Max", "Apple", 650.0),
        TradeInEligibleDevice("iPhone 15 Pro", "Apple", 560.0),
        TradeInEligibleDevice("iPhone 15", "Apple", 470.0),
        TradeInEligibleDevice("iPhone 14 Pro Max", "Apple", 490.0),
        TradeInEligibleDevice("iPhone 14 Pro", "Apple", 450.0),
        TradeInEligibleDevice("iPhone 13", "Apple", 290.0),
        TradeInEligibleDevice("Galaxy S24 Ultra", "Samsung", 580.0),
        TradeInEligibleDevice("Galaxy S23 Ultra", "Samsung", 430.0),
        TradeInEligibleDevice("Galaxy Z Fold5", "Samsung", 520.0),
        TradeInEligibleDevice("Pixel 8 Pro", "Google", 390.0),
        TradeInEligibleDevice("Pixel 7 Pro", "Google", 260.0),
        TradeInEligibleDevice("OnePlus 12", "OnePlus", 340.0),
        TradeInEligibleDevice("Xiaomi 14 Ultra", "Xiaomi", 440.0)
    )

    val tradeInStorageBonuses: Map<String, Double> = mapOf(
        "128GB" to 0.0,
        "256GB" to 40.0,
        "512GB" to 80.0,
        "1TB" to 120.0
    )

    val products: List<StoreProduct> = listOf(
        // --- APPLE LINEUP ---
        StoreProduct(
            id = "iphone_16_pro_max",
            brand = "Apple",
            name = "iPhone 16 Pro Max",
            tagline = "Grade 5 titanium. 4K 120fps Dolby Vision. A18 Pro silicon.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1199.0,
            originalPrice = null,
            rating = 4.9,
            reviewCount = 1842,
            inStockCount = 14,
            featured = true,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Natural Titanium", 0xFF9C988F),
                ColorOption("Black Titanium", 0xFF1E2024),
                ColorOption("Desert Titanium", 0xFFC5A88D),
                ColorOption("White Titanium", 0xFFEAECEF)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 200.0),
                StorageOption("1TB", 400.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.9\" Super Retina XDR LTPO OLED, 120Hz",
                processor = "Apple A18 Pro (3nm 6-Core GPU)",
                camera = "48MP Fusion + 48MP Ultra Wide + 12MP 5x Telephoto",
                battery = "4,685 mAh • Up to 33 hrs video playback",
                charging = "45W USB-C + 25W MagSafe Qi2",
                connectivity = "5G mmWave/Sub-6, Wi-Fi 7, Satellite SOS",
                durability = "Ceramic Shield • IP68 (6m, 30 min)"
            ),
            highlights = listOf(
                "Dedicated Camera Control capacitive sapphire button",
                "Zero-shutter-lag 48MP ProRAW & 4K120 cinema capture",
                "Includes free protective gift & insured 2-day shipping"
            )
        ),
        StoreProduct(
            id = "iphone_16_pro",
            brand = "Apple",
            name = "iPhone 16 Pro",
            tagline = "Compact Grade 5 titanium powerhouse with 5x tetraprism telephoto.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 999.0,
            originalPrice = null,
            rating = 4.9,
            reviewCount = 1520,
            inStockCount = 19,
            featured = true,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Desert Titanium", 0xFFC5A88D),
                ColorOption("Natural Titanium", 0xFF9C988F),
                ColorOption("Black Titanium", 0xFF1E2024),
                ColorOption("White Titanium", 0xFFEAECEF)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0),
                StorageOption("512GB", 300.0),
                StorageOption("1TB", 500.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.3\" Super Retina XDR ProMotion 120Hz",
                processor = "Apple A18 Pro (3nm)",
                camera = "48MP Fusion + 48MP UW + 12MP 5x Telephoto",
                battery = "3,582 mAh • Up to 27 hrs video playback",
                charging = "USB-C PD + 25W MagSafe Qi2",
                connectivity = "5G Dual eSIM, Wi-Fi 7, UWB Gen 2",
                durability = "Ceramic Shield • IP68"
            ),
            highlights = listOf(
                "Same Pro camera trio & A18 Pro speed in a 6.3-inch frame",
                "Studio-quality 4-mic array with Spatial Audio Mix",
                "Factory unlocked for worldwide 5G bands"
            )
        ),
        StoreProduct(
            id = "iphone_16_plus",
            brand = "Apple",
            name = "iPhone 16 Plus",
            tagline = "Big 6.7-inch Super Retina display with marathon battery endurance.",
            category = ProductCategory.EVERYDAY,
            basePrice = 899.0,
            originalPrice = null,
            rating = 4.8,
            reviewCount = 870,
            inStockCount = 16,
            featured = false,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Ultramarine", 0xFF4F6DF5),
                ColorOption("Teal", 0xFF5FA8A6),
                ColorOption("Pink", 0xFFF29EC8),
                ColorOption("Black", 0xFF1F2227)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0),
                StorageOption("512GB", 300.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.7\" Super Retina XDR OLED, 2000 nits",
                processor = "Apple A18 (3nm)",
                camera = "48MP Fusion 2x Telephoto + 12MP Macro UW",
                battery = "4,674 mAh • Up to 27 hrs video playback",
                charging = "USB-C Fast Charge + 25W MagSafe",
                connectivity = "5G, Wi-Fi 7, Thread, Satellite SOS",
                durability = "Latest-gen Ceramic Shield • IP68"
            ),
            highlights = listOf(
                "Action Button & Camera Control built right into color-infused glass",
                "Spatial photo & video capture for Vision ecosystems",
                "Factory sealed Apple retail packaging"
            )
        ),
        StoreProduct(
            id = "iphone_16",
            brand = "Apple",
            name = "iPhone 16",
            tagline = "A18 chip, Action Button, and 48MP Fusion camera in a crisp 6.1\" size.",
            category = ProductCategory.EVERYDAY,
            basePrice = 799.0,
            originalPrice = null,
            rating = 4.8,
            reviewCount = 1310,
            inStockCount = 26,
            featured = true,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Teal", 0xFF5FA8A6),
                ColorOption("Ultramarine", 0xFF4F6DF5),
                ColorOption("White", 0xFFF4F6F9),
                ColorOption("Black", 0xFF1F2227)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0),
                StorageOption("512GB", 300.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.1\" Super Retina XDR OLED",
                processor = "Apple A18 (3nm 5-Core GPU)",
                camera = "48MP Fusion + 12MP Ultra Wide Macro",
                battery = "3,561 mAh • Up to 22 hrs video playback",
                charging = "USB-C + 25W MagSafe Qi2",
                connectivity = "5G, Wi-Fi 7, Bluetooth 5.3",
                durability = "Aerospace Aluminum • Ceramic Shield • IP68"
            ),
            highlights = listOf(
                "Two generations faster Neural Engine on A18",
                "Hardware Camera Control for instant exposure & zoom",
                "Eligible for $100 Welcome Bonus at checkout"
            )
        ),
        StoreProduct(
            id = "iphone_16e",
            brand = "Apple",
            name = "iPhone 16e",
            tagline = "A18 speed, Apple C1 5G modem, and all-day battery at $599.",
            category = ProductCategory.EVERYDAY,
            basePrice = 599.0,
            originalPrice = null,
            rating = 4.7,
            reviewCount = 615,
            inStockCount = 30,
            featured = false,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Matte Black", 0xFF1D2025),
                ColorOption("Matte White", 0xFFF3F4F6)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0),
                StorageOption("512GB", 300.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.1\" Super Retina XDR OLED",
                processor = "Apple A18 + Apple C1 5G Modem",
                camera = "48MP 2-in-1 Fusion Camera + 12MP TrueDepth",
                battery = "Up to 26 hrs video playback",
                charging = "USB-C Fast Charge + Qi Wireless",
                connectivity = "5G Sub-6, Wi-Fi 6, Satellite Messages",
                durability = "Ceramic Shield • IP68"
            ),
            highlights = listOf(
                "Best battery life ever in a 6.1-inch iPhone",
                "USB-C universal charging & customizable Action Button",
                "Zero carrier bloatware, factory unlocked"
            )
        ),
        StoreProduct(
            id = "iphone_15",
            brand = "Apple",
            name = "iPhone 15",
            tagline = "Dynamic Island, USB-C, and 48MP Main sensor at a lower value tier.",
            category = ProductCategory.EVERYDAY,
            basePrice = 699.0,
            originalPrice = 799.0,
            rating = 4.8,
            reviewCount = 2410,
            inStockCount = 15,
            featured = false,
            newArrival = false,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Blue", 0xFFD6E5F5),
                ColorOption("Black", 0xFF22252A),
                ColorOption("Green", 0xFFD4E7D4)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "AT&T", "Verizon"),
            specs = DeviceSpecs(
                display = "6.1\" Super Retina XDR OLED, 2000 nits",
                processor = "Apple A16 Bionic",
                camera = "48MP Main (2x Telephoto Crop) + 12MP UW",
                battery = "3,349 mAh • Up to 20 hrs video playback",
                charging = "USB-C + 15W MagSafe",
                connectivity = "5G, Wi-Fi 6, UWB Gen 2",
                durability = "Ceramic Shield • IP68"
            ),
            highlights = listOf(
                "Dynamic Island live alerts & color-infused matte back",
                "Factory sealed Apple warranty included",
                "Save $100 off original retail plus Welcome Bonus"
            )
        ),

        // --- SAMSUNG LINEUP ---
        StoreProduct(
            id = "galaxy_s25_ultra",
            brand = "Samsung",
            name = "Galaxy S25 Ultra",
            tagline = "200MP quad-telephoto powerhouse with built-in Titanium S Pen.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1299.0,
            originalPrice = 1349.0,
            rating = 4.8,
            reviewCount = 1390,
            inStockCount = 9,
            featured = true,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Titanium Silverblue", 0xFF6B85A3),
                ColorOption("Titanium Black", 0xFF1A1C20),
                ColorOption("Titanium Gray", 0xFF8C8F94),
                ColorOption("Titanium Whitesilver", 0xFFDDE2E8)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 120.0),
                StorageOption("1TB", 360.0)
            ),
            carrierOptions = listOf("Unlocked", "Verizon", "T-Mobile", "AT&T"),
            specs = DeviceSpecs(
                display = "6.9\" QHD+ Dynamic AMOLED 2X, Anti-Reflective",
                processor = "Snapdragon 8 Elite for Galaxy (3nm)",
                camera = "200MP Main + 50MP UW + 50MP 5x + 10MP 3x",
                battery = "5,000 mAh • All-day adaptive power",
                charging = "45W Super Fast 2.0 + 15W Wireless",
                connectivity = "5G Dual-SIM, Wi-Fi 7, UWB, Bluetooth 5.4",
                durability = "Gorilla Armor 2 • Titanium Frame • IP68"
            ),
            highlights = listOf(
                "Corning Gorilla Armor 2 cuts glare by 75% outdoors",
                "Integrated S Pen for instant markup & precision editing",
                "7 years of OS & security updates guaranteed"
            )
        ),
        StoreProduct(
            id = "galaxy_s25_plus",
            brand = "Samsung",
            name = "Galaxy S25+",
            tagline = "6.7\" QHD+ AMOLED with Snapdragon 8 Elite in a slim armor frame.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 999.0,
            originalPrice = null,
            rating = 4.7,
            reviewCount = 742,
            inStockCount = 14,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Navy", 0xFF21375C),
                ColorOption("Icyblue", 0xFFB8D4EB),
                ColorOption("Silver Shadow", 0xFF8E95A0)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 120.0)
            ),
            carrierOptions = listOf("Unlocked", "Verizon", "T-Mobile", "AT&T"),
            specs = DeviceSpecs(
                display = "6.7\" QHD+ Dynamic AMOLED 2X, 120Hz",
                processor = "Snapdragon 8 Elite (3nm) • 12GB RAM",
                camera = "50MP OIS + 12MP UW + 10MP 3x Optical",
                battery = "4,900 mAh • 30 hrs video",
                charging = "45W Wired + 15W Qi2 Ready",
                connectivity = "5G, Wi-Fi 7, UWB, Dual eSIM",
                durability = "Armor Aluminum 2 • IP68"
            ),
            highlights = listOf(
                "Ultra-thin 7.3mm chassis with 4,900mAh endurance",
                "ProScaler display engine sharpens HD content to QHD+",
                "Free shipping + complimentary gift included"
            )
        ),
        StoreProduct(
            id = "galaxy_z_fold6",
            brand = "Samsung",
            name = "Galaxy Z Fold6",
            tagline = "Pocket-sized 7.6-inch tablet workstation with dual Armor hinge.",
            category = ProductCategory.FOLDABLES,
            basePrice = 1799.0,
            originalPrice = 1899.0,
            rating = 4.7,
            reviewCount = 528,
            inStockCount = 6,
            featured = true,
            newArrival = true,
            drawableKey = "foldable",
            colorOptions = listOf(
                ColorOption("Silver Shadow", 0xFF8A919B),
                ColorOption("Navy", 0xFF1D2E4E),
                ColorOption("Crafted Black", 0xFF181A1E)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 120.0),
                StorageOption("1TB", 360.0)
            ),
            carrierOptions = listOf("Unlocked", "Verizon", "AT&T", "T-Mobile"),
            specs = DeviceSpecs(
                display = "7.6\" Inner Foldable AMOLED + 6.3\" Cover Screen",
                processor = "Snapdragon 8 Gen 3 for Galaxy",
                camera = "50MP OIS Wide + 12MP UW + 10MP 3x Telephoto",
                battery = "4,400 mAh Dual-Cell",
                charging = "25W Wired + 15W Wireless PowerShare",
                connectivity = "5G, Wi-Fi 6E, Dual eSIM + Physical SIM",
                durability = "Enhanced Armor Aluminum • IP48 Dust & Water"
            ),
            highlights = listOf(
                "Slimmer 239g chassis with zero-gap FlexHinge",
                "Run 3 side-by-side split-screen apps simultaneously",
                "FlexCam hands-free tripod shooting at any angle"
            )
        ),
        StoreProduct(
            id = "galaxy_z_flip6",
            brand = "Samsung",
            name = "Galaxy Z Flip6",
            tagline = "Iconic pocketable clamshell with 50MP camera & FlexWindow.",
            category = ProductCategory.FOLDABLES,
            basePrice = 1099.0,
            originalPrice = 1149.0,
            rating = 4.7,
            reviewCount = 610,
            inStockCount = 11,
            featured = false,
            newArrival = true,
            drawableKey = "foldable",
            colorOptions = listOf(
                ColorOption("Blue", 0xFF7CA7D9),
                ColorOption("Mint", 0xFFA2D6BE),
                ColorOption("Silver Shadow", 0xFF8A919B)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 120.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.7\" FHD+ Foldable AMOLED + 3.4\" FlexWindow",
                processor = "Snapdragon 8 Gen 3 • 12GB RAM",
                camera = "50MP Dual Pixel + 12MP Ultra Wide",
                battery = "4,000 mAh • Vapor Chamber Cooled",
                charging = "25W Wired + 15W Wireless",
                connectivity = "5G, Wi-Fi 6E, NFC",
                durability = "Armor Aluminum • IP48"
            ),
            highlights = listOf(
                "Camcorder Grip & Auto Zoom in half-folded FlexMode",
                "Reply to texts & check widgets without unfolding",
                "Includes free protective gift & free 2-day delivery"
            )
        ),
        StoreProduct(
            id = "galaxy_a55_5g",
            brand = "Samsung",
            name = "Galaxy A55 5G",
            tagline = "Brushed metal frame, microSD expansion, and 120Hz Super AMOLED.",
            category = ProductCategory.EVERYDAY,
            basePrice = 429.0,
            originalPrice = 479.0,
            rating = 4.5,
            reviewCount = 1120,
            inStockCount = 22,
            featured = false,
            newArrival = false,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Awesome Navy", 0xFF1F2B44),
                ColorOption("Awesome Iceblue", 0xFFB8D4EB)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 60.0)
            ),
            carrierOptions = listOf("Unlocked", "AT&T", "T-Mobile"),
            specs = DeviceSpecs(
                display = "6.6\" FHD+ Super AMOLED 120Hz",
                processor = "Exynos 1480 Octa-Core",
                camera = "50MP OIS + 12MP UW + 5MP Macro",
                battery = "5,000 mAh • Two-day endurance",
                charging = "25W Super Fast Charging",
                connectivity = "5G, Wi-Fi 6, microSD up to 1TB",
                durability = "Gorilla Glass Victus+ • IP67"
            ),
            highlights = listOf(
                "Expandable microSD slot up to 1TB for offline media",
                "Knox Vault hardware security for PINs & biometrics",
                "Bright Vision Booster panel for outdoor clarity"
            )
        ),

        // --- GOOGLE PIXEL LINEUP ---
        StoreProduct(
            id = "pixel_9_pro_xl",
            brand = "Google",
            name = "Pixel 9 Pro XL",
            tagline = "Pro triple rear camera bar with clean Android & Tensor G4.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1099.0,
            originalPrice = 1199.0,
            rating = 4.8,
            reviewCount = 964,
            inStockCount = 18,
            featured = true,
            newArrival = false,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Obsidian", 0xFF1D2025),
                ColorOption("Hazel", 0xFF7D857C),
                ColorOption("Porcelain", 0xFFF2EFE9),
                ColorOption("Rose Quartz", 0xFFD9B4B8)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0),
                StorageOption("512GB", 220.0),
                StorageOption("1TB", 440.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "Verizon", "AT&T"),
            specs = DeviceSpecs(
                display = "6.8\" Super Actua LTPO OLED, 3000 nits peak",
                processor = "Google Tensor G4 + Titan M2 Security",
                camera = "50MP Octa PD + 48MP UW + 48MP 5x Super Res",
                battery = "5,060 mAh • 100-hr Extreme Battery Saver",
                charging = "37W Wired Fast Charge + Pixel Stand 23W",
                connectivity = "5G Sub-6/mmWave, Wi-Fi 7, Thread, UWB",
                durability = "Gorilla Glass Victus 2 • IP68"
            ),
            highlights = listOf(
                "16GB RAM standard for effortless multitasking",
                "Super Actua 3,000-nit HDR panel readable in harsh sun",
                "Best-in-class Night Sight & 30x Super Res Zoom"
            )
        ),
        StoreProduct(
            id = "pixel_9_pro_fold",
            brand = "Google",
            name = "Pixel 9 Pro Fold",
            tagline = "Ultra-thin 5.1mm unfolded profile with expansive 8-inch Super Actua Flex.",
            category = ProductCategory.FOLDABLES,
            basePrice = 1699.0,
            originalPrice = 1799.0,
            rating = 4.7,
            reviewCount = 412,
            inStockCount = 5,
            featured = false,
            newArrival = true,
            drawableKey = "foldable",
            colorOptions = listOf(
                ColorOption("Obsidian", 0xFF1E2126),
                ColorOption("Porcelain", 0xFFF0EDE6)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 120.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "8.0\" Super Actua Flex + 6.3\" Actua Outer OLED",
                processor = "Google Tensor G4 • 16GB RAM",
                camera = "48MP Wide + 10.5MP UW + 10.8MP 5x Telephoto",
                battery = "4,650 mAh • Adaptive Charging",
                charging = "21W USB-C + Qi Wireless",
                connectivity = "5G, Wi-Fi 7, UWB, Dual SIM",
                durability = "Aerospace-grade Aluminum Hinge • IPX8"
            ),
            highlights = listOf(
                "Thinnest foldable in North America at 10.5mm folded",
                "Dual-screen Live Translate & Rear Camera Selfie",
                "Fluid-friction hinge opens completely flat at 180°"
            )
        ),
        StoreProduct(
            id = "pixel_9a",
            brand = "Google",
            name = "Pixel 9a",
            tagline = "Unbeatable everyday value with Tensor G4 & 5,100mAh battery.",
            category = ProductCategory.EVERYDAY,
            basePrice = 499.0,
            originalPrice = null,
            rating = 4.6,
            reviewCount = 815,
            inStockCount = 31,
            featured = false,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Iris", 0xFF7B77C9),
                ColorOption("Obsidian", 0xFF202226),
                ColorOption("Porcelain", 0xFFF3F0EA),
                ColorOption("Peony", 0xFFD96B8C)
            ),
            storageOptions = listOf(
                StorageOption("128GB", 0.0),
                StorageOption("256GB", 100.0)
            ),
            carrierOptions = listOf("Unlocked", "Verizon", "T-Mobile", "AT&T"),
            specs = DeviceSpecs(
                display = "6.3\" Actua pOLED 120Hz, 2700 nits",
                processor = "Google Tensor G4",
                camera = "48MP Dual Pixel + 13MP Ultra Wide + Macro",
                battery = "5,100 mAh • 30+ hrs battery life",
                charging = "23W Wired + Qi Wireless",
                connectivity = "5G Sub-6, Wi-Fi 6E, NFC, eSIM",
                durability = "IP68 Water & Dust Resistance"
            ),
            highlights = listOf(
                "Flush, bump-free matte back sits flat on any desk",
                "7 years of Android feature drops & security patches",
                "Macro Focus captures crisp detail from 2cm away"
            )
        ),

        // --- XIAOMI, ONEPLUS, OPPO, VIVO (GLOBAL FLAGSHIPS) ---
        StoreProduct(
            id = "xiaomi_15_ultra",
            brand = "Xiaomi",
            name = "Xiaomi 15 Ultra",
            tagline = "Leica Summilux 1-inch sensor & 200MP periscope telephoto flagship.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1249.0,
            originalPrice = null,
            rating = 4.9,
            reviewCount = 480,
            inStockCount = 8,
            featured = true,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Silver Chrome", 0xFF9EA5AE),
                ColorOption("Obsidian Black", 0xFF191C21),
                ColorOption("Pearl White", 0xFFF1F3F6)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0),
                StorageOption("1TB", 200.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.73\" 2K LTPO AMOLED 120Hz, 3200 nits",
                processor = "Snapdragon 8 Elite (3nm) • 16GB RAM",
                camera = "50MP 1\" Leica Main + 200MP 4.3x Periscope + 50MP 3x + 50MP UW",
                battery = "5,410 mAh Surge Silicon Battery",
                charging = "90W HyperCharge + 80W Wireless",
                connectivity = "Global 5G Bands, Wi-Fi 7, IR Blaster",
                durability = "Shield Glass 2.0 • IP68"
            ),
            highlights = listOf(
                "Leica Vario-Summilux optics with physical bokeh control",
                "Massive 200MP HP9 100mm periscope for distant portraits",
                "Factory unlocked Global Edition with free 2-day shipping"
            )
        ),
        StoreProduct(
            id = "oneplus_13",
            brand = "OnePlus",
            name = "OnePlus 13 5G",
            tagline = "Hasselblad 50MP trio, 6,000mAh silicon battery & IP69 durability.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 899.0,
            originalPrice = 949.0,
            rating = 4.8,
            reviewCount = 910,
            inStockCount = 17,
            featured = true,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Midnight Ocean", 0xFF1B3459),
                ColorOption("Arctic Dawn", 0xFFEAEFF5),
                ColorOption("Black Eclipse", 0xFF1A1C20)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 100.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "Verizon"),
            specs = DeviceSpecs(
                display = "6.82\" 2K ProXDR LTPO 4.1 AMOLED, 4500 nits",
                processor = "Snapdragon 8 Elite • up to 16GB RAM",
                camera = "50MP LYT-808 + 50MP 3x Triprism + 50MP UW",
                battery = "6,000 mAh Dual-Cell Silicon-Carbon",
                charging = "100W SUPERVOOC + 50W AIRVOOC",
                connectivity = "5G Dual-SIM, Wi-Fi 7, Ultrasonic Fingerprint",
                durability = "Ceramic Guard • IP68 & IP69 Hot-Jet Rated"
            ),
            highlights = listOf(
                "Aqua Touch 2.0 & Glove Mode work flawlessly in heavy rain",
                "80W/100W fast charge brick included in retail box",
                "Verified factory seal with zero bloatware"
            )
        ),
        StoreProduct(
            id = "oneplus_13r",
            brand = "OnePlus",
            name = "OnePlus 13R 5G",
            tagline = "Flagship 6,000mAh silicon-carbon battery & 80W SUPERVOOC speed.",
            category = ProductCategory.EVERYDAY,
            basePrice = 599.0,
            originalPrice = 649.0,
            rating = 4.7,
            reviewCount = 740,
            inStockCount = 24,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Nebula Noir", 0xFF20252E),
                ColorOption("Astral Trail", 0xFFD9DEE5)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 100.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile"),
            specs = DeviceSpecs(
                display = "6.78\" 1.5K ProXDR LTPO 120Hz AMOLED",
                processor = "Snapdragon 8 Gen 3 • 12GB LPDDR5X",
                camera = "50MP Sony LYT-700 + 50MP 2x Telephoto + 8MP UW",
                battery = "6,000 mAh Silicon-Carbon",
                charging = "80W SUPERVOOC (1–100% in 34 min)",
                connectivity = "5G Dual-SIM, Wi-Fi 7, IR Blaster",
                durability = "Gorilla Glass 7i • IP65"
            ),
            highlights = listOf(
                "2-day real-world battery endurance in a 8.0mm body",
                "Alert Slider hardware switch for instant Mute/Vibrate/Ring",
                "Includes 80W fast charger right in the retail box"
            )
        ),
        StoreProduct(
            id = "oppo_find_x8_pro",
            brand = "OPPO",
            name = "OPPO Find X8 Pro",
            tagline = "Dual periscope Hasselblad cameras with dedicated Quick Capture button.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1049.0,
            originalPrice = null,
            rating = 4.8,
            reviewCount = 360,
            inStockCount = 10,
            featured = false,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Pearl White", 0xFFF3EFEA),
                ColorOption("Space Black", 0xFF1D2024)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.78\" Micro-Quad Curved LTPO AMOLED 120Hz",
                processor = "MediaTek Dimensity 9400 (3nm) • 16GB RAM",
                camera = "Quad 50MP Hasselblad (Dual 3x + 6x Periscope)",
                battery = "5,910 mAh Silicon-Carbon",
                charging = "80W SUPERVOOC + 50W Magnetic Wireless",
                connectivity = "5G Global Dual-SIM, Wi-Fi 7, NFC",
                durability = "Gorilla Glass 7i • IP68 & IP69"
            ),
            highlights = listOf(
                "Industry-first dual 3x & 6x optical periscope lenses",
                "Zero-shutter burst shooting at 7 frames per second",
                "Factory unlocked Global ROM with Google services"
            )
        ),
        StoreProduct(
            id = "vivo_x200_pro",
            brand = "Vivo",
            name = "Vivo X200 Pro",
            tagline = "ZEISS APO 200MP telephoto mastery with custom V3+ imaging silicon.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1099.0,
            originalPrice = null,
            rating = 4.9,
            reviewCount = 415,
            inStockCount = 9,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Titanium Gray", 0xFF7B828D),
                ColorOption("Carbon Black", 0xFF181A1F)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.78\" ZEISS Master Color 8T LTPO AMOLED",
                processor = "Dimensity 9400 + Vivo V3+ Imaging Chip",
                camera = "50MP Sony LYT-818 + 200MP ZEISS APO 3.7x + 50MP UW",
                battery = "6,000 mAh Semi-Solid State",
                charging = "90W FlashCharge + 30W Wireless",
                connectivity = "5G Global, Wi-Fi 7, IR Remote",
                durability = "Armor Glass • IP68 / IP69"
            ),
            highlights = listOf(
                "ZEISS T* Lens Coating eliminates night lens flare",
                "Telephoto macro focuses crisply at 20x magnification",
                "Cold-resistant 6,000mAh battery works down to -20°C"
            )
        ),

        // --- MOTOROLA, SONY, NOTHING, ASUS, HONOR, REALME, HUAWEI ---
        StoreProduct(
            id = "motorola_razr_plus_2024",
            brand = "Motorola",
            name = "Motorola Razr+ (2024)",
            tagline = "Edge-to-edge 4.0\" pOLED cover display on an iconic vegan-leather flip.",
            category = ProductCategory.FOLDABLES,
            basePrice = 899.0,
            originalPrice = 999.0,
            rating = 4.6,
            reviewCount = 520,
            inStockCount = 13,
            featured = false,
            newArrival = false,
            drawableKey = "foldable",
            colorOptions = listOf(
                ColorOption("Midnight Blue", 0xFF1D3354),
                ColorOption("Hot Pink", 0xFFD93B7A),
                ColorOption("Peach Fuzz", 0xFFF3B59B)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "AT&T"),
            specs = DeviceSpecs(
                display = "6.9\" 165Hz pOLED Inner + 4.0\" 165Hz Cover",
                processor = "Snapdragon 8s Gen 3 • 12GB RAM",
                camera = "50MP OIS Wide + 50MP 2x Telephoto",
                battery = "4,000 mAh",
                charging = "45W TurboPower + 15W Wireless",
                connectivity = "5G, Wi-Fi 7, eSIM + Nano SIM",
                durability = "Gorilla Glass Victus • IPX8 Underwater"
            ),
            highlights = listOf(
                "Largest 165Hz external flip display for full-app use",
                "Camcorder tent mode & Moto Shake gestures",
                "Includes free case gift + free 2-day insured delivery"
            )
        ),
        StoreProduct(
            id = "sony_xperia_1_vi",
            brand = "Sony",
            name = "Sony Xperia 1 VI",
            tagline = "True continuous optical zoom (85–170mm), 3.5mm jack & microSD slot.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1299.0,
            originalPrice = null,
            rating = 4.7,
            reviewCount = 295,
            inStockCount = 7,
            featured = false,
            newArrival = false,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Black", 0xFF1B1D21),
                ColorOption("Khaki Green", 0xFF566357)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 150.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.5\" FHD+ 120Hz LTPO OLED powered by BRAVIA",
                processor = "Snapdragon 8 Gen 3 • 12GB RAM",
                camera = "48MP Exmor T + 12MP Continuous 3.5x–7.1x Optical + 12MP UW",
                battery = "5,000 mAh • 2-Day Creator Battery",
                charging = "30W USB-PD + 15W Qi Wireless",
                connectivity = "5G, 3.5mm Hi-Res Jack, microSDXC up to 1.5TB",
                durability = "Gorilla Glass Victus 2 • IP65/IP68"
            ),
            highlights = listOf(
                "Zero hole-punch or notch uninterrupted display",
                "Built-in 3.5mm balanced audio jack & front stereo speakers",
                "True optical telephoto macro with manual focus peaking"
            )
        ),
        StoreProduct(
            id = "nothing_phone_3a_pro",
            brand = "Nothing",
            name = "Nothing Phone (3a) Pro",
            tagline = "Transparent industrial glass design, Glyph lights & 3x periscope.",
            category = ProductCategory.EVERYDAY,
            basePrice = 459.0,
            originalPrice = null,
            rating = 4.7,
            reviewCount = 670,
            inStockCount = 21,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Grey", 0xFF7D828A),
                ColorOption("Black", 0xFF191B1E)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile"),
            specs = DeviceSpecs(
                display = "6.77\" Flexible AMOLED 120Hz, 3000 nits",
                processor = "Snapdragon 7s Gen 3 • 12GB RAM",
                camera = "50MP OIS + 50MP 3x Periscope + 8MP UW",
                battery = "5,000 mAh",
                charging = "50W Fast Charge (100% in 56 min)",
                connectivity = "5G Dual-SIM, Wi-Fi 6, Glyph Interface",
                durability = "Panda Glass • IP64"
            ),
            highlights = listOf(
                "Iconic Glyph LED lighting for timers, Uber & ringtones",
                "Essential Key side button for quick voice notes",
                "Clean Nothing OS with zero third-party bloat"
            )
        ),
        StoreProduct(
            id = "asus_rog_phone_9_pro",
            brand = "Asus",
            name = "Asus ROG Phone 9 Pro",
            tagline = "185Hz esports AMOLED, AirTriggers & AniMe Vision back matrix.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1199.0,
            originalPrice = null,
            rating = 4.9,
            reviewCount = 340,
            inStockCount = 8,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Phantom Black", 0xFF14171D)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0),
                StorageOption("1TB / 24GB", 300.0)
            ),
            carrierOptions = listOf("Unlocked", "T-Mobile", "AT&T"),
            specs = DeviceSpecs(
                display = "6.78\" 185Hz LTPO Samsung AMOLED",
                processor = "Snapdragon 8 Elite • 16GB/24GB LPDDR5X",
                camera = "50MP 6-Axis Gimbal OIS + 32MP 3x + 13MP UW",
                battery = "5,800 mAh Dual-Cell",
                charging = "65W HyperCharge (Side + Bottom USB-C) + 15W Qi",
                connectivity = "5G, Wi-Fi 7, Dual USB-C Ports, 3.5mm Jack",
                durability = "Gorilla Glass Victus 2 • IP68"
            ),
            highlights = listOf(
                "Ultrasonic AirTrigger shoulder buttons for console control",
                "Side-mounted USB-C port keeps cables out of your hands",
                "648 mini-LED AniMe Vision programmable back display"
            )
        ),
        StoreProduct(
            id = "honor_magic7_pro",
            brand = "Honor",
            name = "Honor Magic7 Pro",
            tagline = "3D ToF Face Unlock, 200MP falcon telephoto & 5,850mAh battery.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1149.0,
            originalPrice = null,
            rating = 4.8,
            reviewCount = 290,
            inStockCount = 10,
            featured = false,
            newArrival = true,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Lunar Shadow Grey", 0xFF838992),
                ColorOption("Black", 0xFF191C20)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.8\" Natural Light Eye-Care LTPO OLED 120Hz",
                processor = "Snapdragon 8 Elite • 12GB RAM",
                camera = "50MP Variable Aperture + 200MP 3x Telephoto + 50MP UW",
                battery = "5,850 mAh 3rd-Gen Silicon-Carbon",
                charging = "100W Wired + 80W Wireless SuperCharge",
                connectivity = "5G Global, Wi-Fi 7, 3D Ultrasonic + 3D Face ID",
                durability = "NanoCrystal Shield • IP68 & IP69"
            ),
            highlights = listOf(
                "Rare 3D biometric Face Unlock + ultrasonic fingerprint",
                "4320Hz PWM zero-flicker eye comfort dimming",
                "Global Edition with full Play Store & 5G"
            )
        ),
        StoreProduct(
            id = "realme_gt7_pro",
            brand = "Realme",
            name = "Realme GT 7 Pro",
            tagline = "6,500mAh Titan battery, Snapdragon 8 Elite & 120W Ultra Charge.",
            category = ProductCategory.EVERYDAY,
            basePrice = 749.0,
            originalPrice = 799.0,
            rating = 4.7,
            reviewCount = 385,
            inStockCount = 16,
            featured = false,
            newArrival = true,
            drawableKey = "hero_flagship",
            colorOptions = listOf(
                ColorOption("Mars Orange", 0xFFD9643A),
                ColorOption("Galaxy Grey", 0xFF5A616C)
            ),
            storageOptions = listOf(
                StorageOption("256GB", 0.0),
                StorageOption("512GB", 80.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.78\" Eco² OLED Plus 120Hz, 6500 nits peak",
                processor = "Snapdragon 8 Elite • 12GB RAM",
                camera = "50MP IMX906 + 50MP 3x Periscope + 8MP UW",
                battery = "6,500 mAh Titan Silicon-Anode",
                charging = "120W SuperVOOC (0–50% in 13 min)",
                connectivity = "5G Dual-SIM, Wi-Fi 7, IR Blaster",
                durability = "Gorilla Glass 7i • IP69 Underwater Photography"
            ),
            highlights = listOf(
                "Dedicated Underwater Camera Mode shoots up to 2m deep",
                "6,500mAh battery easily lasts 2 full days of heavy 5G",
                "Free protective case gift + free shipping included"
            )
        ),
        StoreProduct(
            id = "huawei_pura_70_ultra",
            brand = "Huawei",
            name = "Huawei Pura 70 Ultra",
            tagline = "Retractable 1-inch pop-out XMAGE camera lens & Kunlun vegan leather.",
            category = ProductCategory.PRO_FLAGSHIPS,
            basePrice = 1199.0,
            originalPrice = 1299.0,
            rating = 4.7,
            reviewCount = 260,
            inStockCount = 6,
            featured = false,
            newArrival = false,
            drawableKey = "pro_max",
            colorOptions = listOf(
                ColorOption("Chanson Green", 0xFF5A7360),
                ColorOption("Starry Black", 0xFF1D1F23)
            ),
            storageOptions = listOf(
                StorageOption("512GB", 0.0)
            ),
            carrierOptions = listOf("Global Unlocked"),
            specs = DeviceSpecs(
                display = "6.8\" LTPO OLED, 2500 nits, Crystal Armor Kunlun",
                processor = "Kirin 9010 • 16GB RAM",
                camera = "50MP Retractable 1\" F1.6–F4.0 + 50MP Macro Tele + 40MP UW",
                battery = "5,200 mAh",
                charging = "100W SuperCharge + 80W Wireless + 20W Reverse",
                connectivity = "Dual SIM, Wi-Fi 6, Satellite Messaging",
                durability = "Crystal Armor Kunlun Glass • IP68"
            ),
            highlights = listOf(
                "Motorized retractable 1-inch sensor captures 300km/h motion",
                "35x Super Macro telephoto with crisp 5cm focus",
                "Embossed vegan leather back with zero-scam seal guarantee"
            )
        ),

        // --- VOLTGEAR ACCESSORIES ---
        StoreProduct(
            id = "voltbuds_pro_anc",
            brand = "VoltGear",
            name = "VoltBuds Pro ANC + Qi2 Kit",
            tagline = "48dB adaptive noise cancellation, 25W magnetic puck & 100W braided cable.",
            category = ProductCategory.ACCESSORIES,
            basePrice = 179.0,
            originalPrice = 219.0,
            rating = 4.9,
            reviewCount = 634,
            inStockCount = 45,
            featured = true,
            newArrival = true,
            drawableKey = "accessories",
            colorOptions = listOf(
                ColorOption("Matte Obsidian", 0xFF1C1F24),
                ColorOption("Graphite Mist", 0xFF5A6270)
            ),
            storageOptions = listOf(
                StorageOption("Standard Kit", 0.0),
                StorageOption("Pro + 65W GaN Brick", 40.0)
            ),
            carrierOptions = listOf("Universal USB-C / Qi2"),
            specs = DeviceSpecs(
                display = "LED Charge Meter on Matte Case",
                processor = "Dual-Core Audio DSP • Multipoint BT 5.4",
                camera = "6-Mic AI Wind & Call Isolation Array",
                battery = "38 hrs Total Listening (8.5 hrs per bud)",
                charging = "25W Qi2 Magnetic Puck + 100W Braided USB-C",
                connectivity = "LDAC / AAC / SBC Low-Latency Gaming Mode",
                durability = "IP55 Sweat & Rain Resistant"
            ),
            highlights = listOf(
                "Includes 1.8m Kevlar-braided 100W USB-C cable",
                "Snap-on Qi2 magnetic puck cools while fast charging",
                "Seamless dual-device switch between phone & laptop"
            )
        ),
        StoreProduct(
            id = "magpulse_power_pack",
            brand = "VoltGear",
            name = "MagPulse 10K Qi2 Power Bank",
            tagline = "Ultra-slim 14mm magnetic aluminum battery with 30W bidirectional USB-C.",
            category = ProductCategory.ACCESSORIES,
            basePrice = 79.0,
            originalPrice = 99.0,
            rating = 4.8,
            reviewCount = 489,
            inStockCount = 38,
            featured = false,
            newArrival = false,
            drawableKey = "accessories",
            colorOptions = listOf(
                ColorOption("Space Slate", 0xFF333B48),
                ColorOption("Arctic Silver", 0xFFD4DAE2)
            ),
            storageOptions = listOf(
                StorageOption("10,000 mAh", 0.0),
                StorageOption("20,000 mAh", 35.0)
            ),
            carrierOptions = listOf("Universal Qi2 / MagSafe"),
            specs = DeviceSpecs(
                display = "Crisp OLED Wattage & % Readout",
                processor = "Active Thermal Guard Controller",
                camera = "N/A • Built-in Titanium Kickstand",
                battery = "10,000 mAh High-Density Li-Polymer",
                charging = "15W Certified Qi2 Wireless + 30W USB-C PD",
                connectivity = "Pass-through Desktop Charging Mode",
                durability = "Anodized CNC Aluminum + Silicone Grip"
            ),
            highlights = listOf(
                "16N N52 neodymium ring locks securely onto cases",
                "Fold-out kickstand props phones in landscape or portrait",
                "Airline carry-on approved capacity"
            )
        )
    )

    fun findById(productId: String): StoreProduct? = products.firstOrNull { it.id == productId }
}
