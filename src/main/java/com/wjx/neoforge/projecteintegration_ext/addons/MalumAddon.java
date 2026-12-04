package com.wjx.neoforge.projecteintegration_ext.addons;

import com.sammy.malum.common.recipe.AbstractMalumRecipe;
import com.sammy.malum.common.recipe.FavorOfTheVoidRecipe;
import com.sammy.malum.common.recipe.RunicWorkbenchRecipe;
import com.sammy.malum.common.recipe.SpiritInfusionRecipe;
import com.sammy.malum.common.recipe.SpiritTransmutationRecipe;
import com.sammy.malum.registry.common.item.ItemRegistry;
import com.sammy.malum.registry.common.recipe.RecipeTypeRegistry;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;
import team.lodestar.lodestone.systems.recipe.IngredientWithCount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RecipeTypeMapper(requiredMods = MalumAddon.MOD_ID)
public final class MalumAddon extends ARecipeTypeMapper<AbstractMalumRecipe> {
    static final String MOD_ID = "malum";

    @Override
    public String getName() {
        return "MalumRecipeMapper";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == RecipeTypeRegistry.SPIRIT_INFUSION.get()
                || recipeType == RecipeTypeRegistry.RUNEWORKING.get()
                || recipeType == RecipeTypeRegistry.SPIRIT_TRANSMUTATION.get()
                || recipeType == RecipeTypeRegistry.VOID_FAVOR.get();
    }

    @Override
    public NSSOutput getOutput(AbstractMalumRecipe recipe) {
        ItemStack output;
        if (recipe instanceof SpiritInfusionRecipe infusion) {
            output = infusion.output;
        } else if (recipe instanceof RunicWorkbenchRecipe runeworking) {
            output = runeworking.output;
        } else if (recipe instanceof SpiritTransmutationRecipe transmutation) {
            output = transmutation.output;
        } else if (recipe instanceof FavorOfTheVoidRecipe favor) {
            output = favor.output;
        } else {
            return null;
        }

        // Keep vanilla values, and account for the four gunk dropped by Blighted Soil in survival.json.
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(output.getItem());
        if (output.isEmpty() || itemId == null || !MOD_ID.equals(itemId.getNamespace())
                || output.is(ItemRegistry.RAW_SOULSTONE.get()) || output.is(ItemRegistry.BLIGHTED_SOIL.get())) {
            return null;
        }
        NSSItem item = NSSItem.createItem(output);
        return item.hasNBT() ? null : new NSSOutput(output.getCount(), item);
    }

    @Override
    public NSSInput getInput(AbstractMalumRecipe recipe) {
        List<IngredientWithCount> ingredients = new ArrayList<>();
        if (recipe instanceof SpiritInfusionRecipe infusion) {
            Ingredient primary = getInfusionInput(infusion);
            if (primary.isEmpty()) {
                return null;
            }
            ingredients.add(new IngredientWithCount(primary, infusion.input.count));
            ingredients.addAll(infusion.extraItems);
            infusion.spirits.forEach(spirit ->
                    ingredients.add(new IngredientWithCount(Ingredient.of(spirit.getItem()), spirit.count)));
        } else if (recipe instanceof RunicWorkbenchRecipe runeworking) {
            ingredients.add(runeworking.primaryInput);
            ingredients.add(runeworking.secondaryInput);
        } else if (recipe instanceof SpiritTransmutationRecipe transmutation) {
            ingredients.add(new IngredientWithCount(transmutation.ingredient, 1));
        } else if (recipe instanceof FavorOfTheVoidRecipe favor) {
            ingredients.add(new IngredientWithCount(favor.input, 1));
        }

        List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroups = new ArrayList<>();
        IngredientMap<NormalizedSimpleStack> input = new IngredientMap<>();
        for (IngredientWithCount ingredient : ingredients) {
            if (!convertIngredient(ingredient.count, ingredient.ingredient, input, fakeGroups)) {
                return new NSSInput(input, fakeGroups, false);
            }
        }
        return new NSSInput(input, fakeGroups, !ingredients.isEmpty());
    }

    private static Ingredient getInfusionInput(SpiritInfusionRecipe recipe) {
        if (!recipe.useNbtFromInput) {
            return recipe.input.ingredient;
        }

        // Malum enables tag copying by default, even for materials such as stone and logs.
        return Ingredient.of(Arrays.stream(recipe.input.ingredient.getItems())
                .filter(stack -> !stack.isEmpty() && !NSSItem.createItem(stack).hasNBT())
                .filter(stack -> {
                    if (!stack.hasTag()) {
                        return true;
                    }
                    ItemStack output = recipe.output.copy();
                    output.setTag(stack.getTag().copy());
                    return !NSSItem.createItem(output).hasNBT();
                }));
    }
}
