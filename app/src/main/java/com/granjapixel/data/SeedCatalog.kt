package com.granjapixel.data

import com.granjapixel.domain.model.CropRarity
import com.granjapixel.domain.model.CropSpriteId
import com.granjapixel.domain.model.HarvestType
import com.granjapixel.domain.model.SeedDefinition

/**
 * Catálogo ampliado de Fase 3: 10 cultivos con rarezas, tiempos y economía balanceada
 * para la tienda rotativa de 5 minutos.
 */
object SeedCatalog {

    val allSeeds: List<SeedDefinition> = listOf(
        // ================= COMUNES (alta prob. / casi siempre en stock) =================
        SeedDefinition(
            id = "zanahoria",
            name = "Zanahoria",
            rarity = CropRarity.COMMON,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.CARROT,
            seedPriceCoins = 10,
            growthSeconds = 20,
            regrowthSeconds = 20,
            minWeightKg = 1.0,
            maxWeightKg = 3.2,
            baseCoinsPerKg = 11.0,
            xpReward = 10,
            shopMinStock = 6,
            shopMaxStock = 12,
            description = "Base barata y rápida de inicio (1 cosecha, 20s).",
            alwaysInStock = true
        ),
        SeedDefinition(
            id = "lechuga",
            name = "Lechuga",
            rarity = CropRarity.COMMON,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.LETTUCE,
            seedPriceCoins = 22,
            growthSeconds = 45,
            regrowthSeconds = 45,
            minWeightKg = 1.2,
            maxWeightKg = 3.8,
            baseCoinsPerKg = 15.0,
            xpReward = 15,
            shopMinStock = 5,
            shopMaxStock = 10,
            description = "Constante en tienda, hojas crujientes de buen margen (1 cosecha, 45s)."
        ),
        SeedDefinition(
            id = "fresa",
            name = "Fresa",
            rarity = CropRarity.COMMON,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.STRAWBERRY,
            seedPriceCoins = 55,
            growthSeconds = 60,
            regrowthSeconds = 45,
            minWeightKg = 0.8,
            maxWeightKg = 2.2,
            baseCoinsPerKg = 22.0,
            xpReward = 18,
            shopMinStock = 4,
            shopMaxStock = 8,
            description = "Primer ingreso pasivo: arbusto multicosecha permanente (60s / rebrote 45s)."
        ),

        // ================= RARAS (~50% prob. en tienda) =================
        SeedDefinition(
            id = "tomate",
            name = "Tomate",
            rarity = CropRarity.RARE,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.TOMATO,
            seedPriceCoins = 140,
            growthSeconds = 120,
            regrowthSeconds = 90,
            minWeightKg = 1.4,
            maxWeightKg = 3.6,
            baseCoinsPerKg = 30.0,
            xpReward = 26,
            shopMinStock = 3,
            shopMaxStock = 6,
            description = "Excelente balance tiempo/Coins en multicosecha (2 min)."
        ),
        SeedDefinition(
            id = "maiz_dorado",
            name = "Maíz Dorado",
            rarity = CropRarity.RARE,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.GOLDEN_CORN,
            seedPriceCoins = 240,
            growthSeconds = 180,
            regrowthSeconds = 135,
            minWeightKg = 3.2,
            maxWeightKg = 7.8,
            baseCoinsPerKg = 24.0,
            xpReward = 34,
            shopMinStock = 2,
            shopMaxStock = 5,
            description = "Espigas multicosecha con peso base más alto ideal para récords (3 min)."
        ),

        // ================= ÉPICAS (~20% prob. en tienda) =================
        SeedDefinition(
            id = "calabaza",
            name = "Calabaza",
            rarity = CropRarity.EPIC,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.PUMPKIN,
            seedPriceCoins = 320,
            growthSeconds = 300,
            regrowthSeconds = 300,
            minWeightKg = 6.0,
            maxWeightKg = 15.0,
            baseCoinsPerKg = 32.0,
            xpReward = 55,
            shopMinStock = 2,
            shopMaxStock = 4,
            description = "1 cosecha pesada (5 min) con +22% prob. extra de salir Gigante.",
            extraGiantChance = 0.22
        ),
        SeedDefinition(
            id = "arandano",
            name = "Arándano",
            rarity = CropRarity.EPIC,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.BLUEBERRY,
            seedPriceCoins = 420,
            growthSeconds = 240,
            regrowthSeconds = 180,
            minWeightKg = 0.4,
            maxWeightKg = 1.1,
            baseCoinsPerKg = 55.0,
            xpReward = 48,
            shopMinStock = 2,
            shopMaxStock = 4,
            description = "Arbusto multicosecha (4 min) que da 3 frutos pequeños por ciclo.",
            fruitsPerHarvest = 3
        ),
        SeedDefinition(
            id = "mango_solar",
            name = "Mango Solar",
            rarity = CropRarity.EPIC,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.SOLAR_MANGO,
            seedPriceCoins = 680,
            growthSeconds = 360,
            regrowthSeconds = 270,
            minWeightKg = 2.0,
            maxWeightKg = 5.0,
            baseCoinsPerKg = 54.0,
            xpReward = 65,
            shopMinStock = 1,
            shopMaxStock = 3,
            description = "Árbol frutal multicosecha (6 min) con alto valor base al mutar."
        ),

        // ================= MÍTICAS (~5% prob., stock limitado 1-2) =================
        SeedDefinition(
            id = "fruta_dragon",
            name = "Fruta del Dragón",
            rarity = CropRarity.MYTHIC,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.DRAGON_FRUIT,
            seedPriceCoins = 1600,
            growthSeconds = 600,
            regrowthSeconds = 450,
            minWeightKg = 2.5,
            maxWeightKg = 6.0,
            baseCoinsPerKg = 96.0,
            xpReward = 110,
            shopMinStock = 1,
            shopMaxStock = 2,
            description = "Cactus frutal mítico multicosecha (10 min): muy raro y rentable."
        ),
        SeedDefinition(
            id = "loto_estelar",
            name = "Loto Estelar",
            rarity = CropRarity.MYTHIC,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.STAR_LOTUS,
            seedPriceCoins = 2200,
            growthSeconds = 900,
            regrowthSeconds = 900,
            minWeightKg = 1.6,
            maxWeightKg = 4.2,
            baseCoinsPerKg = 340.0,
            xpReward = 160,
            shopMinStock = 1,
            shopMaxStock = 2,
            description = "Flor mítica de 1 cosecha (15 min): premio mayor con valor base altísimo."
        ),

        // ================= NAVIDEÑAS / EXCLUSIVAS (Solo en Minijuegos de Feria Navideña) =================
        SeedDefinition(
            id = "nochebuena",
            name = "Flor de Nochebuena",
            rarity = CropRarity.CHRISTMAS_EXCLUSIVE,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.POINSETTIA,
            seedPriceCoins = 0,
            growthSeconds = 180,
            regrowthSeconds = 135,
            minWeightKg = 2.0,
            maxWeightKg = 5.5,
            baseCoinsPerKg = 68.0,
            xpReward = 70,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña / Exclusiva: multicosecha con +25% prob. extra de salir Gigante.",
            extraGiantChance = 0.25,
            isExclusiveEventOnly = true,
            isChristmasCrop = true
        ),
        SeedDefinition(
            id = "muerdago_dorado",
            name = "Muérdago Dorado",
            rarity = CropRarity.CHRISTMAS_EXCLUSIVE,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.GOLDEN_MISTLETOE,
            seedPriceCoins = 0,
            growthSeconds = 360,
            regrowthSeconds = 360,
            minWeightKg = 1.5,
            maxWeightKg = 3.8,
            baseCoinsPerKg = 290.0,
            xpReward = 120,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña / Exclusiva: 1 cosecha de valor base muy alto, ideal para mutar.",
            isExclusiveEventOnly = true,
            isChristmasCrop = true
        ),
        SeedDefinition(
            id = "pino_cristal",
            name = "Pino de Cristal",
            rarity = CropRarity.CHRISTMAS_EXCLUSIVE,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.CRYSTAL_PINE,
            seedPriceCoins = 0,
            growthSeconds = 300,
            regrowthSeconds = 220,
            minWeightKg = 3.0,
            maxWeightKg = 7.0,
            baseCoinsPerKg = 88.0,
            xpReward = 95,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña / Exclusiva: multicosecha que crece x2 en Nevada o Lluvia de Estrellas.",
            isExclusiveEventOnly = true,
            isChristmasCrop = true,
            winterWeatherSpeedBonus = true
        ),

        // ================= TIENDA NAVIDEÑA (4 Semillas Festivas comprables con Coins) =================
        SeedDefinition(
            id = "jengibre",
            name = "Brote de Jengibre",
            rarity = CropRarity.COMMON,
            harvestType = HarvestType.SINGLE_HARVEST,
            spriteId = CropSpriteId.GINGERBREAD_SPROUT,
            seedPriceCoins = 25,
            growthSeconds = 30,
            regrowthSeconds = 30,
            minWeightKg = 0.6,
            maxWeightKg = 1.6,
            baseCoinsPerKg = 46.0,
            xpReward = 22,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña Común (1 cosecha, 30s): rápida, aromática y perfecta para iniciar el evento.",
            isExclusiveEventOnly = true,
            isChristmasShopSeed = true,
            isChristmasCrop = true
        ),
        SeedDefinition(
            id = "baston_caramelo",
            name = "Bastón de Caramelo",
            rarity = CropRarity.COMMON,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.CANDY_CANE,
            seedPriceCoins = 85,
            growthSeconds = 90,
            regrowthSeconds = 70,
            minWeightKg = 0.9,
            maxWeightKg = 2.4,
            baseCoinsPerKg = 44.0,
            xpReward = 34,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña Común (multicosecha, 1.5 min): brote dulce que rinde cosechas constantes.",
            isExclusiveEventOnly = true,
            isChristmasShopSeed = true,
            isChristmasCrop = true
        ),
        SeedDefinition(
            id = "manzana_acaramelada",
            name = "Manzana Acaramelada",
            rarity = CropRarity.RARE,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.CARAMEL_APPLE,
            seedPriceCoins = 260,
            growthSeconds = 180,
            regrowthSeconds = 135,
            minWeightKg = 2.4,
            maxWeightKg = 5.4,
            baseCoinsPerKg = 54.0,
            xpReward = 58,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña Rara (multicosecha, 3 min): excelente peso base y brillo caramelizado.",
            isExclusiveEventOnly = true,
            isChristmasShopSeed = true,
            isChristmasCrop = true
        ),
        SeedDefinition(
            id = "baya_escarcha",
            name = "Baya de Escarcha",
            rarity = CropRarity.EPIC,
            harvestType = HarvestType.MULTI_HARVEST,
            spriteId = CropSpriteId.FROST_BERRY,
            seedPriceCoins = 620,
            growthSeconds = 300,
            regrowthSeconds = 220,
            minWeightKg = 1.6,
            maxWeightKg = 3.8,
            baseCoinsPerKg = 84.0,
            xpReward = 86,
            shopMinStock = 0,
            shopMaxStock = 0,
            description = "Navideña Épica (multicosecha, 5 min): +25% prob. extra de mutación Helado/Congelado.",
            extraChillFreezeChance = 0.25,
            isExclusiveEventOnly = true,
            isChristmasShopSeed = true,
            isChristmasCrop = true
        )
    )

    /** 10 cultivos normales disponibles en la tienda rotativa estándar (excluye semillas de eventos). */
    val normalShopSeeds: List<SeedDefinition> = allSeeds.filterNot { it.isExclusiveEventOnly }

    /** 3 semillas exclusivas de recompensa de los minijuegos navideños. */
    val christmasExclusiveSeeds: List<SeedDefinition> = allSeeds.filter { it.rarity == CropRarity.CHRISTMAS_EXCLUSIVE }

    /** 4 semillas festivas comprables con Coins en la pestaña Tienda Navideña. */
    val christmasShopSeeds: List<SeedDefinition> = allSeeds.filter { it.isChristmasShopSeed }

    /** Las 7 semillas navideñas (reciben el +15% velocidad del Reno Festivo). */
    val christmasAllSeeds: List<SeedDefinition> = allSeeds.filter { it.isChristmasCrop }

    val initialSeeds: List<SeedDefinition> get() = normalShopSeeds

    val byId: Map<String, SeedDefinition> = allSeeds.associateBy { it.id }

    fun getById(id: String): SeedDefinition? = byId[id]
}
