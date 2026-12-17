package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuItemOption
import net.torosamy.torosamyCore.utils.NbtUtil
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemStack

class CustomItem {
    companion object {
        const val RANDOM_MENU_ITEM_KEY = "RandomMenuItem"
    }
    private val sectionName: String

    private val item: ItemStack

    private val option: MenuItemOption

    // 每名玩家每个物品指令最多触发多少次 若小于0则无限次触发
    val maxExecuteAmount: Int

    constructor(itemSection: ConfigurationSection, sectionName: String) {
        val item = TorosamyCoreAPI.generateItem(itemSection)
        NbtUtil.setString(item, RANDOM_MENU_ITEM_KEY, sectionName)
        this.item = item

        this.option = MenuItemOption(itemSection)
        this.maxExecuteAmount = itemSection.getInt("max-execute-amount", 1)
        this.sectionName = sectionName
    }

    fun cloneItem(): ItemStack = item.clone()
    fun option(): MenuItemOption = option
    fun sectionName(): String = sectionName
}