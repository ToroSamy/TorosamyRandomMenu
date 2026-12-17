package net.torosamy.torosamyRandomMenu.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.TorosamyRandomMenu
import net.torosamy.torosamyRandomMenu.data.Menu
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Bukkit
import java.io.File

object RandomMenuAPI {
    private val MENUS = HashMap<String, Menu>()

    fun getMenu(menuName: String): Menu? {
        return MENUS[menuName]
    }

    fun saveMenus() {
        val folder = File(TorosamyRandomMenu.instance.getDataFolder(), "Menu")

        if (!folder.exists() && !folder.mkdirs()) {
            return
        }

        for (menu in MENUS.values) {
            menu.save(folder)
        }
    }

    fun loadMenus() {
        ConfigFile.saveDefaultFolder(TorosamyRandomMenu.instance, "Menu")
        MENUS.clear()
        TorosamyCoreAPI.getConfigs(TorosamyRandomMenu.instance, listOf("Menu")).forEach { (name, config)->
            MENUS[name] = Menu(config, name)
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.loadMenuMessage.replace("%amount%", MENUS.size.toString())))
    }
    fun getRandomMenuNames(): List<String> {
        return MENUS.keys.toList()
    }
}