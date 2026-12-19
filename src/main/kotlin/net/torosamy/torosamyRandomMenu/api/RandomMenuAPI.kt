package net.torosamy.torosamyRandomMenu.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.TorosamyRandomMenu
import net.torosamy.torosamyRandomMenu.data.Menu
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.scheduler.BukkitTask
import java.io.File

object RandomMenuAPI {
    private val MENUS = HashMap<String, Menu>()
    private var refreshTask: BukkitTask? = null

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
        saveMenus()
        ConfigFile.saveDefaultFolder(TorosamyRandomMenu.instance, "Menu")
        MENUS.clear()
        TorosamyCoreAPI.getConfigs(TorosamyRandomMenu.instance, listOf("Menu")).forEach { (name, config)->
            MENUS[name] = Menu(config, name)
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.loadMenuMessage.replace("%amount%", MENUS.size.toString())))
    }

    fun startRefreshTask() {
        stopRefreshTask()
        refreshTask = Bukkit.getScheduler().runTaskTimer(
            TorosamyRandomMenu.instance,
            Runnable { refreshDueMenus() },
            20L,
            20L
        )
    }

    fun stopRefreshTask() {
        refreshTask?.cancel()
        refreshTask = null
    }

    private fun refreshDueMenus() {
        var refreshed = false

        for (menu in MENUS.values) {
            try {
                if (menu.tryRefresh()) {
                    refreshed = true
                }
            } catch (exception: Exception) {
                TorosamyRandomMenu.instance.logger.warning("刷新菜单 ${menu.menuName()} 失败: ${exception.message}")
            }
        }

        if (refreshed) {
            saveMenus()
        }
    }

    fun getRandomMenuNames(): List<String> {
        return MENUS.keys.toList()
    }
}