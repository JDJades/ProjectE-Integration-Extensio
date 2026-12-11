package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.recipe.FacadeCoverRecipe;
import com.gregtechceu.gtceu.common.item.FacadeItemBehaviour;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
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

        var ingredients = facade.getIngredients();
        int blockSlot = ingredients.size() - 1;
        if (blockSlot < 1 || blockSlot > 3) {
            return false;
        }

        NSSInput plate = new NSSInput(new IngredientMap<>(), true);
        // The last displayed ingredient is a stone example. GTCEu versions can use different plate counts.
        var gridItems = NonNullList.withSize(4, ItemStack.EMPTY);
        for (int slot = 0; slot < blockSlot; slot++) {
            var ingredient = ingredients.get(slot);
            ItemStack[] options = ingredient.getItems();
            if (options.length == 0 || !convertIngredient(ingredient, plate.ingredientMap, plate.fakeGroupMap)) {
                return addConversionsAndReturn(plate.fakeGroupMap, false);
            }
            gridItems.set(slot, options[0].copy());
        }
        if (plate.getMap().isEmpty()) {
            return addConversionsAndReturn(plate.fakeGroupMap, false);
        }

        var grid = new TransientCraftingContainer(null, 2, 2, gridItems);
        // Assemble through GTCEu so older facade stack data and newer block state data both match crafted items.
        for (Item item : ForgeRegistries.ITEMS) {
            if (!(item instanceof BlockItem)) {
                continue;
            }
            ItemStack candidate = new ItemStack(item);
            if (!FacadeItemBehaviour.isValidFacade(candidate) || item.hasCraftingRemainingItem(candidate)) {
                continue;
            }
            gridItems.set(blockSlot, candidate);
            ItemStack result = facade.assemble(grid, registryAccess);
            if (result.isEmpty() || !result.hasTag()) {
                continue;
            }
            NSSOutput output = new NSSOutput(result, true);
            var costs = new HashMap<>(plate.getMap());
            costs.merge(NSSItem.createItem(item), 1, Integer::sum);
            mapper.addConversion(output.amount, output.nss, costs);
        }
        return addConversionsAndReturn(plate.fakeGroupMap, true);
    }
}
