package com.wjx.neoforge.projecteintegration_ext.addons;

import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.ribs.vintagedelight.recipe.FermentingRecipe;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RecipeTypeMapper(requiredMods = "vintagedelight", priority = 1)
public final class VintageDelightAddon extends ARecipeTypeMapper<FermentingRecipe> {
    // The public container accessor returns only the first matching stack, including for tags.
    private static final Field CONTAINER = findContainerField();

    private static Field findContainerField() {
        try {
            Field field = ObfuscationReflectionHelper.findField(FermentingRecipe.class, "containerIngredient");
            if (field.getType() == Ingredient.class) {
                return field;
            }
        } catch (ObfuscationReflectionHelper.UnableToFindFieldException ignored) {
            // Older and newer releases may expose the recipe container differently.
        }
        PEIntegration.LOGGER.warn("Vintage Delight fermentation container ingredient is unavailable. Recipes with containers will be skipped.");
        return null;
    }

    @Override
    public String getName() {
        return "VintageDelightFermentingMapper";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == FermentingRecipe.Type.INSTANCE;
    }

    @Override
    protected List<Ingredient> getIngredients(FermentingRecipe recipe) {
        if (CONTAINER == null) {
            return recipe.getContainerItemStack().isEmpty() ? super.getIngredients(recipe) : List.of();
        }

        Ingredient container;
        try {
            container = (Ingredient) CONTAINER.get(recipe);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not read the fermenting recipe's container ingredient", e);
        }
        if (container.isEmpty()) {
            return super.getIngredients(recipe);
        }

        List<Ingredient> ingredients = new ArrayList<>(super.getIngredients(recipe));
        ingredients.add(container);
        return ingredients;
    }

    @Override
    protected boolean convertIngredient(Ingredient ingredient, IngredientMap<NormalizedSimpleStack> ingredients,
                                        List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> groups) {
        // The fermenting jar consumes one item per slot and has an explicit secondary output for returns.
        NormalizedSimpleStack[] matching = Arrays.stream(ingredient.getItems())
                .filter(stack -> !stack.isEmpty())
                .map(NSSItem::createItem)
                .distinct()
                .toArray(NormalizedSimpleStack[]::new);
        if (matching.length == 0) {
            return false;
        }
        if (matching.length == 1) {
            ingredients.addIngredient(matching[0], 1);
        } else {
            Tuple<NormalizedSimpleStack, Boolean> group = getFakeGroup(matching);
            ingredients.addIngredient(group.getA(), 1);
            if (group.getB()) {
                for (NormalizedSimpleStack match : matching) {
                    mapper.addConversion(1, group.getA(), Map.of(match, 1));
                }
            }
        }
        return true;
    }

    @Override
    public NSSOutput getOutput(FermentingRecipe recipe) {
        ItemStack primary = recipe.getResultItem(registryAccess);
        ItemStack secondary = recipe.getSecondaryResultItem();
        if (primary.hasTag() || secondary.hasTag() || (!isVintageItem(primary) && !isVintageItem(secondary))) {
            return NSSOutput.EMPTY;
        }
        if (secondary.isEmpty()) {
            return new NSSOutput(primary);
        }
        if (primary.isEmpty()) {
            return new NSSOutput(secondary);
        }
        if (ItemStack.isSameItem(primary, secondary)) {
            return new NSSOutput(primary.copyWithCount(primary.getCount() + secondary.getCount()));
        }
        return mapOutputs(primary, secondary);
    }

    private static boolean isVintageItem(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("vintagedelight");
    }
}
