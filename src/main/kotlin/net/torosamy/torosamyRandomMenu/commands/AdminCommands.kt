package net.torosamy.torosamyRandomMenu.commands

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.api.RandomMenuAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission

class AdminCommands {
    @Command(value = "trm reload")
    @Permission("torosamyRandomMenu.admin")
    @CommandDescription("重载TorosamyRandomMenu配置文件")
    fun reloadConfig(sender: CommandSender) {
        ConfigUtil.reloadConfig()
        RandomMenuAPI.loadMenus()

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage))
    }
}