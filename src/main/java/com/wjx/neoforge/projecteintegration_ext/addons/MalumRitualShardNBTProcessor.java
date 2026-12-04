package com.wjx.neoforge.projecteintegration_ext.addons;

import com.sammy.malum.common.item.spirit.RitualShardItem;
import com.sammy.malum.core.systems.ritual.MalumRitualTier;
import com.sammy.malum.core.systems.ritual.MalumRitualType;
import com.sammy.malum.registry.common.RitualRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

@NBTProcessor(requiredMods = MalumAddon.MOD_ID)
public final class MalumRitualShardNBTProcessor implements INBTProcessor {
    @Override
    public String getName() {
        return "MalumRitualShardProcessor";
    }

    @Override
    public String getDescription() {
        return "Keeps the ritual and spirit tier of charged Malum shards for transmutation.";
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
        if (info.getItem() != ItemRegistry.RITUAL_SHARD.get() || !info.hasNBT()) {
            return null;
        }

        CompoundTag tag = info.getNBT();
        if (!tag.contains(RitualShardItem.RITUAL_TYPE, Tag.TAG_STRING)
                || !tag.contains(RitualShardItem.STORED_SPIRITS, Tag.TAG_ANY_NUMERIC)) {
            return null;
        }

        ResourceLocation id = ResourceLocation.tryParse(tag.getString(RitualShardItem.RITUAL_TYPE));
        MalumRitualType ritual = id == null ? null : RitualRegistry.get(id);
        MalumRitualTier tier = MalumRitualTier.figureOutTier(tag.getInt(RitualShardItem.STORED_SPIRITS));
        return ritual != null && tier != null ? ritual.createShardNBT(tier) : null;
    }
}
