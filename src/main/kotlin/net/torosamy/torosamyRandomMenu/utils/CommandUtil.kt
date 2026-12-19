package net.torosamy.torosamyRandomMenu.utils



import net.torosamy.torosamyCore.commands.CommandManager
import net.torosamy.torosamyRandomMenu.TorosamyRandomMenu
import net.torosamy.torosamyRandomMenu.commands.AdminCommands
import net.torosamy.torosamyRandomMenu.commands.RandomMenuCommands

object CommandUtil {
    private val commanderManager: CommandManager = CommandManager(TorosamyRandomMenu.instance)

    val ADMIN_COMMANDS = AdminCommands()
    val RANDOM_MENU_COMMANDS = RandomMenuCommands()
    fun registerCommand() {
        commanderManager.annotationParser.parse(ADMIN_COMMANDS)
        commanderManager.annotationParser.parse(RANDOM_MENU_COMMANDS)
    }
}