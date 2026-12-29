package com.granjapixel.data

import android.content.Context
import com.granjapixel.domain.model.ActiveTool
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.DailyMission
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.GoldenEggPickup
import com.granjapixel.domain.model.HarvestedCrop
import com.granjapixel.domain.model.IncubatorEgg
import com.granjapixel.domain.model.MissionDifficulty
import com.granjapixel.domain.model.MissionType
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetRarity
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.ShopSlotState
import com.granjapixel.domain.model.SprinklerShopSlot
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.TileState
import com.granjapixel.domain.model.WeatherState
import com.granjapixel.domain.model.WeatherType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Codificador JSON puro para guardar y restaurar [GameState] incluyendo:
 * clima, aspersores, incubadora (SafeTimeManager), 7 mascotas (incl. Reno Festivo),
 * misiones diarias, expansiones, Feria Navideña y tope diario de Soles del Reno.
 */
object GameStateCodec {

    fun encode(state: GameState): String {
        val root = JSONObject()
        root.put("farmerName", state.farmerName)
        root.put("level", state.level)
        root.put("xp", state.xp)
        root.put("coins", state.coins)
        root.put("soles", state.soles)
        root.put("expansionLevel", state.expansionLevel)
        root.put("gridCols", state.gridCols)
        root.put("gridRows", state.gridRows)
        root.put("activeTool", state.activeTool.name)
        root.put("selectedSeedId", state.selectedSeedId ?: JSONObject.NULL)
        root.put("selectedSprinklerType", state.selectedSprinklerType?.name ?: JSONObject.NULL)
        root.put("shopResetRemainingSeconds", state.shopResetRemainingSeconds.toDouble())
        root.put("incubatorSlotsUnlocked", state.incubatorSlotsUnlocked)
        root.put("petEquipSlotsUnlocked", state.petEquipSlotsUnlocked)
        root.put("dailyBonusChestClaimed", state.dailyBonusChestClaimed)
        root.put("dailyMissionsResetRemainingSeconds", state.dailyMissionsResetRemainingSeconds.toDouble())
        root.put("christmasTickets", state.christmasTickets)
        root.put("christmasTicketsResetRemainingSeconds", state.christmasTicketsResetRemainingSeconds.toDouble())
        root.put("fishingCastsRemaining", state.fishingCastsRemaining)
        root.put("fishingResetRemainingSeconds", state.fishingResetRemainingSeconds.toDouble())
        root.put("memoryPlaysRemaining", state.memoryPlaysRemaining)
        root.put("memoryResetRemainingSeconds", state.memoryResetRemainingSeconds.toDouble())
        root.put("reindeerSolesEarnedToday", state.reindeerSolesEarnedToday)
        root.put("reindeerDailyCapResetRemainingSeconds", state.reindeerDailyCapResetRemainingSeconds.toDouble())
        state.activeSurpriseGift?.let { gift ->
            val gObj = JSONObject()
            gObj.put("id", gift.id)
            gObj.put("remainingSeconds", gift.remainingSeconds.toDouble())
            root.put("activeSurpriseGift", gObj)
        } ?: root.put("activeSurpriseGift", JSONObject.NULL)
        root.put("heaviestCropKg", state.heaviestCropKg)
        root.put("totalHarvests", state.totalHarvests)
        root.put("nextEntityId", state.nextEntityId)
        root.put("lastSavedEpochMs", state.lastSavedEpochMs)

        // Clima
        val weatherObj = JSONObject()
        weatherObj.put("type", state.weather.type.name)
        weatherObj.put("remainingSeconds", state.weather.remainingSeconds.toDouble())
        weatherObj.put("lastSpecialWeather", state.weather.lastSpecialWeather?.name ?: JSONObject.NULL)
        weatherObj.put("exposureTimerSeconds", state.weather.exposureTimerSeconds.toDouble())
        root.put("weather", weatherObj)

        // Parcelas (cultivos, polinización y aspersores)
        val tilesArr = JSONArray()
        state.tiles.forEach { t ->
            val obj = JSONObject()
            obj.put("index", t.index)
            obj.put("row", t.row)
            obj.put("col", t.col)
            obj.put("seedId", t.seedId ?: JSONObject.NULL)
            obj.put("elapsedSeconds", t.elapsedSeconds.toDouble())
            obj.put("isRegrowing", t.isRegrowing)
            obj.put("isWatered", t.isWatered)
            obj.put("isPollinated", t.isPollinated)
            obj.put("rolledWeightKg", t.rolledWeightKg ?: JSONObject.NULL)
            obj.put("mutations", JSONArray(t.mutations.map { it.name }))
            obj.put("sprinklerType", t.sprinklerType?.name ?: JSONObject.NULL)
            obj.put("sprinklerRemainingSeconds", t.sprinklerRemainingSeconds.toDouble())
            tilesArr.put(obj)
        }
        root.put("tiles", tilesArr)

        val bagObj = JSONObject()
        state.seedBag.forEach { (k, v) -> bagObj.put(k, v) }
        root.put("seedBag", bagObj)

        val spBagObj = JSONObject()
        state.sprinklerBag.forEach { (k, v) -> spBagObj.put(k.name, v) }
        root.put("sprinklerBag", spBagObj)

        val harvestArr = JSONArray()
        state.harvestedInventory.forEach { item ->
            val obj = JSONObject()
            obj.put("instanceId", item.instanceId)
            obj.put("seedId", item.seedId)
            obj.put("weightKg", item.weightKg)
            obj.put("mutations", JSONArray(item.mutations.map { it.name }))
            obj.put("sellValueCoins", item.sellValueCoins)
            obj.put("harvestedAtMs", item.harvestedAtMs)
            harvestArr.put(obj)
        }
        root.put("harvestedInventory", harvestArr)

        val shopArr = JSONArray()
        state.shopSlots.forEach { slot ->
            val obj = JSONObject()
            obj.put("seedId", slot.seedId)
            obj.put("stock", slot.stock)
            obj.put("maxStock", slot.maxStock)
            shopArr.put(obj)
        }
        root.put("shopSlots", shopArr)

        val spShopArr = JSONArray()
        state.sprinklerShopSlots.forEach { slot ->
            val obj = JSONObject()
            obj.put("type", slot.type.name)
            obj.put("stock", slot.stock)
            obj.put("maxStock", slot.maxStock)
            spShopArr.put(obj)
        }
        root.put("sprinklerShopSlots", spShopArr)

        // Incubadora (persiste segundos restantes inmunes a cambios de fecha/hora)
        val incArr = JSONArray()
        state.incubatorEggs.forEach { egg ->
            val obj = JSONObject()
            obj.put("id", egg.id)
            obj.put("eggType", egg.eggType.name)
            obj.put("remainingSeconds", egg.remainingSeconds.toDouble())
            obj.put("totalDurationSeconds", egg.totalDurationSeconds.toDouble())
            incArr.put(obj)
        }
        root.put("incubatorEggs", incArr)

        // Mascotas, mutaciones y cooldowns
        root.put("ownedPets", JSONArray(state.ownedPets.map { it.name }))
        root.put("equippedPets", JSONArray(state.equippedPets.map { it.name }))
        val mutObj = JSONObject()
        state.ownedPets.forEach { pet ->
            mutObj.put(pet.name, state.petMutationOf(pet).name)
        }
        state.petMutations.forEach { (pet, mut) ->
            mutObj.put(pet.name, mut.name)
        }
        root.put("petMutations", mutObj)
        val cdObj = JSONObject()
        state.petCooldowns.forEach { (pet, sec) -> cdObj.put(pet.name, sec.toDouble()) }
        root.put("petCooldowns", cdObj)

        // Huevos dorados tocables de la Gallina
        val goldenArr = JSONArray()
        state.goldenEggPickups.forEach { pickup ->
            val obj = JSONObject()
            obj.put("id", pickup.id)
            obj.put("coinsReward", pickup.coinsReward)
            obj.put("slotIndex", pickup.slotIndex)
            goldenArr.put(obj)
        }
        root.put("goldenEggPickups", goldenArr)

        // Misiones Diarias
        val missionsArr = JSONArray()
        state.dailyMissions.forEach { m ->
            val obj = JSONObject()
            obj.put("id", m.id)
            obj.put("difficulty", m.difficulty.name)
            obj.put("type", m.type.name)
            obj.put("description", m.description)
            obj.put("targetCount", m.targetCount)
            obj.put("progress", m.progress)
            obj.put("rewardSoles", m.rewardSoles)
            obj.put("claimed", m.claimed)
            missionsArr.put(obj)
        }
        root.put("dailyMissions", missionsArr)

        return root.toString()
    }

    fun decode(rawJson: String): GameState? {
        return try {
            val root = JSONObject(rawJson)
            val cols = root.optInt("gridCols", 6).coerceIn(6, 10)
            val rows = root.optInt("gridRows", 4).coerceIn(4, 8)
            val totalTiles = cols * rows

            val tilesJson = root.optJSONArray("tiles")
            val tiles = if (tilesJson != null && tilesJson.length() == totalTiles) {
                List(totalTiles) { idx ->
                    val obj = tilesJson.getJSONObject(idx)
                    val spType = obj.optNullableString("sprinklerType")?.let {
                        runCatching { SprinklerType.valueOf(it) }.getOrNull()
                    }
                    TileState(
                        index = idx,
                        row = idx / cols,
                        col = idx % cols,
                        seedId = obj.optNullableString("seedId"),
                        elapsedSeconds = obj.optDouble("elapsedSeconds", 0.0).toFloat()
                            .coerceAtLeast(0f),
                        isRegrowing = obj.optBoolean("isRegrowing", false),
                        isWatered = obj.optBoolean("isWatered", false),
                        isPollinated = obj.optBoolean("isPollinated", false),
                        rolledWeightKg = if (obj.has("rolledWeightKg") && !obj.isNull("rolledWeightKg")) {
                            obj.optDouble("rolledWeightKg")
                        } else {
                            null
                        },
                        mutations = decodeMutations(obj.optJSONArray("mutations")),
                        sprinklerType = spType,
                        sprinklerRemainingSeconds = obj.optDouble("sprinklerRemainingSeconds", 0.0)
                            .toFloat().coerceAtLeast(0f)
                    )
                }
            } else {
                GameState.createEmptyTiles(cols, rows)
            }

            val seedBag = mutableMapOf<String, Int>()
            root.optJSONObject("seedBag")?.let { bagObj ->
                val keys = bagObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = bagObj.optInt(k, 0)
                    if (v > 0) seedBag[k] = v
                }
            }

            val sprinklerBag = mutableMapOf<SprinklerType, Int>()
            root.optJSONObject("sprinklerBag")?.let { spObj ->
                val keys = spObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val type = runCatching { SprinklerType.valueOf(k) }.getOrNull()
                    val v = spObj.optInt(k, 0)
                    if (type != null && v > 0) sprinklerBag[type] = v
                }
            }

            val harvested = mutableListOf<HarvestedCrop>()
            root.optJSONArray("harvestedInventory")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    harvested.add(
                        HarvestedCrop(
                            instanceId = obj.optLong("instanceId", i.toLong() + 1L),
                            seedId = obj.getString("seedId"),
                            weightKg = obj.optDouble("weightKg", 1.0),
                            mutations = decodeMutations(obj.optJSONArray("mutations")),
                            sellValueCoins = obj.optInt("sellValueCoins", 10),
                            harvestedAtMs = obj.optLong("harvestedAtMs", 0L)
                        )
                    )
                }
            }

            val shopSlots = mutableListOf<ShopSlotState>()
            root.optJSONArray("shopSlots")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    shopSlots.add(
                        ShopSlotState(
                            seedId = obj.getString("seedId"),
                            stock = obj.optInt("stock", 0),
                            maxStock = obj.optInt("maxStock", 5)
                        )
                    )
                }
            }

            val sprinklerShopSlots = mutableListOf<SprinklerShopSlot>()
            root.optJSONArray("sprinklerShopSlots")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val type = runCatching { SprinklerType.valueOf(obj.getString("type")) }.getOrNull()
                    if (type != null) {
                        sprinklerShopSlots.add(
                            SprinklerShopSlot(
                                type = type,
                                stock = obj.optInt("stock", 0),
                                maxStock = obj.optInt("maxStock", type.shopMaxStock)
                            )
                        )
                    }
                }
            }

            val incubatorEggs = mutableListOf<IncubatorEgg>()
            root.optJSONArray("incubatorEggs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val eggType = runCatching { EggType.valueOf(obj.getString("eggType")) }.getOrNull()
                    if (eggType != null) {
                        val defaultDur = eggType.hatchDurationSeconds.toDouble()
                        val totalSec = obj.optDouble("totalDurationSeconds", defaultDur)
                            .toFloat().coerceAtLeast(1f)
                        val remSec = obj.optDouble("remainingSeconds", defaultDur)
                            .toFloat().coerceIn(0f, totalSec)
                        incubatorEggs.add(
                            IncubatorEgg(
                                id = obj.optLong("id", i.toLong() + 1L),
                                eggType = eggType,
                                remainingSeconds = remSec,
                                totalDurationSeconds = totalSec
                            )
                        )
                    }
                }
            }

            val weather = root.optJSONObject("weather")?.let { wObj ->
                val wType = runCatching {
                    WeatherType.valueOf(wObj.optString("type", WeatherType.SUNNY.name))
                }.getOrDefault(WeatherType.SUNNY)
                val lastSpecial = wObj.optNullableString("lastSpecialWeather")?.let {
                    runCatching { WeatherType.valueOf(it) }.getOrNull()
                }
                WeatherState(
                    type = wType,
                    remainingSeconds = wObj.optDouble("remainingSeconds", 210.0).toFloat()
                        .coerceAtLeast(1f),
                    lastSpecialWeather = lastSpecial,
                    exposureTimerSeconds = wObj.optDouble("exposureTimerSeconds", 0.0).toFloat()
                        .coerceAtLeast(0f)
                )
            } ?: WeatherState()

            val incubatorSlotsUnlocked = root.optInt("incubatorSlotsUnlocked", 1)
                .coerceIn(1, PetType.MAX_INCUBATOR_SLOTS)
            val petEquipSlotsUnlocked = root.optInt("petEquipSlotsUnlocked", PetType.INITIAL_EQUIP_SLOTS)
                .coerceIn(PetType.INITIAL_EQUIP_SLOTS, PetType.MAX_EQUIP_SLOTS)

            val ownedPets = decodePets(root.optJSONArray("ownedPets")).toSet()
            val equippedPets = mutableListOf<PetType>()
            var mythicCount = 0
            for (p in decodePets(root.optJSONArray("equippedPets"))) {
                if (p !in ownedPets || p in equippedPets) continue
                if (equippedPets.size >= petEquipSlotsUnlocked) break
                if (p.rarity == PetRarity.MYTHIC) {
                    if (mythicCount >= PetType.MAX_MYTHIC_EQUIPPED) continue
                    mythicCount++
                }
                equippedPets.add(p)
            }

            val petMutations = mutableMapOf<PetType, PetMutation>()
            ownedPets.forEach { pet -> petMutations[pet] = PetMutation.NORMAL }
            root.optJSONObject("petMutations")?.let { mutObj ->
                val keys = mutObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val pet = runCatching { PetType.valueOf(k) }.getOrNull()
                    val mut = runCatching { PetMutation.valueOf(mutObj.optString(k, PetMutation.NORMAL.name)) }
                        .getOrDefault(PetMutation.NORMAL)
                    if (pet != null && pet in ownedPets) {
                        petMutations[pet] = mut
                    }
                }
            }

            val petCooldowns = mutableMapOf<PetType, Float>()
            root.optJSONObject("petCooldowns")?.let { cdObj ->
                val keys = cdObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val pet = runCatching { PetType.valueOf(k) }.getOrNull()
                    if (pet != null) {
                        petCooldowns[pet] = cdObj.optDouble(k, pet.abilityCooldownSeconds.toDouble())
                            .toFloat().coerceIn(0.5f, pet.abilityCooldownSeconds)
                    }
                }
            }

            val goldenPickups = mutableListOf<GoldenEggPickup>()
            root.optJSONArray("goldenEggPickups")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    goldenPickups.add(
                        GoldenEggPickup(
                            id = obj.optLong("id", i.toLong() + 1L),
                            coinsReward = obj.optInt("coinsReward", 60),
                            slotIndex = obj.optInt("slotIndex", i % 3)
                        )
                    )
                }
            }

            val dailyMissions = mutableListOf<DailyMission>()
            root.optJSONArray("dailyMissions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val diff = runCatching { MissionDifficulty.valueOf(obj.getString("difficulty")) }.getOrNull()
                    val type = runCatching { MissionType.valueOf(obj.getString("type")) }.getOrNull()
                    if (diff != null && type != null) {
                        val target = obj.optInt("targetCount", 1).coerceAtLeast(1)
                        dailyMissions.add(
                            DailyMission(
                                id = obj.optString("id", "m_$i"),
                                difficulty = diff,
                                type = type,
                                description = obj.optString("description", ""),
                                targetCount = target,
                                progress = obj.optInt("progress", 0).coerceIn(0, target),
                                rewardSoles = obj.optInt("rewardSoles", diff.rewardSoles),
                                claimed = obj.optBoolean("claimed", false)
                            )
                        )
                    }
                }
            }

            val tool = runCatching {
                ActiveTool.valueOf(root.optString("activeTool", ActiveTool.PLANT.name))
            }.getOrDefault(ActiveTool.PLANT)

            val selectedSprinkler = root.optNullableString("selectedSprinklerType")?.let {
                runCatching { SprinklerType.valueOf(it) }.getOrNull()
            }

            val activeSurpriseGift = root.optJSONObject("activeSurpriseGift")?.let { gObj ->
                val rem = gObj.optDouble("remainingSeconds", 45.0).toFloat()
                if (rem > 0f) {
                    SurpriseGiftPickup(
                        id = gObj.optLong("id", 1L),
                        remainingSeconds = rem.coerceAtMost(45f)
                    )
                } else {
                    null
                }
            }

            GameState(
                farmerName = root.optString("farmerName", "Granjero"),
                level = root.optInt("level", 1).coerceAtLeast(1),
                xp = root.optInt("xp", 0).coerceAtLeast(0),
                coins = root.optLong("coins", 180L).coerceAtLeast(0L),
                soles = root.optInt("soles", 20).coerceAtLeast(0),
                expansionLevel = root.optInt("expansionLevel", 0).coerceIn(0, 4),
                gridCols = cols,
                gridRows = rows,
                tiles = tiles,
                seedBag = seedBag,
                sprinklerBag = sprinklerBag,
                harvestedInventory = harvested,
                activeTool = tool,
                selectedSeedId = root.optNullableString("selectedSeedId"),
                selectedSprinklerType = selectedSprinkler,
                shopSlots = shopSlots,
                sprinklerShopSlots = sprinklerShopSlots,
                shopResetRemainingSeconds = root.optDouble("shopResetRemainingSeconds", 300.0)
                    .toFloat().coerceIn(0f, 300f),
                weather = weather,
                incubatorSlotsUnlocked = incubatorSlotsUnlocked,
                incubatorEggs = incubatorEggs,
                petEquipSlotsUnlocked = petEquipSlotsUnlocked,
                ownedPets = ownedPets,
                equippedPets = equippedPets,
                petMutations = petMutations,
                petCooldowns = petCooldowns,
                goldenEggPickups = goldenPickups,
                activeSurpriseGift = activeSurpriseGift,
                reindeerSolesEarnedToday = root.optInt("reindeerSolesEarnedToday", 0).coerceIn(0, 5),
                reindeerDailyCapResetRemainingSeconds = root.optDouble("reindeerDailyCapResetRemainingSeconds", 86_400.0)
                    .toFloat().coerceIn(0f, 86_400f),
                dailyMissions = dailyMissions,
                dailyBonusChestClaimed = root.optBoolean("dailyBonusChestClaimed", false),
                dailyMissionsResetRemainingSeconds = root.optDouble("dailyMissionsResetRemainingSeconds", 86_400.0)
                    .toFloat().coerceIn(0f, 86_400f),
                christmasTickets = root.optInt("christmasTickets", 3).coerceIn(0, 15),
                christmasTicketsResetRemainingSeconds = root.optDouble("christmasTicketsResetRemainingSeconds", 86_400.0)
                    .toFloat().coerceIn(0f, 86_400f),
                fishingCastsRemaining = root.optInt("fishingCastsRemaining", 5).coerceIn(0, 5),
                fishingResetRemainingSeconds = root.optDouble("fishingResetRemainingSeconds", 1_800.0)
                    .toFloat().coerceIn(0f, 1_800f),
                memoryPlaysRemaining = root.optInt("memoryPlaysRemaining", 3).coerceIn(0, 3),
                memoryResetRemainingSeconds = root.optDouble("memoryResetRemainingSeconds", 3_600.0)
                    .toFloat().coerceIn(0f, 3_600f),
                heaviestCropKg = root.optDouble("heaviestCropKg", 0.0),
                totalHarvests = root.optInt("totalHarvests", 0),
                nextEntityId = root.optLong("nextEntityId", 1L).coerceAtLeast(1L),
                lastSavedEpochMs = root.optLong("lastSavedEpochMs", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeMutations(arr: JSONArray?): Set<CropMutation> {
        if (arr == null) return emptySet()
        val set = mutableSetOf<CropMutation>()
        for (i in 0 until arr.length()) {
            runCatching { CropMutation.valueOf(arr.getString(i)) }.getOrNull()?.let { set.add(it) }
        }
        return set
    }

    private fun decodePets(arr: JSONArray?): List<PetType> {
        if (arr == null) return emptyList()
        val list = mutableListOf<PetType>()
        for (i in 0 until arr.length()) {
            runCatching { PetType.valueOf(arr.getString(i)) }.getOrNull()?.let { list.add(it) }
        }
        return list
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key, "").ifEmpty { null }
    }
}

class GameRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): GameState? {
        val raw = prefs.getString(KEY_SAVE_JSON, null) ?: return null
        return GameStateCodec.decode(raw)
    }

    fun save(state: GameState) {
        prefs.edit().putString(KEY_SAVE_JSON, GameStateCodec.encode(state)).apply()
    }

    companion object {
        private const val PREFS_NAME = "granja_pixel_tycoon_save_v1"
        private const val KEY_SAVE_JSON = "game_state_json"
    }
}
