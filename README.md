# Spartan Weaponry Unofficial: Twilight Forest

为 Minecraft 26.1.2 NeoForge 移植的独立附属。基于 [KreloX 的 Spartan Twilight 3.1.1](https://github.com/KreloX/SpartanTwilight/tree/1.20.1)，使用原项目的 `spartantwilight` 注册名。请勿同时安装另一份同 ID 的附属。

## 安装

客户端和服务端均安装本附属及以下两个模组。开发环境使用 Java 25 和 NeoForge 26.1.2.126。斯巴达武器 1.0.9 要求 NeoForge 26.1.2.122 或更高版本。

- [Spartan Weaponry Unofficial 1.0.9](https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry-unofficial/files/10106776)
- [The Twilight Forest 4.9.4068](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest/files/10174958)

请选用上方链接的 Unofficial 分支。无需安装旧版 Spartan Weaponry Addon Toolkit。

## 武器

四种材料各提供 24 件武器，另有烈焰手柄。配方保留原版材料用量、初始附魔及炽铁武器的铁制武器升级路线。

| 材料 | 特点 |
| --- | --- |
| 铁树 | 依武器类型获得击退、时运、推进或冲击等一级附魔 |
| 炽铁 | 武器耐火，命中点燃 15 秒，目标免疫火焰时显示火焰粒子 |
| 钢叶 | 依武器类型获得抢夺、效率、幸运投掷或快速装填等二级附魔 |
| 骑士金属 | 对有护甲的目标按护甲槽覆盖率增加最多 2 点伤害，天生有护甲但未穿装备的目标按 2 点计算 |

### 如何确认武器效果

炽铁的「炽烈」和骑士金属的「战技」是材料特性。炽铁长剑的物品提示中不会显示原版「火焰附加」，命中可燃目标时仍会点燃。测试骑士武器时请给目标穿至少两件护甲，只有一件时加伤会向下取整为 0。

检查初始附魔时，请使用合成结果或本附属创造栏中的物品。普通 `/give` 只会给出基础物品。钢叶长剑应带抢夺 II。沿用原附属 3.1.1 的配方，钢叶长弓和铁树重弩没有预设附魔。

数据包可通过 `#spartan_weaponry_unofficial:mods/spartantwilight` 选择 96 件武器。按材料筛选可使用 `#spartan_weaponry_unofficial:materials/ironwood` 等标签。

## 许可和署名

[MIT License](LICENSE.txt)。原作者 KreloX，原中文翻译 dering999，俄文翻译 alebentod，NeoForge 适配 HP。本项目为非官方移植。前置模组单独安装，遵循各自许可证。

