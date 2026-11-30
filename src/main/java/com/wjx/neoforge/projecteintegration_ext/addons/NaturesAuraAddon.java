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

import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import de.ellpeck.naturesaura.items.ModItems;
import de.ellpeck.naturesaura.recipes.AltarRecipe;
import de.ellpeck.naturesaura.recipes.ModRecipes;
import de.ellpeck.naturesaura.recipes.OfferingRecipe;
import de.ellpeck.naturesaura.recipes.TreeRitualRecipe;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NaturesAuraAddon {
    public static final String MODID = "naturesaura";

    public static String NAME(String name) {
        return "NaturesAura" + name + "Mapper";
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class NAAltarMapper extends ARecipeTypeMapper<AltarRecipe> {
        private static final ResourceLocation INFUSED_STONE_RECIPE = new ResourceLocation(MODID, "altar/infused_stone");

        @Override
        public String getName() {
            return NAME("Altar");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipes.ALTAR_TYPE;
        }

        @Override
        public NSSOutput getOutput(AltarRecipe recipe) {
            if (recipe.getId().equals(INFUSED_STONE_RECIPE) && recipe.output.is(ModBlocks.INFUSED_STONE.asItem())) {
                // The default stone price includes the aura infusion.
                return NSSOutput.EMPTY;
            }
            return super.getOutput(recipe);
        }

        @Override
        protected List<Ingredient> getIngredients(AltarRecipe recipe) {
            return Collections.singletonList(recipe.input);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class NAOfferingMapper extends ARecipeTypeMapper<OfferingRecipe> {

        @Override
        public String getName() {
            return NAME("Offering");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipes.OFFERING_TYPE;
        }

        @Override
        protected List<Ingredient> getIngredients(OfferingRecipe recipe) {
            return Collections.singletonList(recipe.input); // We skip the catalyst even though it does get used
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class NATreeRitualMapper extends ARecipeTypeMapper<TreeRitualRecipe> {
        @Override
        public String getName() {
            return NAME("TreeRitual");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipes.TREE_RITUAL_TYPE;
        }

        @Override
        protected List<Ingredient> getIngredients(TreeRitualRecipe recipe) {
            ArrayList<Ingredient> ingredients = new ArrayList<>(recipe.ingredients.length + 17);
            ingredients.add(recipe.saplingType);
            ingredients.addAll(List.of(recipe.ingredients));
            ingredients.addAll(Collections.nCopies(16, Ingredient.of(ModBlocks.GOLD_POWDER)));
            return ingredients;
        }
    }

    @ConversionProvider(MODID)
    public static class NAConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("Default conversions for Natures Aura")
                    .before(ModItems.GOLD_LEAF, 2)
                    .before(ModBlocks.END_FLOWER, 32)
                    .before(ModItems.BIRTH_SPIRIT, 8)
                    .before(ModBlocks.AURA_BLOOM, 4)
                    .before(ModBlocks.AURA_CACTUS, 8)
                    .before(ModBlocks.AURA_MUSHROOM, 16)
                    .before(ModBlocks.CRIMSON_AURA_MUSHROOM, 8)
                    .before(ModBlocks.WARPED_AURA_MUSHROOM, 8)
                    .before(ModBlocks.NETHER_GRASS, 2)
                    .before(ModBlocks.NETHER_WART_MUSHROOM, 64)
                    .before(ModBlocks.INFUSED_STONE, 2)
                    .conversion(ModItems.VACUUM_BOTTLE).ingredient(ModItems.BOTTLE_TWO_THE_REBOTTLING).end()
                    .conversion(ModItems.AURA_BOTTLE).ingredient(ModItems.BOTTLE_TWO_THE_REBOTTLING).end();

            for (String dimension : List.of("overworld", "nether", "end")) {
                CompoundTag bottleTag = new CompoundTag();
                bottleTag.putString("stored_type", MODID + ":" + dimension);
                builder.conversion(NSSItem.createItem(ModItems.AURA_BOTTLE, bottleTag), 1)
                        .ingredient(ModItems.BOTTLE_TWO_THE_REBOTTLING).end();
            }
        }
    }
}
