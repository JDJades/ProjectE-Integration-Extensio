# 血魔法缺失 EMC 逐项核查

## 源码追踪补充

参考 [2023-10-02 仓库提交](https://github.com/WayofTime/BloodMagic/tree/e573e3910f1b578a846cb2d88981b80b8309c00d)，并对照本地 3.3.2-44 JAR 的数据；该提交未证明与发布 JAR 完全一致。

- 地牢装饰石砖、石柱和台阶等具有有限硬度和工具要求，部分出现在地牢结构中，结合自掉落表可以推断可被采集。结构匹配使用字节子串，存在前缀误报的可能，具体方块的出现仍需进一步确认。
- 地牢控制器、两种封印、spikes 和 spectral 的实际掉落表为空；普通破坏不会掉落自身。原表误将掉落表元数据的名称识别为掉落物，已修正空掉落表项。
- 四种属性的恶魔意志可由相应属性的活化工具击杀生物产生，意志数量保存在 NBT 中。
- nether_soil 的掉落表返回下界岩；doubt_bucket 和 growing_doubt 的初始来源尚未确认。铁尖 II 和 dungeon_tester 找到注册，但未找到当前版本的配方或战利品来源。

来源：run/logs/latest.log 2026-11-28 19:21:53 的 Dump，按物品 ID 去重；数据来自项目依赖 Blood Magic 3.3.2-44。数量为日志中出现的物品堆栈条目数，包含 NBT 变体。

配方、箱子战利品、指南、方块掉落表及结构模板是静态证据，不自动证明配方材料均可取得或方块可在生存模式破坏。配方路径相对 JAR 内 data/bloodmagic/recipes/，战利品路径相对 data/bloodmagic/loot_tables/，指南路径相对 assets/bloodmagic/patchouli_books/guide/en_us/entries/。

| 物品 ID | 英文名称 | Dump 条数 | 当前版本的证据 |
| --- | --- | ---: | --- |
| `bloodmagic:accelerationrune` | Acceleration Rune | 1 | 方块掉落表包含自身：`blocks/accelerationrune.json`；指南提及：`altar/blood_rune/acceleration_rune.json`；配方：`arc/reversion/acceleration.json`, `blood_rune_acceleration.json` |
| `bloodmagic:accelerationrune2` | Reinforced Acceleration Rune | 1 | 方块掉落表包含自身：`blocks/accelerationrune2.json`；配方：`blood_rune_acceleration_2.json` |
| `bloodmagic:activationcrystalawakened` | Awakened Activation Crystal | 1 | 指南列为尚未实现：`utility/nyi.json` |
| `bloodmagic:activationcrystalcreative` | Creative Activation Crystal | 1 | 指南提及：`rituals/ritual_basics.json`；创造模式物品；未见普通配方 |
| `bloodmagic:activationcrystalweak` | Weak Activation Crystal | 1 | 指南提及：`rituals/activation_crystals.json`；配方：`weak_activation_crystal.json` |
| `bloodmagic:advancedcuttingfluid` | Advanced Cutting Fluid | 2 | 配方：`alchemytable/advance_cutting_fluid.json`, `alchemytable/advance_cutting_fluid_sigil.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/food_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:airritualstone` | Air Ritual Stone | 1 | 指南提及：`rituals/ritual_stones.json` |
| `bloodmagic:alchemicalreactionchamber` | Alchemical Reaction Chamber | 1 | 方块掉落表包含自身：`blocks/alchemicalreactionchamber.json`；配方：`arc.json`；指南提及：`utility/alchemical_reaction_chamber.json`；结构模板提及：`standard/antechamber.nbt`, `standard/mine_built_shaft_1.nbt`, `standard/mine_station_1.nbt` 等 |
| `bloodmagic:alchemy_flask_lingering` | Lingering Alchemy Flask | 2 | 配方：`alchemy_flask_lingering.json`, `flask/flask_lingering.json` |
| `bloodmagic:alchemy_flask_throwable` | Splash Alchemy Flask | 2 | 配方：`alchemy_flask_throwable.json`, `flask/flask_splash.json` |
| `bloodmagic:altarcapacityrune` | Rune of Capacity | 1 | 指南提及：`altar/blood_rune/capacity_rune.json`；方块掉落表包含自身：`blocks/altarcapacityrune.json`；配方：`arc/reversion/capacity.json`, `blood_rune_capacity.json` |
| `bloodmagic:altarcapacityrune2` | Reinforced Rune of Capacity | 1 | 方块掉落表包含自身：`blocks/altarcapacityrune2.json`；配方：`blood_rune_capacity_2.json` |
| `bloodmagic:archmagebloodorb` | Archmage's Blood Orb | 1 | 配方：`altar/archmagebloodorb.json` |
| `bloodmagic:averagelengtheningcatalyst` | Standard Lengthening Catalyst | 1 | 配方：`alchemytable/average_lengthening.json`；箱子战利品：`chests/standard_dungeon/strong_alchemy.json` |
| `bloodmagic:averagepowercatalyst` | Standard Power Catalyst | 1 | 配方：`alchemytable/average_power.json`；箱子战利品：`chests/standard_dungeon/strong_alchemy.json` |
| `bloodmagic:basemonstersoul` | Demon Will | 2 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json`, `chests/simple_dungeon/bastion.json`, `chests/simple_dungeon/library.json` 等；指南提及：`demon_will/will_manipulation/aspected_will.json`, `demon_will/will_manipulation/demon_will.json` |
| `bloodmagic:basemonstersoul_corrosive` | Demon Will | 2 | 指南提及：`demon_will/will_manipulation/aspected_will.json` |
| `bloodmagic:basemonstersoul_destructive` | Demon Will | 2 | 指南提及：`demon_will/will_manipulation/aspected_will.json` |
| `bloodmagic:basemonstersoul_steadfast` | Demon Will | 2 | 指南提及：`demon_will/will_manipulation/aspected_will.json` |
| `bloodmagic:basemonstersoul_vengeful` | Demon Will | 2 | 指南提及：`demon_will/will_manipulation/aspected_will.json` |
| `bloodmagic:bettercapacityrune` | Rune of Augmented Capacity | 1 | 指南提及：`altar/blood_rune/aug_capacity_rune.json`；配方：`arc/reversion/aug_capacity.json`, `blood_rune_aug_capacity.json`；方块掉落表包含自身：`blocks/bettercapacityrune.json` |
| `bloodmagic:bettercapacityrune2` | Reinforced Rune of Augmented Capacity | 1 | 配方：`blood_rune_aug_capacity_2.json`；方块掉落表包含自身：`blocks/bettercapacityrune2.json` |
| `bloodmagic:blankrune` | Blank Rune | 1 | 配方：`blood_rune_blank.json`；方块掉落表包含自身：`blocks/blankrune.json` |
| `bloodmagic:bow_power_anointment_2` | Iron Tip II | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/bow_power_anointment_2.json` |
| `bloodmagic:bow_power_anointment_3` | Iron Tip III | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json`；配方：`alchemytable/bow_power_anointment_3.json` |
| `bloodmagic:bow_power_anointment_l` | Iron Tip L | 1 | 配方：`alchemytable/bow_power_anointment_l.json` |
| `bloodmagic:bow_power_anointment_strong` | Iron Tip II | 1 | 当前依赖未发现配方或战利品；MC百科记载旧版配方，版本适用性待确认 |
| `bloodmagic:bow_power_anointment_xl` | Iron Tip XL | 1 | 配方：`alchemytable/bow_power_anointment_xl.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json` |
| `bloodmagic:bow_velocity_anointment` | Archer's Polish | 1 | 指南提及：`alchemy_table/anointments/bow_velocity_anointment.json`；箱子战利品：`chests/simple_dungeon/crypt.json`, `chests/simple_dungeon/simple_blacksmith.json`；配方：`alchemytable/bow_velocity_anointment.json` |
| `bloodmagic:bow_velocity_anointment_2` | Archer's Polish II | 1 | 配方：`alchemytable/bow_velocity_anointment_2.json`；箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_smithy.json` |
| `bloodmagic:bow_velocity_anointment_3` | Archer's Polish III | 1 | 箱子战利品：`chests/mines/smithy_loot.json`；配方：`alchemytable/bow_velocity_anointment_3.json` |
| `bloodmagic:bow_velocity_anointment_l` | Archer's Polish L | 1 | 配方：`alchemytable/bow_velocity_anointment_l.json` |
| `bloodmagic:bow_velocity_anointment_xl` | Archer's Polish XL | 1 | 配方：`alchemytable/bow_velocity_anointment_xl.json` |
| `bloodmagic:chargingrune` | Charging Rune | 1 | 配方：`arc/reversion/charging.json`, `blood_rune_charging.json`；方块掉落表包含自身：`blocks/chargingrune.json`；指南提及：`altar/blood_rune/charging_rune.json` |
| `bloodmagic:chargingrune2` | Reinforced Charging Rune | 1 | 方块掉落表包含自身：`blocks/chargingrune2.json`；配方：`blood_rune_charging_2.json` |
| `bloodmagic:copperfragment` | Copper Fragment | 1 | 箱子战利品：`chests/mines/food_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`, `chests/standard_dungeon/poor_loot.json`；指南提及：`utility/ore_processing.json`；配方：`arc/fragmentscopper.json`, `arc/fragmentsfrom_ore_copper.json` |
| `bloodmagic:coppergravel` | Copper Gravel | 1 | 配方：`alchemytable/corrupted_copper.json`, `arc/gravelscopper.json`；指南提及：`utility/ore_processing.json` |
| `bloodmagic:corrosivecatalyst` | Corrosive Will Catalyst | 1 | 配方：`soulforge/corrosive_catalyst.json` |
| `bloodmagic:corrupted_dust` | Corrupted Dust | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/standard_dungeon/decent_smithy.json`；配方：`corrupted_dust.json`；指南提及：`utility/ore_processing.json` |
| `bloodmagic:corrupted_tinydust` | Tiny Corrupted Dust | 1 | 配方：`arc/gravelscopper.json`, `arc/gravelsgold.json`, `arc/gravelsiron.json`, `arc/gravelsnetherite_scrap.json` |
| `bloodmagic:demonitefragment` | Demonite Fragment | 1 | 配方：`arc/fragmentshellforged.json` |
| `bloodmagic:demonitegravel` | Demonite Gravel | 1 | 配方：`arc/gravelshellforged.json` |
| `bloodmagic:destructivecatalyst` | Destructive Will Catalyst | 1 | 配方：`soulforge/destructive_catalyst.json` |
| `bloodmagic:dislocationrune` | Displacement Rune | 1 | 指南提及：`altar/blood_rune/dislocation_rune.json`；配方：`arc/reversion/displacement.json`, `blood_rune_displacement.json`；方块掉落表包含自身：`blocks/dislocationrune.json` |
| `bloodmagic:dislocationrune2` | Reinforced Displacement Rune | 1 | 配方：`blood_rune_displacement_2.json`；方块掉落表包含自身：`blocks/dislocationrune2.json` |
| `bloodmagic:doubt_bucket` | （无英文名称） | 1 | 指南提及：`utility/nyi.json` |
| `bloodmagic:dungeon_alternator` | Demon Alternator | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_alternator.json` |
| `bloodmagic:dungeon_brick1` | Demon Bricks | 1 | 方块掉落表包含自身：`blocks/dungeon_brick1.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`standard/challenge_tower_2.nbt`, `standard/small_crane.nbt`, `standard/small_library.nbt` |
| `bloodmagic:dungeon_brick2` | Offset Demon Bricks | 1 | 方块掉落表包含自身：`blocks/dungeon_brick2.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`standard/challenge_tower_1.nbt`, `standard/challenge_tower_2.nbt` |
| `bloodmagic:dungeon_brick3` | Long Demon Bricks | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_brick3.json`；结构模板提及：`standard/challenge_tower_1.nbt`, `standard/challenge_tower_2.nbt` |
| `bloodmagic:dungeon_brick_assorted` | Assorted Demon Bricks | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_brick_assorted.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mines/mine_key.nbt` 等 |
| `bloodmagic:dungeon_brick_gate` | Demon Brick Gate | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_brick_gate.json` |
| `bloodmagic:dungeon_brick_slab` | Demon Brick Slab | 1 | 方块掉落表包含自身：`blocks/dungeon_brick_slab.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`mini_dungeon/crypt.nbt`, `standard/mine_built_shaft_1.nbt`, `standard/mine_downward_tunnel_1.nbt` 等 |
| `bloodmagic:dungeon_brick_stairs` | Demon Brick Stairs | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_brick_stairs.json`；结构模板提及：`mines/mine_key.nbt`, `mini_dungeon/crypt.nbt`, `mini_dungeon/farm.nbt` 等 |
| `bloodmagic:dungeon_brick_wall` | Demon Brick Wall | 1 | 方块掉落表包含自身：`blocks/dungeon_brick_wall.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`mini_dungeon/crypt.nbt`, `spiral_staircase.nbt`, `standard/big_library_1.nbt` 等 |
| `bloodmagic:dungeon_controller` | （无英文名称） | 1 | 地牢生成控制器；实际方块掉落表为空，普通破坏不掉落自身 |
| `bloodmagic:dungeon_cracked_brick1` | （无英文名称） | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_cracked_brick1.json` |
| `bloodmagic:dungeon_emitter` | Demon Emitter | 1 | 方块掉落表包含自身：`blocks/dungeon_emitter.json`；指南提及：`dungeons/lobby.json` |
| `bloodmagic:dungeon_eye` | Demon Eye | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_eye.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mini_dungeon/farm.nbt` 等 |
| `bloodmagic:dungeon_metal` | Hellforged Block | 1 | 配方：`hellforged_block.json`；方块掉落表包含自身：`blocks/dungeon_metal.json` |
| `bloodmagic:dungeon_ore` | Demonite | 1 | 指南提及：`dungeons/demonite.json`；箱子战利品：`chests/mines/smithy_loot.json`；方块掉落表包含自身：`blocks/dungeon_ore.json`；结构模板提及：`standard/antechamber.nbt`, `standard/big_library_1.nbt`, `standard/challenge_tower_2.nbt` 等 |
| `bloodmagic:dungeon_pillar_cap` | Demon Stone Pillar Cap | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_pillar_cap.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mines/mine_key.nbt` 等 |
| `bloodmagic:dungeon_pillar_center` | Demon Stone Pillar | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_pillar_center.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mini_dungeon/farm.nbt` 等 |
| `bloodmagic:dungeon_pillar_special` | Accented Demon Stone Pillar | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_pillar_special.json`；结构模板提及：`four_way_corridor_loot.nbt`, `mines/mine_key.nbt`, `mini_dungeon/library.nbt` 等 |
| `bloodmagic:dungeon_polished` | Polished Demon Stone | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_polished.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mines/mine_key.nbt` 等 |
| `bloodmagic:dungeon_polished_gate` | Demon Stone Gate | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_polished_gate.json`；结构模板提及：`standard/antechamber.nbt`, `standard/mine_station_1.nbt`, `standard/ore_hold_1.nbt` |
| `bloodmagic:dungeon_polished_stairs` | Demon Stone Stairs | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_polished_stairs.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mines/mine_key.nbt` 等 |
| `bloodmagic:dungeon_polished_wall` | Demon Stone Wall | 1 | 方块掉落表包含自身：`blocks/dungeon_polished_wall.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mines/mine_key.nbt` 等 |
| `bloodmagic:dungeon_regular_cracked_brick1` | （无英文名称） | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_regular_cracked_brick1.json` |
| `bloodmagic:dungeon_seal` | （无英文名称） | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表为空 |
| `bloodmagic:dungeon_smallbrick` | Small Demon Bricks | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_smallbrick.json`；结构模板提及：`mini_dungeon/crypt.nbt`, `mini_dungeon/farm.nbt`, `mini_dungeon/library.nbt` 等 |
| `bloodmagic:dungeon_spike_trap` | Demon Spike Trap | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_spike_trap.json` |
| `bloodmagic:dungeon_stone` | Demon Stone | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_stone.json`；结构模板提及：`four_way_corridor_loot.nbt`, `mines/mine_key.nbt`, `mini_dungeon/crypt.nbt` 等 |
| `bloodmagic:dungeon_tester` | （无英文名称） | 1 | 未发现静态数据证据，需继续追踪代码或游戏内获取途径 |
| `bloodmagic:dungeon_tile` | Demon Stone Tiles | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_tile.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mini_dungeon/farm.nbt` 等 |
| `bloodmagic:dungeon_tile_slab` | Demon Stone Tile Slab | 1 | 方块掉落表包含自身：`blocks/dungeon_tile_slab.json`；指南提及：`dungeons/lobby.json`；结构模板提及：`standard/challenge_tower_1.nbt`, `standard/challenge_tower_2.nbt`, `standard/mine_built_shaft_1.nbt` 等 |
| `bloodmagic:dungeon_tilespecial` | Accented Demon Stone Tiles | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表包含自身：`blocks/dungeon_tilespecial.json`；结构模板提及：`four_way_corridor.nbt`, `four_way_corridor_loot.nbt`, `mini_dungeon/farm.nbt` 等 |
| `bloodmagic:duskritualstone` | Dusk Ritual Stone | 1 | 指南提及：`rituals/ritual_stones.json`；结构模板提及：`mini_dungeon/farm.nbt` |
| `bloodmagic:earthritualstone` | Earth Ritual Stone | 1 | 指南提及：`rituals/ritual_stones.json`；结构模板提及：`mini_dungeon/farm.nbt` |
| `bloodmagic:ethereal_mimic` | Ethereal Mimic | 1 | 方块掉落表包含自身：`blocks/ethereal_mimic.json`；指南提及：`utility/nyi.json`；结构模板提及：`standard/big_library_1.nbt`, `standard/corner_zombie_trap.nbt`, `standard/mine_junction_station.nbt` |
| `bloodmagic:experiencebook` | Tome of Peritia | 1 | 指南提及：`utility/book_experience.json`；配方：`experience_tome.json` |
| `bloodmagic:fireritualstone` | Fire Ritual Stone | 1 | 指南提及：`rituals/ritual_stones.json` |
| `bloodmagic:fortune_anointment_2` | Fortuna Extract II | 1 | 箱子战利品：`chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/fortune_anointment_2.json` |
| `bloodmagic:fortune_anointment_3` | Fortuna Extract III | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`；配方：`alchemytable/fortune_anointment_3.json` |
| `bloodmagic:fortune_anointment_l` | Fortuna Extract L | 1 | 配方：`alchemytable/fortune_anointment_l.json` |
| `bloodmagic:fortune_anointment_xl` | Fortuna Extract XL | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`；配方：`alchemytable/fortune_anointment_xl.json` |
| `bloodmagic:fragment_netherite_scrap` | Ancient Debris Fragment | 1 | 箱子战利品：`chests/mines/food_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`；指南提及：`utility/ore_processing.json`；配方：`arc/fragmentsnetherite_scrap.json` |
| `bloodmagic:fungal_charge` | Fungal Charge | 1 | 方块掉落表为空；配方：`soulforge/fungal_charge.json`, `soulforge/fungal_charge_fortune_1.json`, `soulforge/fungal_charge_silk_touch.json`, `soulforge/fungal_charge_smelting.json`, `soulforge/fungal_charge_voiding.json` |
| `bloodmagic:fungal_charge_2` | Fungal Charge II | 1 | 配方：`soulforge/fungal_charge_2.json`, `soulforge/fungal_charge_2_fortune_1_l.json`, `soulforge/fungal_charge_2_fortune_2_l.json`, `soulforge/fungal_charge_2_silk_touch_l.json`, `soulforge/fungal_charge_2_smelting_l.json` 等；方块掉落表为空 |
| `bloodmagic:furnacecell_primitive` | Primitive Fuel Cell | 2 | 配方：`primitive_furnace_cell.json` |
| `bloodmagic:goldfragment` | Gold Fragment | 1 | 配方：`arc/fragmentsfrom_ore_gold.json`, `arc/fragmentsgold.json`；箱子战利品：`chests/mines/food_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`, `chests/standard_dungeon/poor_loot.json`；指南提及：`utility/ore_processing.json` |
| `bloodmagic:goldgravel` | Gold Gravel | 1 | 指南提及：`utility/ore_processing.json`；配方：`alchemytable/corrupted_gold.json`, `arc/gravelsgold.json` |
| `bloodmagic:gravel_netherite_scrap` | Ancient Debris Gravel | 1 | 配方：`alchemytable/corrupted_netherite.json`, `arc/gravelsnetherite_scrap.json`；指南提及：`utility/ore_processing.json` |
| `bloodmagic:growing_doubt` | （无英文名称） | 1 | 指南提及：`utility/nyi.json` |
| `bloodmagic:hellforged_explosive_cell` | Hellforged Explosive Cell | 2 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json`；配方：`alchemytable/hellforged_explosive_cell.json` |
| `bloodmagic:hellforged_resonator` | Hellforged Resonator | 2 | 配方：`soulforge/hellforged_resonator.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:hellforgedparts` | Intricate Hellforged Parts | 1 | 配方：`arc/reversion/acceleration.json`, `arc/reversion/aug_capacity.json`, `arc/reversion/capacity.json`, `arc/reversion/charging.json`, `arc/reversion/displacement.json` 等；指南提及：`dungeons/endless_realm.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/food_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:hidden_knowledge_anointment_2` | Miner's Secrets II | 1 | 箱子战利品：`chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/hidden_knowledge_anointment_2.json` |
| `bloodmagic:hidden_knowledge_anointment_3` | Miner's Secrets III | 1 | 配方：`alchemytable/hidden_knowledge_anointment_3.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json` |
| `bloodmagic:hidden_knowledge_anointment_l` | Miner's Secrets L | 1 | 配方：`alchemytable/hidden_knowledge_anointment_l.json` |
| `bloodmagic:hidden_knowledge_anointment_xl` | Miner's Secrets XL | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`；配方：`alchemytable/hidden_knowledge_anointment_xl.json` |
| `bloodmagic:holy_water_anointment` | Holy Water | 1 | 箱子战利品：`chests/simple_dungeon/crypt.json`, `chests/simple_dungeon/potion_ingredients.json`, `chests/simple_dungeon/simple_blacksmith.json`；配方：`alchemytable/holy_water_anointment.json`；指南提及：`alchemy_table/anointments/holy_water_anointment.json` |
| `bloodmagic:holy_water_anointment_2` | Holy Water II | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/holy_water_anointment_2.json` |
| `bloodmagic:holy_water_anointment_3` | Holy Water III | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json`；配方：`alchemytable/holy_water_anointment_3.json` |
| `bloodmagic:holy_water_anointment_l` | Holy Water L | 1 | 配方：`alchemytable/holy_water_anointment_l.json` |
| `bloodmagic:holy_water_anointment_xl` | Holy Water XL | 1 | 配方：`alchemytable/holy_water_anointment_xl.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json` |
| `bloodmagic:icesigil` | Sigil of the Frozen Lake | 1 | 指南标记尚未实现：`alchemy_array/sigil/ice.json` |
| `bloodmagic:incensealtar` | Incense Altar | 1 | 配方：`incense_altar.json`；指南提及：`utility/incense_altar.json`；方块掉落表包含自身：`blocks/incensealtar.json` |
| `bloodmagic:ingot_hellforged` | Hellforged Ingot | 1 | 配方：`hellforged_block_to_ingot.json`；指南提及：`rituals/ritual_list/ritual_standard_dungeon.json`, `utility/getting_started.json` |
| `bloodmagic:intermediatecuttingfluid` | Intermediate Cutting Fluid | 2 | 箱子战利品：`chests/mines/smithy_loot.json`, `chests/standard_dungeon/strong_alchemy.json`；配方：`alchemytable/intermediate_cutting_fluid.json`, `alchemytable/intermediate_cutting_fluid_sigil.json`；结构模板提及：`standard/mine_station_1.nbt` |
| `bloodmagic:inversion_pillar` | （无英文名称） | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表为空 |
| `bloodmagic:inversion_pillar_cap` | （无英文名称） | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表为空 |
| `bloodmagic:ironfragment` | Iron Fragment | 1 | 箱子战利品：`chests/mines/food_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`, `chests/standard_dungeon/poor_loot.json`；配方：`arc/fragmentsfrom_ore_iron.json`, `arc/fragmentsiron.json` |
| `bloodmagic:irongravel` | Iron Gravel | 1 | 配方：`alchemytable/corrupted_iron.json`, `arc/gravelsiron.json` |
| `bloodmagic:lavacrystal` | Lava Crystal | 1 | 配方：`lava_crystal.json`；指南提及：`utility/lava_crystal.json` |
| `bloodmagic:lightritualstone` | Dawn Ritual Stone | 1 | 指南提及：`utility/nyi.json` |
| `bloodmagic:livingboots` | Living Boots | 2 | 指南提及：`alchemy_array/living_equipment/living_basics.json`；配方：`array/living_boots.json` |
| `bloodmagic:livinghelmet` | Living Helmet | 2 | 配方：`array/living_helmet.json`；指南提及：`alchemy_array/living_equipment/living_basics.json` |
| `bloodmagic:livingleggings` | Living Leggings | 2 | 配方：`array/living_leggings.json`；指南提及：`alchemy_array/living_equipment/living_basics.json` |
| `bloodmagic:livingplate` | Living Chestplate | 2 | 配方：`array/living_plate.json`；指南提及：`alchemy_array/living_equipment/living_basics.json`, `rituals/ritual_list/ritual_armour_evolve.json` |
| `bloodmagic:looting_anointment_2` | Plunderer's Glint II | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/looting_anointment_2.json` |
| `bloodmagic:looting_anointment_3` | Plunderer's Glint III | 1 | 配方：`alchemytable/looting_anointment_3.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:looting_anointment_l` | Plunderer's Glint L | 1 | 配方：`alchemytable/looting_anointment_l.json` |
| `bloodmagic:looting_anointment_xl` | Plunderer's Glint XL | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`；配方：`alchemytable/looting_anointment_xl.json` |
| `bloodmagic:masterritualstone` | Master Ritual Stone | 1 | 配方：`ritual_stone_master.json`；方块掉落表包含自身：`blocks/masterritualstone.json`；结构模板提及：`mini_dungeon/farm.nbt` |
| `bloodmagic:melee_anointment_2` | Honing Oil II | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/melee_damage_anointment_2.json` |
| `bloodmagic:melee_anointment_3` | Honing Oil III | 1 | 配方：`alchemytable/melee_damage_anointment_3.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:melee_anointment_l` | Honing Oil L | 1 | 配方：`alchemytable/melee_damage_anointment_l.json` |
| `bloodmagic:melee_anointment_xl` | Honing Oil XL | 1 | 配方：`alchemytable/melee_damage_anointment_xl.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json` |
| `bloodmagic:mimic` | Opaque Mimic | 1 | 指南提及：`utility/nyi.json`；方块掉落表包含自身：`blocks/mimic.json`；结构模板提及：`standard/big_library_1.nbt`, `standard/corner_zombie_trap.nbt`, `standard/mine_junction_station.nbt` |
| `bloodmagic:mineentrancekey` | Foreman's Key | 1 | 箱子战利品：`chests/standard_dungeon/mines_key.json`；指南提及：`dungeons/keys.json`, `utility/getting_started.json` |
| `bloodmagic:minekey` | Miner's Key | 1 | 配方：`soulforge/mine_key.json`；箱子战利品：`chests/mines/mine_key_loot.json` |
| `bloodmagic:mundanelengtheningcatalyst` | Small Lengthening Catalyst | 1 | 配方：`alchemytable/mundane_lengthening.json`；箱子战利品：`chests/standard_dungeon/decent_alchemy.json`, `chests/standard_dungeon/strong_alchemy.json` |
| `bloodmagic:mundanepowercatalyst` | Small Power Catalyst | 1 | 箱子战利品：`chests/standard_dungeon/decent_alchemy.json`, `chests/standard_dungeon/strong_alchemy.json`；配方：`alchemytable/mundane_power.json` |
| `bloodmagic:nether_soil` | （无英文名称） | 1 | 指南提及：`utility/nyi.json` |
| `bloodmagic:orbcapacityrune` | Rune of the Orb | 1 | 方块掉落表包含自身：`blocks/orbcapacityrune.json`；指南提及：`altar/blood_rune/orb_rune.json`；配方：`arc/reversion/orb_rune.json`, `blood_rune_orb.json` |
| `bloodmagic:orbcapacityrune2` | Reinforced Rune of the Orb | 1 | 配方：`blood_rune_orb_2.json`；方块掉落表包含自身：`blocks/orbcapacityrune2.json` |
| `bloodmagic:primitive_crystalline_resonator` | Reinforced Resonator | 2 | 箱子战利品：`chests/mines/smithy_loot.json`；配方：`soulforge/primitive_resonator.json`；结构模板提及：`standard/mine_station_1.nbt`, `standard/mine_wolf_den.nbt` |
| `bloodmagic:primitive_explosive_cell` | Reinforced Explosive Cell | 2 | 箱子战利品：`chests/mines/smithy_loot.json`, `chests/standard_dungeon/decent_smithy.json`；配方：`alchemytable/explosive_cell.json`；结构模板提及：`standard/mine_station_1.nbt`, `standard/mine_wolf_den.nbt` |
| `bloodmagic:primitive_hydration_cell` | Primitive Hydration Cell | 2 | 配方：`primitive_hydration_cell.json`；指南提及：`utility/alchemical_reaction_chamber.json` |
| `bloodmagic:quick_draw_anointment_2` | Dexterity Alkahest II | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/quick_draw_anointment_2.json` |
| `bloodmagic:quick_draw_anointment_3` | Dexterity Alkahest III | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json`；配方：`alchemytable/quick_draw_anointment_3.json` |
| `bloodmagic:quick_draw_anointment_l` | Dexterity Alkahest L | 1 | 配方：`alchemytable/quick_draw_anointment_l.json` |
| `bloodmagic:quick_draw_anointment_xl` | Dexterity Alkahest XL | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`；配方：`alchemytable/quick_draw_anointment_xl.json` |
| `bloodmagic:rawcatalyst` | Raw Will Catalyst | 1 | 指南提及：`demon_will/will_manipulation/will_catalysts.json`, `rituals/ritual_list/ritual_crystal_catalyst.json`；配方：`soulforge/raw_catalyst.json` |
| `bloodmagic:rawdemonite` | Raw Demonite | 1 | 指南提及：`dungeons/demonite.json`；配方：`arc/reversion/bleeding_edge.json`, `raw_hellforged_block_to_item.json` |
| `bloodmagic:rawdemoniteblock` | Block of Raw Demonite | 1 | 方块掉落表包含自身：`blocks/rawdemoniteblock.json`；配方：`raw_hellforged_block.json` |
| `bloodmagic:reagentbinding` | Binding Reagent | 1 | 配方：`alchemytable/reagent_binding.json`；指南提及：`alchemy_array/living_equipment/living_basics.json` |
| `bloodmagic:ritualstone` | Ritual Stone | 1 | 配方：`ritual_stone_blank.json`；方块掉落表包含自身：`blocks/ritualstone.json` |
| `bloodmagic:ritualtinkerer` | Ritual Tinkerer | 1 | 配方：`ritual_reader.json`；指南提及：`rituals/ritual_tinkerer.json` |
| `bloodmagic:sacrificerune` | Rune of Sacrifice | 1 | 配方：`arc/reversion/sac.json`, `blood_rune_sacrifice.json`；方块掉落表包含自身：`blocks/sacrificerune.json`；指南提及：`altar/blood_rune/sacrifice_rune.json` |
| `bloodmagic:sacrificerune2` | Reinforced Rune of Sacrifice | 1 | 方块掉落表包含自身：`blocks/sacrificerune2.json`；配方：`blood_rune_sac_2.json` |
| `bloodmagic:sand_hellforged` | Hellforged Sand | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json` 等；配方：`arc/dustsfrom_gravel_hellforged.json`, `arc/dustsfrom_ingot_hellforged.json`, `arc/dustsfrom_ore_hellforged.json`, `arc/dustsfrom_raw_hellforged.json` |
| `bloodmagic:sand_netherite` | Netherite Scrap Sand | 1 | 箱子战利品：`chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`arc/dustsfrom_gravel_netherite_scrap.json`, `arc/dustsfrom_ingot_netherite_scrap.json`, `arc/dustsfrom_ore_netherite_scrap.json`；指南提及：`utility/ore_processing.json` |
| `bloodmagic:selfsacrificerune` | Rune of Self Sacrifice | 1 | 方块掉落表包含自身：`blocks/selfsacrificerune.json`；指南提及：`altar/blood_rune/self_sacrifice_rune.json`；配方：`arc/reversion/self_sac.json`, `blood_rune_self_sacrifice.json` |
| `bloodmagic:selfsacrificerune2` | Reinforced Rune of Self Sacrifice | 1 | 方块掉落表包含自身：`blocks/selfsacrificerune2.json`；配方：`blood_rune_self_sac_2.json` |
| `bloodmagic:silk_touch_anointment` | Soft Coating | 1 | 箱子战利品：`chests/simple_dungeon/potion_ingredients.json`；指南提及：`alchemy_table/anointments/silk_touch_anointment.json`；配方：`alchemytable/silk_touch_anointment.json` |
| `bloodmagic:silk_touch_anointment_l` | Soft Coating L | 1 | 箱子战利品：`chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/silk_touch_anointment_l.json` |
| `bloodmagic:silk_touch_anointment_xl` | Soft Coating XL | 1 | 配方：`alchemytable/silk_touch_anointment_xl.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json` |
| `bloodmagic:slate_ampoule` | Slate Ampoule | 1 | 指南提及：`demon_will/demonic_items/throwing_daggers.json`；指南说明注射飞刀击杀生物时概率掉落 |
| `bloodmagic:slate_vial` | Slate-infused Vial | 1 | 配方：`alchemytable/slate_vial.json` |
| `bloodmagic:smelting_anointment_l` | Slow-burning Oil L | 1 | 箱子战利品：`chests/mines/ore_loot.json`, `chests/standard_dungeon/decent_loot.json`, `chests/standard_dungeon/decent_smithy.json`, `chests/standard_dungeon/great_loot.json`, `chests/standard_dungeon/mines_key.json`；配方：`alchemytable/smelting_anointment_l.json` |
| `bloodmagic:smelting_anointment_xl` | Slow-burning Oil XL | 1 | 配方：`alchemytable/smelting_anointment_xl.json`；箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/smithy_loot.json` |
| `bloodmagic:special_dungeon_seal` | （无英文名称） | 1 | 方块掉落表为空；指南提及：`dungeons/endless_realm.json` |
| `bloodmagic:spectral` | （无英文名称） | 1 | 方块掉落表为空；方块掉落表 entries 为空 |
| `bloodmagic:speedrune` | Speed Rune | 1 | 指南提及：`altar/blood_rune/speed_rune.json`；配方：`arc/reversion/speed.json`, `blood_rune_speed.json`；方块掉落表包含自身：`blocks/speedrune.json` |
| `bloodmagic:speedrune2` | Reinforced Speed Rune | 1 | 方块掉落表包含自身：`blocks/speedrune2.json`；配方：`blood_rune_speed_2.json` |
| `bloodmagic:spikes` | Spikes | 1 | 指南提及：`dungeons/lobby.json`；方块掉落表为空 |
| `bloodmagic:standardfillingagent` | Standard Filling Agent | 1 | 箱子战利品：`chests/standard_dungeon/strong_alchemy.json` |
| `bloodmagic:steadfastcatalyst` | Steadfast Will Catalyst | 1 | 配方：`soulforge/steadfast_catalyst.json` |
| `bloodmagic:stonebrickpath` | Stone Path | 1 | 配方：`path/path_stone.json`；方块掉落表包含自身：`blocks/stonebrickpath.json` |
| `bloodmagic:stonetilepath` | Tiled Stone Path | 1 | 方块掉落表包含自身：`blocks/stonetilepath.json`；配方：`path/path_stonetile.json` |
| `bloodmagic:strong_tau` | Saturated Tau | 1 | 箱子战利品：`chests/mines/decent_loot.json`, `chests/mines/food_loot.json`, `chests/mines/mine_key_loot.json`, `chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json` 等；指南提及：`dungeons/tau_fruit.json`；方块掉落表包含自身：`blocks/strong_tau.json`；结构模板提及：`standard/mine_wolf_den.nbt` |
| `bloodmagic:tauoil` | Tau Oil | 1 | 配方：`alchemytable/tau_oil.json`；箱子战利品：`chests/simple_dungeon/farm_parts.json`, `chests/simple_dungeon/farm_tools.json`, `chests/simple_dungeon/food.json` |
| `bloodmagic:throwing_dagger_syringe` | Syringe Throwing Dagger | 1 | 配方：`soulforge/throwing_dagger_syringe.json` |
| `bloodmagic:tippedamethystthrowingdagger` | Tipped Amethyst Throwing Dagger | 1 | 配方：`arc/tipped_copper.json` |
| `bloodmagic:upgradescraps` | Living Armour Upgrade Scraps | 2 | 指南说明活化盔甲降级仪式将多余点数返还为碎片：`rituals/ritual_list/ritual_living_downgrade.json` |
| `bloodmagic:upgradetome` | Living Armour Upgrade Tome | 189 | 配方：`alchemytable/curios_upgrade.json`, `alchemytable/upgrade_brilliance.json`, `array/living_elytra_upgrade.json`；箱子战利品：`chests/mines/ore_loot.json`, `chests/mines/smithy_loot.json`, `chests/simple_dungeon/bastion.json`, `chests/simple_dungeon/library.json`, `chests/simple_dungeon/nether.json` 等；指南提及：`alchemy_array/living_equipment/living_tomes.json`, `alchemy_array/living_equipment/living_upgrades.json`, `rituals/ritual_list/ritual_upgrade_remove.json`, `utility/getting_started.json` |
| `bloodmagic:upgradetrainer` | Living Armour Training Bracelet | 1 | 指南提及：`alchemy_array/living_equipment/training_bracelet.json`；配方：`array/living_trainer.json` |
| `bloodmagic:vengefulcatalyst` | Vengeful Will Catalyst | 1 | 配方：`soulforge/vengeful_catalyst.json` |
| `bloodmagic:voiding_anointment_l` | Void Essence L | 1 | 配方：`alchemytable/voiding_anointment_l.json` |
| `bloodmagic:voiding_anointment_xl` | Void Essence XL | 1 | 配方：`alchemytable/voiding_anointment_xl.json` |
| `bloodmagic:waterritualstone` | Water Ritual Stone | 1 | 指南提及：`rituals/ritual_stones.json`；结构模板提及：`mini_dungeon/farm.nbt` |
| `bloodmagic:weak_tau` | Tau Fruit | 1 | 方块掉落表包含自身：`blocks/weak_tau.json`；箱子战利品：`chests/mines/food_loot.json`, `chests/simple_dungeon/bastion.json`, `chests/simple_dungeon/crypt.json`, `chests/simple_dungeon/farm_parts.json`, `chests/simple_dungeon/farm_tools.json` 等；指南提及：`dungeons/tau_fruit.json`；结构模板提及：`mini_dungeon/farm.nbt` |
| `bloodmagic:weapon_repair_anointment_2` | Repairing Salve II | 1 | 配方：`alchemytable/weapon_repair_anointment_2.json` |
| `bloodmagic:weapon_repair_anointment_3` | Repairing Salve III | 1 | 配方：`alchemytable/weapon_repair_anointment_3.json` |
| `bloodmagic:weapon_repair_anointment_l` | Repairing Salve L | 1 | 配方：`alchemytable/weapon_repair_anointment_l.json` |
| `bloodmagic:weapon_repair_anointment_xl` | Repairing Salve XL | 1 | 配方：`alchemytable/weapon_repair_anointment_xl.json` |
| `bloodmagic:will_power_anointment` | （无英文名称） | 1 | 指南提及：`utility/nyi.json` |
| `bloodmagic:woodbrickpath` | Wooden Path | 1 | 方块掉落表包含自身：`blocks/woodbrickpath.json`；配方：`path/path_wood.json` |
| `bloodmagic:woodtilepath` | Tiled Wooden Path | 1 | 配方：`path/path_woodtile.json`；方块掉落表包含自身：`blocks/woodtilepath.json` |
| `bloodmagic:wornstonebrickpath` | Worn Stone Path | 1 | 方块掉落表包含自身：`blocks/wornstonebrickpath.json`；配方：`path/path_wornstone.json` |
| `bloodmagic:wornstonetilepath` | Tiled Worn Stone Path | 1 | 方块掉落表包含自身：`blocks/wornstonetilepath.json`；配方：`path/path_wornstonetile.json` |
