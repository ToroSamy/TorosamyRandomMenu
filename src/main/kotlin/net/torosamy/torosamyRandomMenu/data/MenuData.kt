package net.torosamy.torosamyRandomMenu.data

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration

class MenuData {
    // <物品名<玩家名, 触发次数>>
    private val triggerCount = hashMapOf<String, HashMap<String, Int>>()

    private val type: RefreshType

    private var lastRefreshTime: Long

    constructor(config: ConfigurationSection) {
        this.type = RefreshType.valueOf(config.getString("refresh-type", null) ?: "Minute")

        this.lastRefreshTime = config.getLong("last-refresh-time", 0L)

        val executeDataSection = config.getConfigurationSection("execute-data") ?: return

        for (itemName in executeDataSection.getKeys(false)) {
            val counts = hashMapOf<String, Int>()
            val itemSection = executeDataSection.getConfigurationSection(itemName)

            if (itemSection != null) {
                for (playerName in itemSection.getKeys(false)) {
                    counts[playerName] = itemSection.getInt(playerName, 0)
                }
            }

            triggerCount[itemName] = counts
        }
    }

    fun needRefresh(): Boolean {
        return this.lastRefreshTime < this.type.currentPeriodStart(System.currentTimeMillis())
    }

    fun triggerSuccess(itemName: String, playerName: String) {
        triggerCount
            .computeIfAbsent(itemName) { hashMapOf() }
            .merge(playerName, 1, Int::plus)
    }

    fun triggerCount(itemName: String, playerName: String): Int {
        return triggerCount[itemName]?.get(playerName) ?: 0
    }

    fun resetPlayer(playerName: String) {
        for (playerCounts in triggerCount.values) {
            playerCounts.remove(playerName)
        }
    }

    fun refresh(items: List<CustomItem>) {
        triggerCount.clear()
        for (item in items) {
            triggerCount[item.sectionName()] = hashMapOf()
        }

        this.lastRefreshTime = System.currentTimeMillis()
    }

    fun selectedItemNames(): List<String> = triggerCount.keys.toList()

    fun lastRefreshTime(): Long = this.lastRefreshTime

    fun generateConfig(): ConfigurationSection {
        val config = YamlConfiguration()

        for ((itemName, playerCounts) in triggerCount) {
            // 即使该物品还没有玩家触发数据也要保留键 用来记录本次刷新的物品
            config.createSection(itemName)

            for ((playerName, counts) in playerCounts) {
                config.set("$itemName.$playerName", counts)
            }
        }

        return config
    }
}