package com.wjx.neoforge.projecteintegration_ext.addons.apotheosis;

import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemItem;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemRegistry;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

@NBTProcessor(requiredMods = "apotheosis")
public final class ApotheosisGemNBTProcessor implements INBTProcessor {
    @Override
    public String getName() {
        return "ApotheosisGemProcessor";
    }

    @Override
    public String getDescription() {
        return "Keeps the type and rarity of loose Apotheosis gems for transmutation.";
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
        if (!(info.getItem() instanceof GemItem) || !info.hasNBT()) {
            return null;
        }

        GemInstance gem = GemInstance.unsocketed(info.createStack());
        if (!gem.isValidUnsocketed()) {
            return null;
        }

        return GemRegistry.createGemStack(gem.gem().get(), gem.rarity().get()).getTag();
    }
}
