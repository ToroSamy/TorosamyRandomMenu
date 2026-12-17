package net.torosamy.torosamyRandomMenu.data

import org.bukkit.configuration.ConfigurationSection

class RefreshType {
    val type: Type
    val value: Int

    constructor(config: ConfigurationSection) {
        val typeName = config.getString("refresh-type", null) ?: "Minute"

        this.type = Type.valueOf(typeName)

        val value = config.getInt("refresh-value", 0)
        this.value = if (value > 0) value else this.type.defaultValue
    }

    enum class Type(val defaultValue: Int) {
        Minute(60),
        Hour(24),
        Day(30),
        Week(4),
        Month(1);
    }
}