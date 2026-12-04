package com.wjx.neoforge.projecteintegration_ext.addons;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.sammy.malum.core.systems.ritual.MalumRitualRecipeData;
import com.sammy.malum.core.systems.ritual.MalumRitualTier;
import com.sammy.malum.core.systems.ritual.MalumRitualType;
import com.sammy.malum.registry.common.RitualRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFake;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.systems.recipe.IngredientWithCount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EMCMapper(requiredMods = MalumAddon.MOD_ID)
public final class MalumRitualShardMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    @Override
    public String getName() {
        return "MalumRitualShardMapper";
    }

    @Override
    public String getDescription() {
        return "Values Malum ritual shards using their spirit charge and any loaded ritual recipe.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
        Item shard = ItemRegistry.RITUAL_SHARD.get();
        NSSFake.setCurrentNamespace(getName());
        try {
            for (MalumRitualType ritual : RitualRegistry.RITUALS) {
                Map<NormalizedSimpleStack, Integer> setup = getSetupCost(ritual, collector);
                if (setup == null) {
                    continue;
                }

                NSSItem spirit = NSSItem.createItem(ritual.spirit.spiritShard.get());
                for (MalumRitualTier tier : MalumRitualTier.TIERS) {
                    Map<NormalizedSimpleStack, Integer> cost = new HashMap<>(setup);
                    cost.merge(spirit, tier.spiritThreshold, Integer::sum);
                    collector.addConversion(1, NSSItem.createItem(shard, ritual.createShardNBT(tier)), cost);
                }
            }
        } finally {
            NSSFake.resetNamespace();
        }
    }

    private static Map<NormalizedSimpleStack, Integer> getSetupCost(
            MalumRitualType ritual, IMappingCollector<NormalizedSimpleStack, Long> collector) {
        Map<NormalizedSimpleStack, Integer> cost = new HashMap<>();
        MalumRitualRecipeData recipe = ritual.getRecipeData();
        if (recipe == null) {
            // The creative tab also lists rituals without a Plinth recipe in this version.
            return cost;
        }

        List<IngredientWithCount> ingredients = new ArrayList<>();
        ingredients.add(recipe.input);
        ingredients.addAll(recipe.extraItems);
        for (int index = 0; index < ingredients.size(); index++) {
            IngredientWithCount ingredient = ingredients.get(index);
            List<NSSItem> choices = Arrays.stream(ingredient.ingredient.getItems())
                    .filter(stack -> !stack.isEmpty())
                    .map(NSSItem::createItem)
                    .distinct()
                    .toList();
            if (choices.isEmpty() || ingredient.count < 1) {
                return null;
            }
            if (choices.size() == 1) {
                cost.merge(choices.get(0), ingredient.count, Integer::sum);
            } else {
                NormalizedSimpleStack alternatives = NSSFake.create(ritual.identifier + "/" + index);
                cost.put(alternatives, ingredient.count);
                for (NSSItem choice : choices) {
                    collector.addConversion(1, alternatives, Collections.singletonMap(choice, 1));
                }
            }
        }
        return cost;
    }
}
