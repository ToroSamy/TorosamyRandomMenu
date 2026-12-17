package net.torosamy.torosamyRandomMenu.data

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration

class MenuData {
    // <物品名<玩家名, 触发次数>>
    private val triggerCount = hashMapOf<String, HashMap<String, Int>>()

    private val type: RefreshType

    private val lastFreshTime: Long

    constructor(config: ConfigurationSection) {
        this.type = RefreshType.valueOf(config.getString("refresh-type", null) ?: "Minute")

        this.lastFreshTime = config.getLong("last-refresh-time", System.currentTimeMillis())

        //TODO 若还不到刷新的时间
        if (lastFreshTime != null) {
            return
        }

        val executeDataSection = config.getConfigurationSection("execute-data") ?: return

        for (itemName in executeDataSection.getKeys(false)) {
            val itemSection = executeDataSection.getConfigurationSection(itemName) ?: continue

            val counts = hashMapOf<String, Int>()

            for (playerName in itemSection.getKeys(false)) {
                counts[playerName] = itemSection.getInt(playerName, 0)
            }

            triggerCount[itemName] = counts
        }
    }

    fun triggerSuccess(itemName: String, playerName: String) {
        triggerCount
            .computeIfAbsent(itemName) { hashMapOf() }
            .merge(playerName, 1, Int::plus)
    }

    fun triggerCount(itemName: String, playerName: String): Int {
        return triggerCount[itemName]?.get(playerName) ?: 0
    }

    fun refresh(items: List<CustomItem>) {
        triggerCount.clear()
        for (item in items) {
            triggerCount[item.sectionName()] = hashMapOf()
        }
    }

    fun generateConfig(): ConfigurationSection {
        val config = YamlConfiguration()

        for ((itemName, playerCounts) in triggerCount) {
            for ((playerName, counts) in playerCounts) {
                config.set("$itemName.$playerName", counts)
            }
        }

        return config
    }
}