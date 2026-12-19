package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Sound
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File

class Menu {
    private val menus = arrayListOf<MenuPage>()
    // 一共有多少物品可以展示
    private val items = arrayListOf<CustomItem>()

    private val buttons = arrayListOf<CustomItem>()

    private val menuData: MenuData

    // 该随机菜单每次最多展示多少个物品
    private val showItemAmount: Int

    private val menuName: String

    private val title: String

    private val sound: Sound

    constructor(config: ConfigurationSection, menuName: String) {
        this.menuName = menuName
        initItems(config)
        initButtons(config)

        this.title = config.getString("title", null) ?: ConfigUtil.langConfig.defaultMenuTitle
        this.sound = TorosamyCoreAPI.getSound(config.getString("sound", null))

        val showItemAmount = config.getInt("show-item-amount", 0)
        this.showItemAmount = if (showItemAmount > items.size) items.size else showItemAmount

        this.menuData = MenuData(config)

        if (this.menuData.needRefresh() || !restore()) {
            refresh()
        }
    }

    private fun restore(): Boolean {
        val itemMap = items.associateBy { it.sectionName() }
        val selectedItems = menuData.selectedItemNames()
            .mapNotNull { itemMap[it] }
            .distinct()

        if (selectedItems.size != minOf(showItemAmount, items.size)) {
            return false
        }

        buildPages(selectedItems)
        return true
    }

    private fun buildPages(selectedItems: List<CustomItem>) {
        menus.clear()
        for (i in 0 until TorosamyCoreAPI.getTotalPage(selectedItems.size, 28)) {
            this.menus.add(MenuPage(this, selectedItems, i + 1))
        }
    }

    fun tryRefresh(): Boolean {
        if (!menuData.needRefresh()) {
            return false
        }

        refresh()
        return true
    }

    fun refresh() {
        menus.clear()
        val subList = items.shuffled().subList(0, showItemAmount)

        this.menuData.refresh(subList)
        buildPages(subList)
    }

    fun save(folder: File) {
        val file = File(folder, "$menuName.yml")
        if (!file.exists()) {
            return
        }

        val config = YamlConfiguration.loadConfiguration(file)

        config.set("last-refresh-time", menuData.lastRefreshTime())
        config.set("execute-data", menuData.generateConfig())

        config.save(file)
    }


    private fun initButtons(config: ConfigurationSection) {
        val buttonListSection = config.getConfigurationSection("buttons") ?: return

        for (buttonName in buttonListSection.getKeys(false)) {
            val buttonSection = buttonListSection.getConfigurationSection(buttonName) ?: continue
            buttons.add(CustomItem(buttonSection, buttonName))
        }
    }

    private fun initItems(config: ConfigurationSection) {
        val itemListSection = config.getConfigurationSection("items") ?: return

        for (itemName in itemListSection.getKeys(false)) {
            val itemSection = itemListSection.getConfigurationSection(itemName) ?: continue
            items.add(CustomItem(itemSection, itemName))
        }
    }

    fun triggerCount(itemName: String, playerName: String): Int {
        return menuData.triggerCount(itemName, playerName)
    }

    fun triggerSuccess(itemName: String, playerName: String) {
        menuData.triggerSuccess(itemName, playerName)
    }

    fun resetTriggerCount(playerName: String) {
        menuData.resetPlayer(playerName)
    }

    fun sound(): Sound = sound
    fun title(): String = title
    fun menuName(): String = menuName
    fun buttons(): List<CustomItem> = buttons

    fun openMenu(player: Player, page: Int): Boolean {
        val index = page - 1
        if (index < 0 || index >= menus.size) {
            return false
        }

        player.openInventory(this.menus[index].inventory)
        return true
    }
}