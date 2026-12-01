package com.wjx.neoforge.projecteintegration_ext.addons.apotheosis;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.Apotheosis;
import dev.shadowsoffire.apotheosis.adventure.Adventure;
import dev.shadowsoffire.apotheosis.adventure.affix.salvaging.SalvagingRecipe;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import dev.shadowsoffire.apotheosis.adventure.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.Gem;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemRegistry;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.cutting.GemCuttingMenu;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

@EMCMapper(requiredMods = "apotheosis")
public final class ApotheosisGemMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    private static final int COMMON_GEM_WEIGHT = 10;

    @Override
    public String getName() {
        return "ApotheosisGemMapper";
    }

    @Override
    public String getDescription() {
        return "Values loose Apotheosis gems by rarity, base drop weight and maximum Gem Dust yield.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
        if (!Apotheosis.enableAdventure) {
            return;
        }

        Item dust = Adventure.Items.GEM_DUST.get();
        NSSItem dustNss = NSSItem.createItem(dust);
        var rarities = RarityRegistry.INSTANCE.getOrderedRarities();
        List<SalvagingRecipe> salvaging = resources.getRecipeManager().getAllRecipesFor(Apoth.RecipeTypes.SALVAGING);

        for (Gem gem : GemRegistry.INSTANCE.getValues()) {
            if (gem.getWeight() <= 0 && gem.getQuality() <= 0) {
                continue;
            }

            int weight = Math.max(1, gem.getWeight());
            int nextPrice = 0;
            for (int index = rarities.size() - 1; index >= 0; index--) {
                LootRarity rarity = rarities.get(index).get();
                if (gem.clamp(rarity) != rarity) {
                    continue;
                }

                ItemStack stack = GemRegistry.createGemStack(gem, rarity);
                int rarityPremium = (int) Math.ceil((index + 1) * (double) COMMON_GEM_WEIGHT / weight);
                int price = maxDustYield(stack, dust, salvaging) + rarityPremium;

                // Upgrading consumes two gems and dust, plus a rarity material. Work down the tiers
                // so the two gems and dust alone cover the result even with changed salvage yields.
                int upgradeFloor = (nextPrice - GemCuttingMenu.getDustCost(rarity) + 1) / 2;
                price = Math.max(price, upgradeFloor);
                nextPrice = price;

                // ProjectE checks ingredient maps with containsKey(null).
                collector.addConversion(1, NSSItem.createItem(stack.getItem(), stack.getTag()),
                        Collections.singletonMap(dustNss, price));
            }
        }
    }

    private static int maxDustYield(ItemStack gem, Item dust, List<SalvagingRecipe> recipes) {
        int maximum = 1; // Crushing a gem under a falling anvil yields one dust.
        for (SalvagingRecipe recipe : recipes) {
            if (recipe.matches(gem)) {
                int yield = recipe.getOutputs().stream()
                        .filter(output -> output.getStack().is(dust))
                        .mapToInt(SalvagingRecipe.OutputData::getMax)
                        .sum();
                maximum = Math.max(maximum, yield);
            }
        }
        return maximum;
    }
}
