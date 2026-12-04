package com.wjx.neoforge.projecteintegration_ext.addons;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRecipe;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

@EMCMapper(requiredMods = "fruitsdelight")
public final class FruitsDelightAddon implements IEMCMapper<NormalizedSimpleStack, Long> {
    @Override
    public String getName() {
        return "FruitsDelightCauldronMapper";
    }

    @Override
    public String getDescription() {
        return "Values fruit jelly and jello from Fruits Delight's cauldron interactions.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
        // Fruits Delight leaves this list empty when its cauldron recipes are disabled.
        if (CauldronRecipe.LIST.isEmpty()) {
            return;
        }

        NSSItem lemonSlice = NSSItem.createItem(FDFood.LEMON_SLICE.get());
        for (FruitType fruit : FruitType.values()) {
            // A full batch starts with one lemon slice in a water-filled cauldron and returns the empty cauldron.
            Map<NormalizedSimpleStack, Integer> ingredients = new HashMap<>();
            ingredients.put(lemonSlice, 1);
            ingredients.merge(NSSItem.createItem(fruit.getFruit()), 3 * fruit.jellyCost, Integer::sum);
            ingredients.put(NSSItem.createItem(Items.SUGAR), 1);

            Map<NormalizedSimpleStack, Integer> jellyIngredients = new HashMap<>(ingredients);
            jellyIngredients.put(NSSItem.createItem(Items.GLASS_BOTTLE), 3);
            collector.addConversion(3, NSSItem.createItem(fruit.getJelly()), jellyIngredients);

            ingredients.put(NSSItem.createItem(Items.SLIME_BALL), 1);
            ingredients.put(NSSItem.createItem(Items.BOWL), 3);
            collector.addConversion(3, NSSItem.createItem(fruit.getJello()), ingredients);
        }
    }
}
