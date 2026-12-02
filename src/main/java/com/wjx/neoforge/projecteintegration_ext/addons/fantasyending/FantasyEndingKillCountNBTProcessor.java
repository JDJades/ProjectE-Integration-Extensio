package com.wjx.neoforge.projecteintegration_ext.addons.fantasyending;

import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

@NBTProcessor(requiredMods = "fantasy_ending")
public final class FantasyEndingKillCountNBTProcessor implements INBTProcessor {
    private static final ResourceLocation FANTASY_ENDING_SWORD = ResourceLocation.tryParse("fantasy_ending:fantasy_ending_sword");

    @Override
    public String getName() {
        return "FantasyEndingKillCount";
    }

    @Override
    public String getDescription() {
        return "Keeps Fantasy Ending swords with a kill count out of EMC, including the repeatable boss reward.";
    }

    @Override
    public long recalculateEMC(ItemInfo info, long currentEMC) {
        // The UOM spawner can repeat the sword reward. It carries a nonzero kill count,
        // so keep it from inheriting the crafted sword's value from ProjectE's bare item fallback.
        if (info.hasNBT() && FANTASY_ENDING_SWORD.equals(ForgeRegistries.ITEMS.getKey(info.getItem()))
                && info.getNBT().getInt("KillsCount") > 0) {
            return 0;
        }
        return currentEMC;
    }
}
