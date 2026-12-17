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
        super(UUID.randomUUID().toString(), menu.title(), 54, false, fillItemSlots, menu.sound()) {
        this.page = page
        this.menu = menu
        val startIndex = TorosamyCoreAPI.getStartIndex(items.size, 28, page)

        val endIndex = TorosamyCoreAPI.getEndIndex(items.size, 28, page)

        for (i in startIndex until endIndex) {
            val customItem = items[i]
            addItem(customItem.cloneItem(), customItem.option())
            maxTriggerCount[customItem.sectionName()] = customItem.maxExecuteAmount
        }

        for (buttonCustomItem in menu.buttons()) {
            addItem(buttonCustomItem.cloneItem(), buttonCustomItem.option())
        }

        this.inventory.setItem(PREVIOUS_PAGE_SLOT, ConfigUtil.mainConfig.previousPage)
        this.inventory.setItem(NEXT_PAGE_SLOT, ConfigUtil.mainConfig.nextPage)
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

        val item = inventory.getItem(slot)

        if (item == null) {
            if (event.isLeftClick) runLeftScript(player, slot)
            else runRightScript(player, slot)
            return
        }

        val customItemName = NbtUtil.getString(item, CustomItem.RANDOM_MENU_ITEM_KEY) ?: return

        val maxTriggerCount = maxTriggerCount[customItemName] ?: 0

        if (menu.triggerCount(customItemName, player.name) > maxTriggerCount) {
            val message = ConfigUtil.langConfig.executeLimitReached.replace("%max%", maxTriggerCount.toString())
            player.sendMessage(MessageUtil.component(player, message))
            return
        }

        if (event.isLeftClick) {
            if (runLeftScript(player, slot)) {
                menu.triggerSuccess(customItemName, player.name)
            }
            return
        }

        if (event.isRightClick) {
            if (runRightScript(player, slot)) {
                menu.triggerSuccess(customItemName, player.name)
            }
            return
        }
    }


    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }
}