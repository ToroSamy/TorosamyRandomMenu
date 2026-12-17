package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyRandomMenu.api.RandomMenuAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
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
    private val playerExecuteData = hashMapOf<String, ExecuteData>()

    private val maxExecuteTimes = hashMapOf<Int, Int>()

    private val page: Int

    private val menu: Menu

    constructor(menu: Menu, items: List<CustomItem>, page: Int) :
        super(UUID.randomUUID().toString(), menu.title(), 54, false, fillItemSlots, menu.sound()) {
        this.page = page
        this.menu = menu
        val startIndex = TorosamyCoreAPI.getStartIndex(items.size, 28, page)

        val endIndex = TorosamyCoreAPI.getEndIndex(items.size, 28, page)

        for (i in startIndex until endIndex) {
            val customItem = items[i]
            this.inventory.addItem(customItem.cloneItem())
            maxExecuteTimes[mapSlot(i)] = customItem.maxExecuteAmount
        }

        for (buttonCustomItem in menu.buttons()) {
            addItem(buttonCustomItem.cloneItem(), buttonCustomItem.option())
        }

        this.inventory.setItem(52, ConfigUtil.mainConfig.previousPage)
        this.inventory.setItem(53, ConfigUtil.mainConfig.nextPage)
    }

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        val slot = event.slot

        if (slot == 54) {
            RandomMenuAPI.getMenu(menu.menuName())?.openMenu(player, page + 1)
            return
        }

        if (slot == 53) {
            RandomMenuAPI.getMenu(menu.menuName())?.openMenu(player, page - 1)
            return
        }


        val executeData = executeData(player.name)

        if (event.isLeftClick && executeData.lookup(slot) < (maxExecuteTimes[slot] ?: 0)) {
            if (runLeftScript(player, slot)) {
                executeData.success(slot)
            }
            return
        }

        if (event.isRightClick && executeData.lookup(slot) < (maxExecuteTimes[slot] ?: 0)) {
            if (runRightScript(player, slot)) {
                executeData.success(slot)
            }
            return
        }
    }
    private fun executeData(playerName: String): ExecuteData {
        val data = playerExecuteData[playerName] ?: ExecuteData()

        playerExecuteData[playerName] = data
        return data
    }

    private fun mapSlot(index: Int): Int {
        require(index in 0..27) { "index must be in 0..27, got $index" }
        return 10 + (index / 7) * 9 + (index % 7)
    }

    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }
}