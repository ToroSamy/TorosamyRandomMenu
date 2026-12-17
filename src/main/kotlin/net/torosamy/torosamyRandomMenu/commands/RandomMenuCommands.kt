package net.torosamy.torosamyRandomMenu.commands

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyRandomMenu.api.RandomMenuAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.Argument
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Default
import org.incendo.cloud.annotations.Permission
import org.incendo.cloud.annotations.suggestion.Suggestions
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput

class RandomMenuCommands {
    @Command(value = "trm open <menuName> <page>")
    @Permission("torosamyRandomMenu.player")
    @CommandDescription("打开随机菜单")
    fun open(player: Player, @Argument(value = "menuName", suggestions = "menuName") menuName: String, @Argument("page")page: Int) {
        open(player, menuName, page, player)
    }

    @Command(value = "trm open <menuName> <page> <player>")
    @Permission("torosamyRandomMenu.admin")
    @CommandDescription("打开随机菜单")
    fun open(sender: CommandSender, @Argument(value = "menuName", suggestions = "menuName") menuName: String, @Argument("page")page: Int, @Argument("player")player: Player) {
        val menu = RandomMenuAPI.getMenu(menuName)
        if (menu == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.menuNotFound))
            return
        }

        if (!menu.openMenu(player, page)) {
            sender.sendMessage(MessageUtil.component(MessageUtil.invalidPage()))
            return
        }
    }


    @Command(value = "trm shuffle <menuName>")
    @Permission("torosamyRandomMenu.admin")
    @CommandDescription("强制刷新菜单")
    fun reloadConfig(sender: CommandSender, @Argument(value = "menuName", suggestions = "menuName") menuName: String) {
        val menu = RandomMenuAPI.getMenu(menuName)
        if (menu == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.menuNotFound))
            return
        }

        menu.randomMenuPage()
    }

    @Suggestions("menuName")
    fun groups(context: CommandContext<CommandSender>, input: CommandInput?): List<String> {
        return RandomMenuAPI.getRandomMenuNames()
    }
}