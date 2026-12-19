package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyCore.utils.NbtUtil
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

        private const val PREVIOUS_PAGE_SLOT = 52

        private const val NEXT_PAGE_SLOT = 53
    }
    private val maxTriggerCount = hashMapOf<String, Int>()

    private val page: Int

    private val menu: Menu

    constructor(menu: Menu, items: List<CustomItem>, page: Int) :
        super(UUID.randomUUID().toString(), menu.title(), 54, true, fillItemSlots, menu.sound()) {
        this.page = page
        this.menu = menu
        val startIndex = TorosamyCoreAPI.getStartIndex(items.size, 28, page)

        val endIndex = TorosamyCoreAPI.getEndIndex(items.size, 28, page)

        for (i in startIndex until endIndex) {
            val customItem = items[i]
            val slot = mapSlot(i - startIndex)
            placeItem(slot, customItem)
            maxTriggerCount[customItem.sectionName()] = customItem.maxExecuteAmount
        }

        for (buttonCustomItem in menu.buttons()) {
            addItem(buttonCustomItem.cloneItem(), buttonCustomItem.option())
        }

        this.inventory.setItem(PREVIOUS_PAGE_SLOT, ConfigUtil.mainConfig.previousPage)
        this.inventory.setItem(NEXT_PAGE_SLOT, ConfigUtil.mainConfig.nextPage)
    }

    private fun placeItem(slot: Int, customItem: CustomItem) {
        this.inventory.setItem(slot, customItem.cloneItem())

        val option = customItem.option()
        leftScripts[slot] = option.leftScript
        rightScripts[slot] = option.rightScript
        denyScripts[slot] = option.denyScript
        holder[slot] = option.holder
    }

    private fun mapSlot(index: Int): Int {
        require(index in 0..27) { "index must be in 0..27, got $index" }
        return 10 + (index / 7) * 9 + (index % 7)
    }

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        val slot = event.slot

        if (slot == PREVIOUS_PAGE_SLOT) {
            menu.openMenu(player, page - 1)
            return
        }

        if (slot == NEXT_PAGE_SLOT) {
            menu.openMenu(player, page + 1)
            return
        }

        val customItemName = inventory.getItem(slot)?.let { NbtUtil.getString(it, CustomItem.RANDOM_MENU_ITEM_KEY) }
        val limit = customItemName?.let { maxTriggerCount[it] }

        if (customItemName == null || limit == null) {
            if (event.isLeftClick) runLeftScript(player, slot)
            else if (event.isRightClick) runRightScript(player, slot)
            return
        }

        if (limit >= 0 && menu.triggerCount(customItemName, player.name) >= limit) {
            val message = ConfigUtil.langConfig.executeLimitReached.replace("%max%", limit.toString())
            player.sendMessage(MessageUtil.component(player, message))
            return
        }

        if (event.isLeftClick) {
            if (!leftScripts[slot].isNullOrEmpty() && runLeftScript(player, slot)) {
                menu.triggerSuccess(customItemName, player.name)
            }
            return
        }

        if (event.isRightClick) {
            if (!rightScripts[slot].isNullOrEmpty() && runRightScript(player, slot)) {
                menu.triggerSuccess(customItemName, player.name)
            }
            return
        }
    }


    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }
}