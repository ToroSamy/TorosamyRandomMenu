package net.torosamy.torosamyRandomMenu.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.TorosamyRandomMenu
import net.torosamy.torosamyRandomMenu.data.Menu
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Bukkit

object RandomMenuAPI {
    private val MENUS = HashMap<String, Menu>()

    fun getMenu(menuName: String): Menu? {
        return MENUS[menuName]
    }

    fun loadMenus() {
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