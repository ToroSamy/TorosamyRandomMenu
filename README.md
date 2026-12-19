# TorosamyRandomMenu

基于 TorosamyCore 的**随机刷新商店 / 收购菜单插件**：菜单会按固定时间周期刷新随机展示的物品，并限制每名玩家在当前刷新周期内触发物品的次数。

## 功能特性

- **定时刷新**：支持按分钟、整点、每天 00:00、每周一 00:00、每月 1 日 00:00 自动刷新
- **随机物品**：每次刷新从菜单配置的 `items` 中随机抽取指定数量的物品展示，超过 28 个物品自动分页
- **触发次数限制**：可为每个物品配置 `max-execute-amount`，限制每名玩家在当前刷新周期内的成功触发次数
- **脚本驱动**：物品和按钮支持左键 / 右键脚本、deny 分支脚本、holder 变量，完全复用 TorosamyCore 的脚本与物品生成能力
- **数据持久化**：当前刷新周期、展示的物品和玩家触发次数保存在菜单配置文件中，重启服务器不会丢失
- **管理指令**：支持手动刷新菜单、重置玩家触发次数和重载配置

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（`api-version: 1.13`） |
| Java | 25 |
| 前置插件 | PlaceholderAPI、TorosamyCore |

## 安装

1. 将 `TorosamyRandomMenu-<版本>.jar` 放入服务器 `plugins/` 目录。
2. 启动服务器，插件会在 `plugins/TorosamyRandomMenu/` 下生成：
   - `config.yml`：分页按钮物品配置
   - `lang.yml`：提示文本
   - `Menu/default.yml`：示例随机菜单
3. 在 `Menu/` 目录下新增或修改菜单 YAML，文件名即菜单名（例如 `default.yml` 的菜单名为 `default`）。

## 指令与权限

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/trm open <菜单名> <页数>` | 打开指定菜单的指定页 | `torosamyRandomMenu.player` |
| `/trm open <菜单名> <页数> <玩家>` | 为指定玩家打开菜单 | `torosamyRandomMenu.admin` |
| `/trm shuffle <菜单名>` | 立即重新抽取并刷新菜单（同时重置当前周期触发次数） | `torosamyRandomMenu.admin` |
| `/trm reset <菜单名> <玩家>` | 重置指定玩家在该菜单的触发次数 | `torosamyRandomMenu.admin` |
| `/trm reload` | 重载配置与全部菜单 | `torosamyRandomMenu.admin` |

## 菜单配置

`plugins/TorosamyRandomMenu/Menu/*.yml` 示例：

```yaml
title: "&8测试商店"
sound: "ENTITY_CAT_AMBIENT"

# 刷新周期：Minute / Hour / Day / Week / Month
# Minute: 每分钟整点刷新
# Hour: 每整点刷新（HH:00:00）
# Day: 每天 00:00 刷新
# Week: 每周一 00:00 刷新
# Month: 每月 1 日 00:00 刷新
refresh-type: "Day"

# 每次刷新最多展示多少个物品（超过 28 个自动分页）
show-item-amount: 10

items:
  ender_dragon_head:
    head-texture: "74ecc040785e54663e855ef0486da72154d69bb4b7424b7381ccf95b095a"
    display: "&5末影龙头颅"
    lore:
      - "&e▪ 价格 &62000000 &e积分 / &61 &e个"
      - "&6→ &e点击 &f购买"
    # 每名玩家在当前刷新周期内最多成功触发多少次，小于 0 表示无限
    max-execute-amount: -1
    leftScript:
      - "[number_compare|no_money] [>=] %vault_eco_balance_fixed% 2000000"
      - "[console] eco take %player_name% 2000000"
      - "[console] heads spawn-mob 末影龙 %player_name%"
    denyScript:
      no_money:
        - "[message] &b[服务器娘]&c因缺少足够的积分而被拒绝操作"

buttons:
  menu-default-item:
    display: "&e主菜单"
    material: NETHER_STAR
    slot: 51
    leftScript:
      - "[console] dm open 主菜单 %player_name%"
```

### 字段说明

| 字段 | 说明 |
| --- | --- |
| `title` | 菜单标题 |
| `sound` | 打开/点击菜单时播放的音效名，找不到时使用 TorosamyCore 默认音效 |
| `refresh-type` | 刷新周期类型：`Minute` / `Hour` / `Day` / `Week` / `Month` |
| `show-item-amount` | 每次刷新最多展示的物品数量，小于等于 0 时按物品总数处理 |
| `items.<物品名>` | 可展示物品配置，配置名会作为该物品的唯一标识用于保存触发次数 |
| `items.<物品名>.max-execute-amount` | 每名玩家在当前刷新周期内最多成功触发次数，默认 `1`，小于 `0` 为无限 |
| `items.<物品名>.leftScript` / `rightScript` | 左键 / 右键执行的 TorosamyCore 脚本 |
| `items.<物品名>.denyScript` | 脚本条件失败时跳转执行的 deny 脚本 |
| `buttons.<按钮名>` | 固定按钮，使用 `slot` 指定槽位，按钮不参与次数限制 |
| `slot` | 按钮所在槽位；分页按钮固定为 52（上一页）与 53（下一页） |

> 物品配置项（`material`、`display`、`lore`、`head-texture`、`nbt-string` 等）与 TorosamyCore 物品生成配置一致。

### 物品与槽位布局

- 内容槽位共 28 个：`10-16`、`19-25`、`28-34`、`37-43`
- 物品会按当前页顺序自动放入内容槽位，不需要配置 `slot`
- 上一页按钮固定使用槽位 52，下一页按钮固定使用槽位 53
- 其他槽位使用 `config.yml` 中定义的填充物品（TorosamyCore 的 `menu-default-item`）

### 脚本与次数限制

- `leftScript` / `rightScript` 仅在对应方向有脚本时才会执行并计数
- 只有脚本执行成功才累加次数；条件失败或进入 deny 分支不会计数
- 次数按「菜单 → 物品 → 玩家名」记录，菜单刷新时该周期次数自动清空
- 达到上限时向玩家发送 `lang.yml` 中的 `execute-limit-reached` 提示

## 配置说明

### config.yml

配置上下页按钮物品（物品配置格式与 TorosamyCore 一致）：

```yaml
previous-page:
  display: "&b上一页"
  material: ARROW
  item-flag-list:
    - "HIDE_ATTRIBUTES"

next-page:
  display: "&b下一页"
  material: ARROW
  item-flag-list:
    - "HIDE_ATTRIBUTES"
```

### lang.yml

| 配置项 | 说明 |
| --- | --- |
| `reload-message` | `/trm reload` 成功提示 |
| `default-menu-title` | 菜单未配置标题时的默认标题 |
| `load-menu-message` | 启动/重载时加载菜单数量提示，`%amount%` 为菜单数量 |
| `menu-not-found` | 找不到菜单时的提示 |
| `execute-limit-reached` | 达到触发次数上限时的提示，`%max%` 为上限次数 |
| `reset-limit-message` | 重置玩家次数成功的提示，`%player%` / `%menu%` 为玩家名与菜单名 |

## 数据保存

插件会在菜单 YAML 文件中自动维护以下运行期字段，一般不需要手动修改：

```yaml
last-refresh-time: 1790000000000

execute-data:
  ender_dragon_head:
    PlayerA: 2
    PlayerB: 1
  diamond: {}
```

| 字段 | 说明 |
| --- | --- |
| `last-refresh-time` | 上次刷新时间（Unix 毫秒时间戳），用于判断当前周期是否需要刷新 |
| `execute-data` | 当前周期展示的物品及其玩家触发次数；key 本身就是本次刷新选中的物品列表，没有玩家触发记录时保存为 `{}` |

## 构建与发布

本地构建需要 `torosamy-maven-parent` 与 `TorosamyRandomMenu` 处于同一工作区目录：

```powershell
mvn -o -DskipTests -f TorosamyRandomMenu\pom.xml clean package
```

构建产物位于 `TorosamyRandomMenu\target\TorosamyRandomMenu-<版本>.jar`。

仓库已接入 GitHub Actions 自动发布工作流：推送到 `main` 后会自动解析上游依赖、计算版本、构建并发布 GitHub Release；`.github` 与 `**.md` 的改动不会触发发布。