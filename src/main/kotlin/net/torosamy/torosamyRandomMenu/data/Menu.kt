package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Sound
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player

class Menu {
    private val menus = arrayListOf<MenuPage>()

    // 一共有多少物品可以展示
    private val items = arrayListOf<CustomItem>()

    private val buttons = arrayListOf<CustomItem>()

    // 该随机菜单每次最多展示多少个物品
    private val showItemAmount: Int

    private val menuName: String

    private val title: String

    private val sound: Sound

    private val type: RefreshType

    constructor(config: ConfigurationSection, menuName: String) {
        this.type = RefreshType(config)
        this.maxExecuteAmount = config.getInt("max-execute-amount", -1)
        this.menuName = menuName

        initItems(config)
        initButtons(config)

        this.title = config.getString("title", null) ?: ConfigUtil.langConfig.defaultMenuTitle
        this.sound = TorosamyCoreAPI.getSound(config.getString("sound", null))

        val showItemAmount = config.getInt("show-tem-amount", 0)
        this.showItemAmount = if (showItemAmount > items.size) items.size else showItemAmount

        randomMenuPage()
    }

    // [)
    fun randomMenuPage() {
        menus.clear()
        val subList = menus.shuffled().subList(0, showItemAmount)

        for (i in 0 until TorosamyCoreAPI.getTotalPage(subList.size, 28)) {
            this.menus.add(MenuPage(items, buttons, menuName,i + 1, title, sound))
        }
    }


    private fun initButtons(config: ConfigurationSection) {
        val buttonListSection = config.getConfigurationSection("buttons") ?: return

        for (buttonName in buttonListSection.getKeys(false)) {
            val buttonSection = buttonListSection.getConfigurationSection(buttonName) ?: continue
            buttons.add(CustomItem(buttonSection))
        }
    }

    private fun initItems(config: ConfigurationSection) {
        val itemListSection = config.getConfigurationSection("items") ?: return

        for (itemName in itemListSection.getKeys(false)) {
            val itemSection = itemListSection.getConfigurationSection(itemName) ?: continue
            items.add(CustomItem(itemSection))
        }
    }

    fun openMenu(player: Player, page: Int): Boolean {
        val index = page - 1
        if (index < 0 || index >= menus.size) {
            return false
        }

        player.openInventory(this.menus[index].inventory)
        return true
    }
}