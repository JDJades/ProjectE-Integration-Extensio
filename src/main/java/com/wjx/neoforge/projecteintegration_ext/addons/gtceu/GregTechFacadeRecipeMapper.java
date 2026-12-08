package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.recipe.FacadeCoverRecipe;
import com.gregtechceu.gtceu.common.item.FacadeItemBehaviour;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;

@RecipeTypeMapper(requiredMods = "gtceu", priority = 10)
public final class GregTechFacadeRecipeMapper extends ARecipeTypeMapper<Recipe<?>> {
    @Override
    public String getName() {
        return "GregTechFacadeCover";
    }

    @Override
    public String getDescription() {
        return "Calculates EMC for GregTech facade covers using the iron plate and the block they imitate.";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == RecipeType.CRAFTING;
    }

    @Override
    public boolean convertRecipe(Recipe<?> recipe) {
        if (!(recipe instanceof FacadeCoverRecipe facade)) {
            return false;
        }

        ItemStack prototype = facade.getResultItem(registryAccess);
        NSSInput plate = new NSSInput(new IngredientMap<>(), true);
        // The special recipe advertises the iron plate and a stone example for the variable block.
        if (!convertIngredient(facade.getIngredients().get(0), plate.ingredientMap, plate.fakeGroupMap)
                || plate.getMap().isEmpty()) {
            return addConversionsAndReturn(plate.fakeGroupMap, false);
        }

        for (Item item : ForgeRegistries.ITEMS) {
            if (!(item instanceof BlockItem blockItem)) {
                continue;
            }
            BlockState state = blockItem.getBlock().defaultBlockState();
            if (!FacadeItemBehaviour.isValidFacade(state) || item.hasCraftingRemainingItem(new ItemStack(item))) {
                continue;
            }
            ItemStack result = prototype.copy();
            FacadeItemBehaviour.setFacadeState(result, state);
            NSSOutput output = new NSSOutput(result, true);
            var ingredients = new HashMap<>(plate.getMap());
            ingredients.merge(NSSItem.createItem(item), 1, Integer::sum);
            mapper.addConversion(output.amount, output.nss, ingredients);
        }
        return addConversionsAndReturn(plate.fakeGroupMap, true);
    }
}
