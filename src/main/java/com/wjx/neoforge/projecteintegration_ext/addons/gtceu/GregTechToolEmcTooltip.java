package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.tag.TagUtil;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.mojang.blaze3d.systems.RenderSystem;
import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.config.EmcConfig;
import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.event.EMCRemapEvent;
import moze_intel.projecte.config.ProjectEConfig;
import moze_intel.projecte.emc.EMCMappingHandler;
import moze_intel.projecte.emc.nbt.NBTManager;
import moze_intel.projecte.utils.Constants;
import moze_intel.projecte.utils.EMCHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = PEIntegration.MODID, value = Dist.CLIENT)
public final class GregTechToolEmcTooltip {
    private static final Set<String> TRACKED_TOOLS = Set.of(
            "iron_scythe", "diamond_scythe", "lv_steel_drill", "ev_steel_drill",
            "lv_steel_chainsaw", "lv_steel_wrench", "lv_power_unit", "portable_scanner", "lv_item_magnet",
            "iron_crowbar", "steel_crowbar", "steel_chestplate");
    private static final int MAX_SAMPLES_PER_TOOL = 4;
    private static final EmcRange NO_PRICE = new EmcRange(0, 0);
    private static final Map<ResourceLocation, Set<TooltipSample>> loggedTooltips = new HashMap<>();
    private static final Map<ItemInfo, EmcRange> previewPrices = new HashMap<>();
    private static int loadIndex = -1;

    private GregTechToolEmcTooltip() {}

    private static final class ToolTags {
        private static final TagKey<Item> CROWBARS = TagUtil.createItemTag("tools/crowbars");
    }

    @SubscribeEvent
    public static void logChargeableCoverage(EMCRemapEvent event) {
        if (!EmcModConfig.isEnabled("gtceu") || EMCMappingHandler.getEmcMapSize() == 0) {
            return;
        }
        Set<Item> priced = EMCMappingHandler.getMappedItems().stream()
                .filter(info -> EMCMappingHandler.getStoredEmcValue(info) > 0)
                .map(ItemInfo::getItem).collect(Collectors.toSet());
        Set<String> missing = new TreeSet<>();
        int covered = 0;
        for (var entry : ForgeRegistries.ITEMS.getEntries()) {
            ResourceLocation id = entry.getKey().location();
            if (!id.getNamespace().equals("gtceu") || id.getPath().equals("portable_debug_scanner")) {
                continue;
            }
            Item item = entry.getValue();
            var electric = GTCapabilityHelper.getElectricItem(new ItemStack(item));
            if (electric == null || !electric.chargeable()) {
                continue;
            }
            if (priced.contains(item)) {
                covered++;
            } else {
                missing.add(id.getPath());
            }
        }
        if (covered > 0 || !missing.isEmpty()) {
            PEIntegration.LOGGER.info("[GT tool EMC] Chargeable item coverage: {} priced, {} missing: {}",
                    covered, missing.size(), missing);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        if (!RenderSystem.isOnRenderThread()) {
            return;
        }
        var stack = event.getItemStack();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals("gtceu") || EMCMappingHandler.getEmcMapSize() == 0) {
            return;
        }
        int currentLoadIndex = EMCMappingHandler.getLoadIndex();
        if (loadIndex != currentLoadIndex) {
            loggedTooltips.clear();
            previewPrices.clear();
            loadIndex = currentLoadIndex;
        }
        addPreviewPrice(event);
        if (TRACKED_TOOLS.contains(id.getPath())) {
            logTooltip(event, id);
        }
    }

    private static void addPreviewPrice(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        CompoundTag tag = stack.getTag();
        if (!ProjectEConfig.client.emcToolTips.get()
                || (ProjectEConfig.client.shiftEmcToolTips.get() && !Screen.hasShiftDown())
                || !EmcModConfig.isEnabled("gtceu")) {
            return;
        }
        boolean tool = GregTechToolNBTProcessor.isGregTechTool(stack.getItem());
        if (!tool && !GregTechToolNBTProcessor.hasCraftedCapacity(stack.getItem())) {
            return;
        }

        ItemInfo key = tool ? getToolPreviewKey(stack, tag) : getDevicePreviewKey(stack, tag);
        if (key == null || EMCHelper.doesItemHaveEmc(stack)) {
            return;
        }

        EmcRange price = previewPrices.computeIfAbsent(key, GregTechToolEmcTooltip::findPreviewPrices);
        if (price == NO_PRICE) {
            return;
        }
        String minimum = Constants.EMC_FORMATTER.format(price.minimum());
        String maximum = Constants.EMC_FORMATTER.format(price.maximum());
        var line = price.minimum() == price.maximum()
                ? Component.translatable("tooltip.projecteintegration_ext.gt_tool_emc", minimum)
                : Component.translatable("tooltip.projecteintegration_ext.gt_tool_emc_range", minimum, maximum);
        event.getToolTip().add(line.withStyle(ChatFormatting.YELLOW));
    }

    private static ItemInfo getToolPreviewKey(ItemStack stack, CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        if (stack.is(ToolTags.CROWBARS)) {
            if (tag.getCompound(ToolHelper.TOOL_TAG_KEY).contains(ToolHelper.TINT_COLOR_KEY) || stack.isDamaged()) {
                return null;
            }
            CompoundTag normalized = GregTechToolNBTProcessor.craftedTag(stack.getItem(), tag);
            return normalized == null ? null : ItemInfo.fromItem(stack.getItem(), normalized);
        }
        if (!tag.contains(ToolHelper.MAX_CHARGE_KEY, Tag.TAG_LONG)) {
            return null;
        }
        var electricItem = GTCapabilityHelper.getElectricItem(stack);
        if (electricItem == null) {
            return null;
        }
        long capacity = tag.getLong(ToolHelper.MAX_CHARGE_KEY);
        long charge = tag.getLong(ToolHelper.CHARGE_KEY);
        if (!(capacity == Integer.MAX_VALUE && charge == capacity)) {
            if (charge != 0) {
                return null;
            }
            // The recipe preview uses the tier's default power unit before a crafted unit supplies its capacity.
            var powerUnit = switch (electricItem.getTier()) {
                case GTValues.LV -> GTItems.POWER_UNIT_LV;
                case GTValues.MV -> GTItems.POWER_UNIT_MV;
                case GTValues.HV -> GTItems.POWER_UNIT_HV;
                case GTValues.EV -> GTItems.POWER_UNIT_EV;
                case GTValues.IV -> GTItems.POWER_UNIT_IV;
                default -> null;
            };
            var defaultUnit = powerUnit == null ? null : GTCapabilityHelper.getElectricItem(powerUnit.asStack());
            if (defaultUnit == null || defaultUnit.getMaxCharge() != capacity) {
                return null;
            }
        }
        CompoundTag normalized = GregTechToolNBTProcessor.craftedTag(stack.getItem(), tag);
        if (normalized == null) {
            return null;
        }
        normalized.remove(ToolHelper.MAX_CHARGE_KEY);
        return ItemInfo.fromItem(stack.getItem(), normalized);
    }

    private static ItemInfo getDevicePreviewKey(ItemStack stack, CompoundTag tag) {
        if (tag != null && !tag.isEmpty()) {
            var electric = GTCapabilityHelper.getElectricItem(stack);
            if (electric == null || tag.size() != 1 || !tag.contains(ToolHelper.CHARGE_KEY, Tag.TAG_LONG)
                    || tag.getLong(ToolHelper.CHARGE_KEY) != electric.getMaxCharge()) {
                return null;
            }
        }
        return ItemInfo.fromItem(stack.getItem());
    }

    private static EmcRange findPreviewPrices(ItemInfo key) {
        long minimum = Long.MAX_VALUE;
        long maximum = 0;
        boolean crowbar = new ItemStack(key.getItem()).is(ToolTags.CROWBARS);
        for (ItemInfo mapped : EMCMappingHandler.getMappedItems()) {
            if (mapped.getItem() != key.getItem() || !mapped.hasNBT()) {
                continue;
            }
            CompoundTag variant = mapped.getNBT().copy();
            CompoundTag variantProperties = crowbar ? variant.getCompound(ToolHelper.TOOL_TAG_KEY) : variant;
            String variantKey = crowbar ? ToolHelper.TINT_COLOR_KEY : ToolHelper.MAX_CHARGE_KEY;
            if (!variantProperties.contains(variantKey)) {
                continue;
            }
            variantProperties.remove(variantKey);
            if (!key.hasNBT() || variant.equals(key.getNBT())) {
                long price = EMCMappingHandler.getStoredEmcValue(mapped);
                if (price > 0) {
                    minimum = Math.min(minimum, price);
                    maximum = Math.max(maximum, price);
                }
            }
        }
        return maximum == 0 ? NO_PRICE : new EmcRange(minimum, maximum);
    }

    private static void logTooltip(ItemTooltipEvent event, ResourceLocation id) {
        var stack = event.getItemStack();
        Set<TooltipSample> samples = loggedTooltips.computeIfAbsent(id, ignored -> new HashSet<>());
        if (samples.size() >= MAX_SAMPLES_PER_TOOL) {
            return;
        }

        ItemInfo original = ItemInfo.fromItem(stack.getItem(), stack.getTag() == null ? null : stack.getTag().copy());
        long value = EMCHelper.getEmcValue(original);
        boolean emcLinePresent = false;
        if (value > 0) {
            var expected = EMCHelper.getEmcTextComponent(value, 1).getContents();
            emcLinePresent = event.getToolTip().stream().anyMatch(line -> line.getContents().equals(expected));
        }
        if (!samples.add(new TooltipSample(original, value, emcLinePresent))) {
            return;
        }

        var normalized = GregTechToolNBTProcessor.craftedTag(original.getItem(), original.getNBT());
        ItemInfo persistent = NBTManager.getPersistentInfo(original);
        ItemInfo normalizedInfo = ItemInfo.fromItem(original.getItem(), normalized);
        boolean previewLinePresent = event.getToolTip().stream()
                .anyMatch(line -> line.getContents() instanceof TranslatableContents translation
                        && translation.getKey().startsWith("tooltip.projecteintegration_ext.gt_tool_emc"));
        PEIntegration.LOGGER.info(
                "[GT tool EMC] Tooltip {} value={} emcLine={} previewLine={} show={} shiftRequired={} fallback={} "
                        + "exact={} normalized={} persistent={} rawNBT={} normalizedNBT={} persistentNBT={}",
                id, value, emcLinePresent, previewLinePresent, ProjectEConfig.client.emcToolTips.get(),
                ProjectEConfig.client.shiftEmcToolTips.get(), EmcConfig.PERSISTENT_NBT_EMC_FALLBACK.get(),
                EMCMappingHandler.getStoredEmcValue(original), EMCMappingHandler.getStoredEmcValue(normalizedInfo),
                EMCMappingHandler.getStoredEmcValue(persistent), original.getNBT(), normalized, persistent.getNBT());
        var entries = EMCMappingHandler.getMappedItems().stream().filter(info -> info.getItem() == stack.getItem())
                .map(info -> info.getNBT() + "=" + EMCMappingHandler.getStoredEmcValue(info)).limit(8).toList();
        PEIntegration.LOGGER.info("[GT tool EMC] Registered entries for {}: {}", id, entries);
    }

    private record TooltipSample(ItemInfo item, long value, boolean emcLinePresent) {}

    private record EmcRange(long minimum, long maximum) {}
}
