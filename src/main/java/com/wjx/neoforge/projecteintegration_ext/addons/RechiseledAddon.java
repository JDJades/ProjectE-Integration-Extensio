package com.wjx.neoforge.projecteintegration_ext.addons;

import com.supermartijn642.rechiseled.api.chiseling.ChiselingBlockShape;
import com.supermartijn642.rechiseled.api.chiseling.ChiselingEntry;
import com.supermartijn642.rechiseled.api.chiseling.ChiselingRecipe;
import com.supermartijn642.rechiseled.api.chiseling.ChiselingRecipeManager;
import com.supermartijn642.rechiseled.api.chiseling.ItemWithWorth;
import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import moze_intel.projecte.api.mapper.generator.IValueGenerator;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.shaded.org.apache.commons.math3.fraction.BigFraction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RechiseledAddon {
    public static final String MOD_ID = "rechiseled";

    private RechiseledAddon() {
    }

    public static IValueGenerator<NormalizedSimpleStack, BigFraction> withChiselingValues(
            IValueGenerator<NormalizedSimpleStack, BigFraction> generator) {
        return () -> {
            Map<NormalizedSimpleStack, BigFraction> values = generator.generateValues();
            addMissingValues(values);
            return values;
        };
    }

    private static void addMissingValues(Map<NormalizedSimpleStack, BigFraction> values) {
        List<ChiselingRecipe> recipes;
        try {
            recipes = ChiselingRecipeManager.get(false).getAllRecipes();
        } catch (IllegalStateException e) {
            PEIntegration.LOGGER.warn("Rechiseled chiseling recipes were unavailable during EMC mapping", e);
            return;
        }
        int initialCount = values.size();
        for (ChiselingRecipe recipe : recipes) {
            addRecipeValues(recipe, values);
        }
        PEIntegration.debugLog("Added {} Rechiseled EMC values from {} chiseling recipes", values.size() - initialCount, recipes.size());
    }

    private static void addRecipeValues(ChiselingRecipe recipe, Map<NormalizedSimpleStack, BigFraction> values) {
        Map<NSSItem, ItemWithWorth> members = new HashMap<>();
        for (ChiselingEntry entry : recipe.entries()) {
            for (ChiselingBlockShape shape : ChiselingBlockShape.values()) {
                addMember(members, entry.getRegularItem(shape));
                addMember(members, entry.getConnectingItem(shape));
            }
        }

        // Charge the cheapest existing price for the same amount of material. This keeps the existing
        // cheapest chiseling route and stops new variants from selling for more than their input cost.
        BigFraction lowestFullBlockEmc = null;
        for (var member : members.entrySet()) {
            float worth = member.getValue().worth();
            // The chisel's rounding conserves material for these ratios. Other datapack ratios may round up.
            if (worth != 1 && worth != 0.5F) {
                return;
            }
            long emc = values.getOrDefault(member.getKey(), BigFraction.ZERO).longValue();
            if (emc <= 0) {
                continue;
            }
            BigFraction fullBlockEmc = new BigFraction(emc);
            if (worth == 0.5F) {
                fullBlockEmc = fullBlockEmc.multiply(2);
            }
            if (lowestFullBlockEmc == null || fullBlockEmc.compareTo(lowestFullBlockEmc) < 0) {
                lowestFullBlockEmc = fullBlockEmc;
            }
        }
        if (lowestFullBlockEmc == null) {
            return;
        }

        for (var member : members.entrySet()) {
            NSSItem item = member.getKey();
            if (!MOD_ID.equals(item.getResourceLocation().getNamespace()) || !(member.getValue().item() instanceof BlockItem)) {
                continue;
            }
            BigFraction emc = member.getValue().worth() == 0.5F ? lowestFullBlockEmc.divide(2) : lowestFullBlockEmc;
            // Do not round a fractional EMC or replace an explicit ProjectE value, including zero.
            if (emc.getDenominator().equals(BigInteger.ONE) && emc.getNumerator().bitLength() <= Long.SIZE - 1) {
                values.putIfAbsent(item, emc);
            }
        }
    }

    private static void addMember(Map<NSSItem, ItemWithWorth> members, ItemWithWorth member) {
        if (member != null && member.item() != Items.AIR) {
            members.putIfAbsent(NSSItem.createItem(member.item()), member);
        }
    }
}
