# ProjectE Integration 分支接手审查

审查日期为 2026-11-26，基线为 `1.20.x` 分支的 `8ea22bc`。项目声明的模组版本为 7.2.5，目标环境为 Minecraft 1.20.1、Java 17。

**最先处理的是 EMC 配方正确性。** 已发现六项会让映射遗漏、材料少算或概率产物被当成必得产物的问题。构建方面，本机可以重新编译并打包，但 Gradle 没有执行任何自动化测试，Maven 发布还会在校验坐标时失败。

## 一、配方映射问题

以下示例来自本次构建所用依赖 JAR 中的配方，并已与本项目的映射代码核对。表中描述的是本模组向 ProjectE 登记的转换。整合包中的最终 EMC 还会受其他配方、预设 EMC 和数据包影响，本次未启动游戏验证最终数值。

| 优先级 | 问题 | 证据与影响 | 修复与验收 |
| --- | --- | --- | --- |
| 高 | 流体写入成功后被当作失败 | 流体版 `addIngredient` 写入后返回 `true`，单候选分支对它取反，新建多候选组时也把 `true` 当作失败。Ex Nihilo 的沉淀配方因此跳过主转换，例如脑纹珊瑚幼体和 1000 mB 海水生成脑纹珊瑚块。PneumaticCraft 的专用流体分支重复了这套判断。[公共转换](./src/main/java/com/wjx/neoforge/projecteintegration_ext/api/Utils.java#L108) · [流体写入](./src/main/java/com/wjx/neoforge/projecteintegration_ext/api/Utils.java#L244) · [沉淀配方](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ExNihiloSequentiaAddon.java#L131) · [PneumaticCraft](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/PneumaticCraftAddon.java#L63) | 统一成功与失败的返回约定，同时检查两个调用路径。分别验证单一流体、多候选流体和无有效候选的情况，并断言主转换中的流体数量。 |
| 高 | Ars Nouveau 粉碎跳过必得产物 | 筛选条件为 `chance > 1f`。当前依赖的 24 条内置粉碎配方都有概率为 1 的产物，所有产物均未通过这个条件。例如矢车菊必出 2 个蓝色染料，该映射却返回空结果。[粉碎映射](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ArsNouveauAddon.java#L72) | 纳入概率为 1 的产物。用矢车菊验证输出数量为 2，再用带概率副产物的配方验证副产物不会按必得登记。 |
| 高 | 沉浸工程金属冲压丢失输入数量 | 代码从带数量的输入中只取 `getBaseIngredient()`。内置烈焰棒配方需要 5 个烈焰粉，映射只登记 1 个。同一文件的合金炉、高炉和焦炉也有只取基础材料的写法，需逐类核对数量大于 1 的配方。[金属冲压](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ImmersiveEngineeringAddon.java#L202) · [合金炉](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ImmersiveEngineeringAddon.java#L71) | 转换时传入配方声明的数量。断言 1 根烈焰棒对应 5 个烈焰粉，模具按可重复使用工具处理。 |
| 高 | Create 序列装配遗漏中间步骤的材料 | 映射只读取起始材料。内置铁轨配方还需部署两次铁粒或锌粒，映射只计枕木。坚固板配方中的 500 mB 熔岩也在后续步骤消耗。[序列装配](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/CreateAddon.java#L344) | 累加每轮实际消耗的物品和流体，保留替代材料，排除中间件和可复用工具。用铁轨、坚固板和一个多轮配方分别验收。 |
| 高 | 工业先锋溶解室遗漏流体输入 | 映射只遍历物品输入。例如黄绿色激光透镜配方除了玻璃板和染料，还需 250 mB 乳胶，当前映射没有登记乳胶成本。[溶解室输入](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/IndustrialForegoingAddon.java#L103) | 将配方声明的流体及其用量加入输入。对 `laser_lens5` 断言物品输入与 250 mB 乳胶同时存在。 |
| 中 | Ex Nihilo 筛分把概率掉落当成必得 | 映射说明承诺只登记必掉物，实现却直接返回 `recipe.getDrop()`。90 条内置筛分配方中，有 87 条在其列出的所有筛网上概率都低于 100%。例如金合欢树叶筛出树苗的概率随筛网从 5% 到 20% 不等。[筛分说明](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ExNihiloSequentiaAddon.java#L152) · [输出实现](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons/ExNihiloSequentiaAddon.java#L167) | 按筛网条件核对掉率。无法表达筛网限制时，跳过不能保证产出的转换。用金合欢树叶验证不会登记必得树苗。 |

## 二、构建、测试与发版

| 问题 | 实测或配置证据 | 建议 |
| --- | --- | --- |
| Maven 发布失败 | 在临时本地 Maven 仓库运行 `publishToMavenLocal`，Gradle 报错 `artifactId (ProjectE Integration) is not a valid Maven identifier`。配置把含空格的游戏显示名直接用作 Maven 坐标。[发布配置](./build.gradle#L279) · [显示名](./gradle.properties#L21) | 单独设置合法的 `artifactId`，例如 `projecte-integration`，保留游戏内显示名。以临时本地仓库发布成功作为验收条件。 |
| 推送和 PR 的 CI 使用已退役的动作 | 两处上传步骤仍使用 `actions/upload-artifact@v3`。GitHub.com 已于 2025-01-30 停用 v3，引用它的工作流会失败。本次未触发远程 CI。[普通构建](./.github/workflows/gradle_build.yml#L24) · [第二处上传](./.github/workflows/gradle_build.yml#L37) · [GitHub 官方公告](https://github.blog/changelog/2024-04-16-deprecation-notice-v3-of-the-artifact-actions/) | 与仓库中已使用 v4 的发版流程对齐，再通过一次 PR 构建检查 JAR 和 Javadoc 两项产物。[发版工作流](./.github/workflows/release_tag.yml#L38) |
| 干净环境的构建可复现性尚未验证 | 默认离线构建无法解析 `net.jodah:typetools:0.6.3`。默认联网尝试在依赖解析阶段中止。使用本机已有的 Gradle 初始化脚本补充 Maven Central、ModMaven 并利用缓存后，强制编译和打包通过。部分插件、Create 和沉浸工程依赖使用动态版本。[插件版本](./build.gradle#L5) · [Create 依赖](./build.gradle#L180) · [沉浸工程版本](./gradle.properties#L113) | 用空 Gradle 缓存、JDK 17 和仓库自带 Wrapper 复跑。确认必需仓库后写回项目配置，并固定已验证的依赖版本。 |
| 构建没有配方回归测试 | 实际构建输出为 `compileTestJava NO-SOURCE` 和 `test NO-SOURCE`。项目配置了 GameTest 启动任务，本次审查未找到对应的测试用例。[GameTest 配置](./build.gradle#L65) | 先断言第一节列出的配方映射，再用最小模组组合验证一次游戏内 EMC 重载。两种检查分别覆盖成本计算和实际加载。 |

## 三、分支维护与文档

- **发布和反馈入口仍指向上游。** Git 远端为 `WJXhhh/ProjectE-Integration-Extensio`，GitHub Packages、问题反馈与游戏内更新检测指向 `TagnumElite/ProjectE-Integration`，CurseForge 发布沿用项目 ID `313402`。如果独立发版，应先确定分支自己的发布目标和更新地址，避免用户收到上游更新提示或向上游提交本分支的问题。[Packages 目标](./build.gradle#L295) · [CurseForge 项目](./gradle.properties#L7) · [模组元数据](./src/main/resources/META-INF/mods.toml#L4)
- **README 无法指导当前分支的接手和构建。** 徽章指向上游 `1.16.x`，正文也标注已过时。建议补上 1.20.1 的 Java 版本、已验证的构建命令、可选模组支持范围，以及生成资源的更新方法。[README](./README.md#L4)

### 修改时从哪里入手

| 位置 | 职责 |
| --- | --- |
| [addons](./src/main/java/com/wjx/neoforge/projecteintegration_ext/addons) | 27 个模组适配文件。排查某台机器少算材料或多算产物，先看对应模组的映射类。 |
| [api/recipe](./src/main/java/com/wjx/neoforge/projecteintegration_ext/api/recipe) 和 [Utils.java](./src/main/java/com/wjx/neoforge/projecteintegration_ext/api/Utils.java) | 共用的输入、输出、替代材料和映射提交逻辑。多个模组出现同一症状时，从这里追踪。 |
| [datagen](./src/main/java/com/wjx/neoforge/projecteintegration_ext/datagen)、[生成资源](./src/generated/resources) 和 [手写数据](./src/main/resources/data) | 默认 EMC 与静态转换。修复生成数据时同步更新生成器和提交的 JSON，避免下次生成覆盖修复。 |
| [old](./old) | 历史版本的适配源码，当前 Gradle 主源码集不编译这里的文件。 |

## 四、建议处理顺序

1. **先修公共流体判断并补回归用例。** 同时覆盖 Ex Nihilo 和 PneumaticCraft，以免只修复其中一条调用路径。
2. **按实际配方逐项纠正成本和概率。** 先用蓝色染料、烈焰棒和铁轨这样的确定性配方建立回归基线，再覆盖溶解室与筛分。
3. **恢复可验证的构建与发布流程。** 修 CI 上传和 Maven 坐标，在空缓存环境验证构建，在临时本地仓库验证发布。
4. **独立发版前更新入口和 README。** 发布平台、更新地址和问题反馈仓库的归属由分支维护者确定。

## 验证记录

- **通过**：Java 17，使用已有依赖缓存及机器本地的仓库初始化脚本，执行强制 `compileJava` 和 `build`，完成编译、打包与重混淆。
- **已复现**：默认离线依赖解析失败、本地 Maven 发布坐标校验失败、Gradle 测试任务无测试源。
- **已核对**：上述六项配方问题的源码路径和当前依赖 JAR 中的配方数据；CI 动作版本及分支发布目标。
- **待验证**：干净环境完整构建、远程 CI、游戏内最终 EMC、实际整合包中的兼容性。
