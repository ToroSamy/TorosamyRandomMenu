package net.torosamy.torosamyRandomMenu

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.api.RandomMenuAPI
import net.torosamy.torosamyRandomMenu.utils.CommandUtil
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin


class TorosamyRandomMenu : JavaPlugin() {
    companion object {
        lateinit var instance: TorosamyRandomMenu
            private set
    }

    override fun onEnable() {
        instance = this
        ConfigUtil.initConfig()
        ConfigUtil.reloadConfig()
        CommandUtil.registerCommand()

        RandomMenuAPI.loadMenus()
        RandomMenuAPI.startRefreshTask()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyRandomMenu &a成功开启喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a作者 &eTorosamy|yweiyang"))
    }

    override fun onDisable() {
        ConfigUtil.saveConfig()

        RandomMenuAPI.stopRefreshTask()
        RandomMenuAPI.saveMenus()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyRandomMenu &c成功关闭喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"))
    }
}