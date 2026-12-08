package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import moze_intel.projecte.emc.EMCMappingHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

@NBTProcessor(requiredMods = "gtceu")
public final class GregTechMatchboxNBTProcessor implements INBTProcessor {
    private static final ResourceLocation MATCHBOX = ResourceLocation.fromNamespaceAndPath("gtceu", "matchbox");
    private static final String USES_LEFT = "usesLeft";
    private static final int FULL_USES = 16;

    @Override
    public String getName() {
        return "GregTechMatchbox";
    }

    @Override
    public String getDescription() {
        return "Scales the matchbox's consumable value by its remaining matches.";
    }

    @Override
    public long recalculateEMC(ItemInfo info, long currentEMC) {
        if (!MATCHBOX.equals(ForgeRegistries.ITEMS.getKey(info.getItem()))) {
            return currentEMC;
        }
        CompoundTag tag = info.getNBT();
        if (tag == null || !tag.contains(USES_LEFT)) {
            return currentEMC;
        }
        int usesLeft = tag.getInt(USES_LEFT);
        if (!tag.contains(USES_LEFT, Tag.TAG_INT) || usesLeft <= 0 || usesLeft > FULL_USES) {
            return 0;
        }

        // GregTech returns a sheet of paper when the last match is used.
        long paper = Math.min(currentEMC, EMCMappingHandler.getStoredEmcValue(ItemInfo.fromItem(Items.PAPER)));
        long matches = currentEMC - paper;
        return paper + matches / FULL_USES * usesLeft + matches % FULL_USES * usesLeft / FULL_USES;
    }
}
