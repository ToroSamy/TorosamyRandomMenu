package net.torosamy.torosamyRandomMenu.utils

import net.torosamy.torosamyCore.config.Config
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyRandomMenu.TorosamyRandomMenu
import net.torosamy.torosamyRandomMenu.config.LangConfig
import net.torosamy.torosamyRandomMenu.config.MainConfig

object ConfigUtil {
    private val configs: ArrayList<Config> = ArrayList()

    val mainConfig: MainConfig = MainConfig()
    val langConfig: LangConfig = LangConfig()

    fun initConfig() {
        configs.clear()
        configs.add(Config(mainConfig, ConfigFile(TorosamyRandomMenu.instance,"config.yml")))
        configs.add(Config(langConfig, ConfigFile(TorosamyRandomMenu.instance,"lang.yml")))
    }

    fun reloadConfig() {
        for (config in configs) {
            config.load()
        }
    }

    fun saveConfig() {
        for (config in configs) {
            config.save()
        }
    }
}