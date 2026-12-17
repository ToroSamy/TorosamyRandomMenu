package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyRandomMenu.api.RandomMenuAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import java.util.*

class MenuPage : MenuHolder {
    companion object {
        private val fillItemSlots = listOf(
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17, 18, 26, 27, 35, 36, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53
        )
    }
    private val page: Int

    private val fatherMenuName: String

    constructor(items: List<CustomItem>, buttons: List<CustomItem>, menuName: String, page: Int, title: String, sound: Sound) :
        super(UUID.randomUUID().toString(), title, 54, false, fillItemSlots, sound) {
        this.page = page
        this.fatherMenuName = menuName
        val startIndex = TorosamyCoreAPI.getStartIndex(items.size, 28, page)

        val endIndex = TorosamyCoreAPI.getEndIndex(items.size, 28, page)

        for (i in startIndex until endIndex) {
            val customItem = items[i]
            addItem(customItem.cloneItem(), customItem.option())
        }

        for (buttonCustomItem in buttons) {
            addItem(buttonCustomItem.cloneItem(), buttonCustomItem.option())
        }

        this.inventory.setItem(54, ConfigUtil.mainConfig.nextPage)
        this.inventory.setItem(53, ConfigUtil.mainConfig.previousPage)
    }

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        val slot = event.slot

        if (slot == 54) {
            RandomMenuAPI.getMenu(fatherMenuName)?.openMenu(player, page + 1)
            return
        }

        if (slot == 53) {
            RandomMenuAPI.getMenu(fatherMenuName)?.openMenu(player, page - 1)
            return
        }

        if (event.isLeftClick) {
            runLeftScript(player, slot)
            return
        }

        if (event.isRightClick) {
            runRightScript(player, slot)
            return
        }
    }


    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }
}