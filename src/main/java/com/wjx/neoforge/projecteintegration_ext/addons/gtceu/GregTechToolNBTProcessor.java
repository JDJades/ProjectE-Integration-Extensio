package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.cover.filter.SimpleItemFilter;
import com.gregtechceu.gtceu.api.item.IGTTool;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.item.ItemMagnetBehavior;
import com.gregtechceu.gtceu.common.item.PortableScannerBehavior;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import moze_intel.projecte.emc.EMCMappingHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

@NBTProcessor(requiredMods = "gtceu")
public final class GregTechToolNBTProcessor implements INBTProcessor {
    private static final Set<String> POWER_UNITS = Set.of(
            "lv_power_unit", "mv_power_unit", "hv_power_unit", "ev_power_unit", "iv_power_unit");
    private static final Set<String> SCANNERS = Set.of(
            "portable_scanner", "prospector.lv", "prospector.hv", "prospector.luv");
    private static final Set<String> MAGNETS = Set.of("lv_item_magnet", "hv_item_magnet");
    private static final List<String> CACHED_TOOL_STATS = List.of(
            ToolHelper.TOOL_SPEED_KEY, ToolHelper.ATTACK_DAMAGE_KEY, ToolHelper.ATTACK_SPEED_KEY,
            ToolHelper.ENCHANTABILITY_KEY, ToolHelper.HARVEST_LEVEL_KEY, ToolHelper.DEFAULT_ENCHANTMENTS_KEY,
            ToolHelper.LAST_CRAFTING_USE_KEY);
    private static final List<String> USE_SETTINGS = List.of(
            ToolHelper.AOE_COLUMN_KEY, ToolHelper.AOE_ROW_KEY, ToolHelper.AOE_LAYER_KEY,
            ToolHelper.DISABLE_TREE_FELLING_KEY, ToolHelper.TORCH_PLACING_CACHE_SLOT_KEY, "Mode");

    @Override
    public String getName() {
        return "GregTechToolNBT";
    }

    @Override
    public String getDescription() {
        return "Learns GregTech tools and items with crafted battery capacities in their uncharged form.";
    }

    @Override
    public boolean hasPersistentNBT() {
        return true;
    }

    @Override
    public long recalculateEMC(ItemInfo info, long currentEMC) {
        return currentEMC;
    }

    @Override
    public @Nullable CompoundTag getPersistentNBT(ItemInfo info) {
        if (!info.hasNBT()) {
            return null;
        }
        CompoundTag tag = craftedTag(info.getItem(), info.getNBT());
        return tag != null && EMCMappingHandler.hasEmcValue(ItemInfo.fromItem(info.getItem(), tag)) ? tag : null;
    }

    static boolean isPowerUnit(Item item) {
        return hasGregTechId(item, POWER_UNITS);
    }

    static boolean hasCraftedCapacity(Item item) {
        return isPowerUnit(item) || hasGregTechId(item, SCANNERS) || hasGregTechId(item, MAGNETS);
    }

    private static boolean hasGregTechId(Item item, Set<String> paths) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id.getNamespace().equals("gtceu") && paths.contains(id.getPath());
    }

    static boolean isGregTechTool(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("gtceu") && IGTTool.class.isInstance(item);
    }

    static boolean isElectricTool(ItemStack stack) {
        return isGregTechTool(stack.getItem()) && GTCapabilityHelper.getElectricItem(stack) != null;
    }

    static @Nullable CompoundTag craftedTag(Item item, @Nullable CompoundTag original) {
        if (original == null) {
            return null;
        }
        boolean tool = isGregTechTool(item);
        boolean directBattery = hasCraftedCapacity(item);
        if (!tool && !directBattery) {
            return null;
        }
        CompoundTag tag = original.copy();
        ItemStack defaults = tool ? item.getDefaultInstance() : ItemStack.EMPTY;
        boolean electric = directBattery || isElectricTool(defaults);
        if (electric) {
            long capacity = tag.getLong(ToolHelper.MAX_CHARGE_KEY);
            if (!tag.contains(ToolHelper.MAX_CHARGE_KEY, Tag.TAG_LONG) || capacity <= 0
                    || capacity == Long.MAX_VALUE || tag.contains("Infinite")
                    || tag.contains(ToolHelper.CHARGE_KEY) && (!tag.contains(ToolHelper.CHARGE_KEY, Tag.TAG_LONG)
                        || tag.getLong(ToolHelper.CHARGE_KEY) < 0 || tag.getLong(ToolHelper.CHARGE_KEY) > capacity)) {
                return null;
            }
            tag.putLong(ToolHelper.CHARGE_KEY, 0);
        }
        if (tool) {
            if (!tag.contains(ToolHelper.TOOL_TAG_KEY, Tag.TAG_COMPOUND)
                    || !tag.contains(ToolHelper.BEHAVIOURS_TAG_KEY, Tag.TAG_COMPOUND)) {
                return null;
            }
            CompoundTag stats = tag.getCompound(ToolHelper.TOOL_TAG_KEY);
            if (!stats.contains(ToolHelper.MAX_DURABILITY_KEY, Tag.TAG_INT)
                    || stats.getInt(ToolHelper.MAX_DURABILITY_KEY) < 0
                    || !validDamage(tag) || !validDamage(stats)) {
                return null;
            }
            // Clear both damage fields, then let the running GTCEu version write its pristine stack format.
            tag.putInt(ToolHelper.DURABILITY_KEY, 0);
            stats.remove(ToolHelper.DURABILITY_KEY);
            CACHED_TOOL_STATS.forEach(stats::remove);
            CompoundTag behaviours = tag.getCompound(ToolHelper.BEHAVIOURS_TAG_KEY);
            CompoundTag defaultBehaviours = defaults.getTagElement(ToolHelper.BEHAVIOURS_TAG_KEY);
            for (String key : USE_SETTINGS) {
                Tag defaultSetting = defaultBehaviours == null ? null : defaultBehaviours.get(key);
                if (defaultSetting == null) {
                    behaviours.remove(key);
                } else {
                    behaviours.put(key, defaultSetting.copy());
                }
            }
            restoreDefaultNumberTypes(tag, defaults.getTag());
            defaults.setTag(tag);
            tag = defaults.getTag();
        }
        if (hasGregTechId(item, MAGNETS) && !normalizeMagnet(tag)) {
            return null;
        }
        if (hasGregTechId(item, SCANNERS) && tag.contains("Mode")) {
            int modes = switch (BuiltInRegistries.ITEM.getKey(item).getPath()) {
                case "portable_scanner" -> PortableScannerBehavior.DisplayMode.values().length;
                case "prospector.lv" -> 1;
                default -> 3;
            };
            if (!tag.contains("Mode", Tag.TAG_INT) || tag.getInt("Mode") < 0 || tag.getInt("Mode") >= modes) {
                return null;
            }
            tag.remove("Mode");
        }
        return tag;
    }

    private static boolean normalizeMagnet(CompoundTag tag) {
        if (!tag.contains(ItemMagnetBehavior.FILTER_TAG, Tag.TAG_COMPOUND)
                || (tag.contains(ItemMagnetBehavior.FILTER_ORDINAL_TAG)
                    && (!tag.contains(ItemMagnetBehavior.FILTER_ORDINAL_TAG, Tag.TAG_INT)
                        || tag.getInt(ItemMagnetBehavior.FILTER_ORDINAL_TAG) != 0))) {
            return false;
        }
        CompoundTag filter = tag.getCompound(ItemMagnetBehavior.FILTER_TAG);
        restoreDefaultNumberTypes(filter, MagnetDefaults.FILTER);
        if (!filter.equals(MagnetDefaults.FILTER)) {
            return false;
        }
        tag.remove(ItemMagnetBehavior.FILTER_ORDINAL_TAG);
        if (tag.contains("IsActive", Tag.TAG_BYTE)) {
            tag.remove("IsActive");
        }
        return true;
    }

    private static class MagnetDefaults {
        private static final CompoundTag FILTER = create();

        private static CompoundTag create() {
            SimpleItemFilter filter = SimpleItemFilter.loadFilter(new ItemStack(Items.PAPER));
            filter.setBlackList(true);
            return filter.saveFilter();
        }
    }

    private static Tag restoreDefaultNumberTypes(@Nullable Tag actual, @Nullable Tag expected) {
        // GT recipe JSON reads byte flags and short enchantment levels back as ints.
        if ((expected instanceof ByteTag || expected instanceof ShortTag) && actual instanceof IntTag actualInt
                && actualInt.getAsInt() == ((NumericTag) expected).getAsInt()) {
            return expected;
        }
        if (expected instanceof CompoundTag expectedCompound && actual instanceof CompoundTag actualCompound) {
            for (String key : actualCompound.getAllKeys()) {
                Tag value = actualCompound.get(key);
                Tag restored = restoreDefaultNumberTypes(value, expectedCompound.get(key));
                if (restored != value) {
                    actualCompound.put(key, restored);
                }
            }
        } else if (expected instanceof ListTag expectedList && actual instanceof ListTag actualList
                && actualList.size() == expectedList.size() && actualList.getElementType() == Tag.TAG_COMPOUND) {
            for (int i = 0; i < actualList.size(); i++) {
                restoreDefaultNumberTypes(actualList.get(i), expectedList.get(i));
            }
        }
        return actual;
    }

    private static boolean validDamage(CompoundTag tag) {
        return !tag.contains(ToolHelper.DURABILITY_KEY)
                || tag.contains(ToolHelper.DURABILITY_KEY, Tag.TAG_INT) && tag.getInt(ToolHelper.DURABILITY_KEY) >= 0;
    }

    public static long applyWear(ItemInfo original, ItemInfo persistent, long pristineValue) {
        if (!isGregTechTool(original.getItem())) {
            return pristineValue;
        }
        CompoundTag tag = original.getNBT();
        CompoundTag crafted = craftedTag(original.getItem(), tag);
        if (crafted == null || !crafted.equals(persistent.getNBT())) {
            return 0;
        }
        CompoundTag stats = tag.getCompound(ToolHelper.TOOL_TAG_KEY);
        int damage = Math.max(tag.getInt(ToolHelper.DURABILITY_KEY), stats.getInt(ToolHelper.DURABILITY_KEY));
        long lifetime = (long) stats.getInt(ToolHelper.MAX_DURABILITY_KEY) + 1L;
        long remaining = Math.max(0L, lifetime - damage);
        return pristineValue / lifetime * remaining + pristineValue % lifetime * remaining / lifetime;
    }
}
