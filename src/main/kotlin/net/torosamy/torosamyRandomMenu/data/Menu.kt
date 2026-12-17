package net.torosamy.torosamyRandomMenu.data

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyRandomMenu.utils.ConfigUtil
import org.bukkit.Sound
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File

class Menu {
    private val selectionItemNames = arrayListOf<String>()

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
        this.menuName = menuName

        initItems(config)
        initButtons(config)

        this.title = config.getString("title", null) ?: ConfigUtil.langConfig.defaultMenuTitle
        this.sound = TorosamyCoreAPI.getSound(config.getString("sound", null))

        val showItemAmount = config.getInt("show-item-amount", 0)
        this.showItemAmount = if (showItemAmount > items.size) items.size else showItemAmount

        // TODO 如果不用更新就将配置文件的都进去
        if (false) {
            selectionItemNames.addAll(config.getStringList("selection-item-names"))
            // TODO 读取玩家的保存数据
        }

        randomMenuPage()
    }

    // [)
    fun randomMenuPage() {
        menus.clear()
        selectionItemNames.clear()
        val subList = items.shuffled().subList(0, showItemAmount)
        selectionItemNames.addAll(subList.map { it.sectionName() }.toList())

        for (i in 0 until TorosamyCoreAPI.getTotalPage(subList.size, 28)) {
            this.menus.add(MenuPage(this,subList,i + 1))
        }
    }

    fun save(folder: File) {
        val file = File(folder, "$menuName.yml")

        val config = YamlConfiguration.loadConfiguration(file)

        config.set("selection-item-names", selectionItemNames)
        // TODO 保存玩家的点击数据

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