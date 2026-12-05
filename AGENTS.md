# 项目操作规则

未经用户明确授权，不得创建或运行任何测试，也不得执行任何备份操作。构建或其他命令如会自动运行测试，必须排除测试任务。

## 原始启动配置

ProjectE 是必需模组，通过 `implementation` 加入编译和运行环境。Patchouli、JEI 和 JEC（Just Enough Characters，通用拼音搜索）通过 `runtimeOnly` 随开发环境启动。

```groovy
implementation fg.deobf("curse.maven:projecte-226410:${version_projecte}")
runtimeOnly fg.deobf("vazkii.patchouli:Patchouli:${version_patchouli}")
runtimeOnly fg.deobf("mezz.jei:jei-${mc_version}-forge:${version_jei}")
runtimeOnly fg.deobf("curse.maven:just-enough-characters-250702:${version_jecharacters}")
```

## EMC 管理规则
EMC添加与修补：当用户提到dump了EMC缺失物品了，就去日志查。用户泛泛地提给某个模组的物品添加EMC的时候，而没有明确指示的情况下，默认指的是给在生存模式下能获取的物品和方块之类的。矿石和粗矿类物品默认不考虑添加EMC，同时复杂的 NBT 变体也不考虑加EMC，同时需向用户汇报。
评估添加 EMC 的数值的时候，要综合考虑物品的获取难度和获取途径（必要时需要翻维基和源码仓库），如果物品是中间产物但是由于原料没价格导致 EMC 缺失的，处理原料的 EMC。
涉及Boss掉落物的可以与凋灵强度比对，以下界之星EMC为基准

## 子代理协作
项目中可以指派子代理，但是在没有用户要求的情况下默认不指派。默认用于检查的子代理是6.1 Terra high fast，默认用于修的子代理是6.2 Sol high，是不是fast看用户说法。
