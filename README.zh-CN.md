# ProjectE Integration : Extensio

[English](README.md) · **简体中文**

[![构建状态](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml/badge.svg?branch=1.20.x)](https://github.com/WJXhhh/ProjectE-Integration-Extensio/actions/workflows/build.yml)

Extensio 扩展了 ProjectE 的 EMC 映射，让其他 Minecraft 模组的部分配方和物品也能参与 EMC 计算。本项目派生自 [TagnumElite 的 ProjectE Integration][upstream]，由 WJXhhh 维护。

[CurseForge（审核中）][curseforge] · [反馈问题][issues]

## 安装

Extensio 面向 **Minecraft 1.20.1**、**Forge 47.x** 和 **Java 17**。安装适用于 Minecraft 1.20.1 的 [ProjectE][projecte]（PE1.0.1 或更高版本），将 ProjectE 和 Extensio 的 JAR 文件放入实例的 `mods` 文件夹。安装其他模组后，对应的兼容功能才会生效。

## EMC 兼容

- 支持机械动力（Create）的搅拌和冲压、植物魔法（Botania）的白雏菊转化，以及 Goety 的仪式等配方。ProjectE 可以根据已有 EMC 的原料和这些配方推导产物的 EMC。
- 内置转化数据为部分物品和方块补充 EMC 数值及转化规则。
- Rechiseled 方块可以沿用对应凿刻配方中 EMC 最低的已定价材料的数值。
- 当带 NBT 的物品没有完全匹配的 EMC 数值时，可通过配置让 ProjectE 按物品的持久化 NBT 再查一次。

具体覆盖范围见[兼容代码](src/main/java/com/wjx/neoforge/projecteintegration_ext/addons)、[手写数据](src/main/resources/data)和[生成数据](src/generated/resources/data)。

### 按模组启停

首次启动会生成 `config/projecteintegration_ext_enable_mod.toml`。在 `[mods]` 下按模组 ID 设置，例如 `create = false`，然后重启游戏或服务端。所有开关默认开启。

关闭后，Extensio 会跳过该模组的内置 EMC 定价、配方映射和 NBT 兼容。ProjectE 自带的规则、其他模组和独立数据包仍可为相关物品提供 EMC。`minecraft` 控制 Extensio 的原版 EMC 调整，`projecteintegration_ext` 控制共享金属标签的定价。

只要有一项关闭，ProjectE 就会重新计算 EMC，跳过预生成缓存。

## 从源码构建

使用 JDK 17 和项目自带的 Gradle Wrapper。开发环境使用 Forge 47.4.20。

- Windows — `.\gradlew.bat clean build -x test`
- Linux 和 macOS — `./gradlew clean build -x test`

构建产物位于 `build/libs/`。要重新生成 `src/generated/resources` 下的数据，Windows 上运行 `.\gradlew.bat runData -x test`，Linux 或 macOS 上运行 `./gradlew runData -x test`。修改数据生成器时，请一并提交更新后的 JSON。

## 许可证与整合包

Extensio 采用 [MIT 许可证](LICENSE)。欢迎将模组加入公开或私有整合包，请注明来源。

[curseforge]: https://www.curseforge.com/minecraft/mc-mods/projecte-integration-extensio
[issues]: https://github.com/WJXhhh/ProjectE-Integration-Extensio/issues
[projecte]: https://www.curseforge.com/minecraft/mc-mods/projecte
[upstream]: https://github.com/TagnumElite/ProjectE-Integration
