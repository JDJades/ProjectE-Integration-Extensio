package com.wjx.neoforge.projecteintegration_ext.addons;

import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import io.github.lightman314.lightmanscurrency.common.core.ModItems;
import io.github.lightman314.lightmanscurrency.common.crafting.CoinMintRecipe;
import io.github.lightman314.lightmanscurrency.common.crafting.RecipeTypes;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Arrays;
import java.util.Map;

@RecipeTypeMapper(requiredMods = "lightmanscurrency")
public final class LightmansCurrencyAddon extends ARecipeTypeMapper<CoinMintRecipe> {
    @Override
    public String getName() {
        return "LightmansCurrencyCoinMintMapper";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == RecipeTypes.COIN_MINT.get();
    }

    @Override
    public NSSOutput getOutput(CoinMintRecipe recipe) {
        ItemStack output = recipe.getResultItem(registryAccess);
        if (!output.hasTag() && (output.is(ModItems.COIN_COPPER.get()) || output.is(ModItems.COIN_IRON.get())
                || output.is(ModItems.COIN_GOLD.get()) || output.is(ModItems.COIN_EMERALD.get())
                || output.is(ModItems.COIN_DIAMOND.get()) || output.is(ModItems.COIN_NETHERITE.get()))) {
            return new NSSOutput(output);
        }
        return null;
    }

    @Override
    public NSSInput getInput(CoinMintRecipe recipe) {
        // The mint consumes the full input stack count without returning crafting containers.
        NormalizedSimpleStack[] materials = Arrays.stream(recipe.getIngredient().getItems())
                .filter(stack -> !stack.isEmpty())
                .map(NSSItem::createItem)
                .distinct()
                .toArray(NormalizedSimpleStack[]::new);
        if (materials.length == 0) {
            return null;
        }

        IngredientMap<NormalizedSimpleStack> input = new IngredientMap<>();
        if (materials.length == 1) {
            input.addIngredient(materials[0], recipe.ingredientCount);
        } else {
            Tuple<NormalizedSimpleStack, Boolean> group = getFakeGroup(materials);
            input.addIngredient(group.getA(), recipe.ingredientCount);
            if (group.getB()) {
                for (NormalizedSimpleStack material : materials) {
                    mapper.addConversion(1, group.getA(), Map.of(material, 1));
                }
            }
        }
        return new NSSInput(input, true);
    }
}
