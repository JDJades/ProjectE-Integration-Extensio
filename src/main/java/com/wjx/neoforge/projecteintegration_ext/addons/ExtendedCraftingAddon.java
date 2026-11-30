/*
 * Copyright (c) 2019-2022 TagnumElite
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.wjx.neoforge.projecteintegration_ext.addons;

import com.blakebr0.extendedcrafting.api.crafting.ICompressorRecipe;
import com.blakebr0.extendedcrafting.api.crafting.IFluxCrafterRecipe;
import com.blakebr0.extendedcrafting.config.ModConfigs;
import com.blakebr0.extendedcrafting.init.ModRecipeTypes;
import com.wjx.neoforge.projecteintegration_ext.api.Utils;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSFake;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import moze_intel.projecte.emc.mappers.recipe.BaseRecipeTypeMapper;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExtendedCraftingAddon {
    public static final String MODID = "extendedcrafting";

    public static String NAME(String name) {
        return "ExtendedCrafting" + name + "Mapper";
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class ECCompressorMapper extends ARecipeTypeMapper<ICompressorRecipe> {
        @Override
        public String getName() {
            return NAME("Compressor");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.COMPRESSOR.get() && ModConfigs.ENABLE_COMPRESSOR.get();
        }

        @Override
        public NSSInput getInput(ICompressorRecipe recipe) {
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            convertIngredient(recipe.getInputCount(), recipe.getIngredients().get(0), ingredientMap, fakeGroupMap);
            return new NSSInput(ingredientMap, fakeGroupMap, true);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class ECEnderCrafterMapper extends BaseRecipeTypeMapper {
        @Override
        public String getName() {
            return NAME("EnderCrafter");
        }

        @Override
        public String getDescription() {
            return "Maps extended crafting Ender Crafter recipes";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.ENDER_CRAFTER.get() && ModConfigs.ENABLE_ENDER_CRAFTER.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class ECFluxCrafterMapper extends ARecipeTypeMapper<IFluxCrafterRecipe> {
        @Override
        public String getName() {
            return NAME("FluxCrafter");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.FLUX_CRAFTER.get() && ModConfigs.ENABLE_FLUX_CRAFTER.get();
        }

        @Override
        public NSSInput getInput(IFluxCrafterRecipe recipe) {
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            List<Ingredient> ingredients = recipe.getIngredients();
            for (int slot = 0; slot < ingredients.size(); slot++) {
                Ingredient ingredient = ingredients.get(slot);
                if (ingredient == Ingredient.EMPTY) {
                    continue;
                }

                ItemStack[] matches = Utils.getMatchingStacks(ingredient, recipeID.toString());
                if (matches == null) {
                    return null;
                }
                List<NSSItem> options = Arrays.stream(matches)
                        .filter(stack -> !stack.isEmpty())
                        .map(NSSItem::createItem)
                        .distinct()
                        .toList();
                if (options.isEmpty()) {
                    return null;
                }
                if (options.size() == 1) {
                    ingredientMap.addIngredient(options.get(0), 1);
                    continue;
                }

                // The Flux Crafter consumes whole inputs, so these alternatives need their own EMC group.
                NormalizedSimpleStack group = NSSFake.create(MODID + "_flux_" + recipeID + "_" + slot);
                List<IngredientMap<NormalizedSimpleStack>> optionMaps = new ArrayList<>();
                for (NSSItem option : options) {
                    IngredientMap<NormalizedSimpleStack> optionMap = new IngredientMap<>();
                    optionMap.addIngredient(option, 1);
                    optionMaps.add(optionMap);
                }
                ingredientMap.addIngredient(group, 1);
                fakeGroupMap.add(new Tuple<>(group, optionMaps));
            }
            return new NSSInput(ingredientMap, fakeGroupMap, !ingredientMap.getMap().isEmpty());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class ECTableMapper extends BaseRecipeTypeMapper {
        @Override
        public String getName() {
            return NAME("Table");
        }

        @Override
        public String getDescription() {
            return "Maps Extended Crafting Table recipes";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.TABLE.get() && ModConfigs.ENABLE_TABLES.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class ECCombinationMapper extends BaseRecipeTypeMapper {
        @Override
        public String getName() {
            return NAME("Combination");
        }

        @Override
        public String getDescription() {
            return "Maps Extended Crafting Combination recipes";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.COMBINATION.get() && ModConfigs.ENABLE_CRAFTING_CORE.get();
        }
    }
}
