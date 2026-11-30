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

import com.buuz135.industrial.item.addon.RangeAddonItem;
import com.buuz135.industrial.item.infinity.ItemInfinity;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.recipe.CrusherRecipe;
import com.buuz135.industrial.recipe.DissolutionChamberRecipe;
import com.buuz135.industrial.recipe.StoneWorkGenerateRecipe;
import com.hrznstudio.titanium.item.AugmentWrapper;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class IndustrialForegoingAddon {
    public static final String MODID = "industrialforegoing";
    public static final RecipeType<CrusherRecipe> crusherRecipeType = (RecipeType<CrusherRecipe>) ModuleCore.CRUSHER_TYPE.get();
    public static final RecipeType<DissolutionChamberRecipe> dissolutionChamberRecipeType = (RecipeType<DissolutionChamberRecipe>) ModuleCore.DISSOLUTION_TYPE.get();
    public static final RecipeType<StoneWorkGenerateRecipe> stoneworkGenerateRecipeType = (RecipeType<StoneWorkGenerateRecipe>) ModuleCore.STONEWORK_GENERATE_TYPE.get();

    public static String NAME(String name) {
        return "IndustrialForegoing" + name + "Mapper";
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class IFCrusherMapper extends ARecipeTypeMapper<CrusherRecipe> {
        @Override
        public String getName() {
            return NAME("Crusher");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == crusherRecipeType;
        }

        @Override
        public NSSOutput getOutput(CrusherRecipe recipe) {
            return mapOutput((Object[]) recipe.output.getItems());
        }

        @Override
        protected List<Ingredient> getIngredients(CrusherRecipe recipe) {
            return Collections.singletonList(recipe.input);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class IFDissolutionChamberMapper extends ARecipeTypeMapper<DissolutionChamberRecipe> {
        @Override
        public String getName() {
            return NAME("DissolutionChamber");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == dissolutionChamberRecipeType;
        }

        @Override
        public NSSOutput getOutput(DissolutionChamberRecipe recipe) {
            if (!recipe.output.isEmpty() && (recipe.outputFluid == null || recipe.outputFluid.isEmpty())) {
                if (recipe.output.getItem() instanceof ItemInfinity && recipe.output.hasTag()) {
                    // Keep the factory's empty tool and let ProjectE fall back to its base price for other states.
                    return mapOutput(recipe.output, new ItemStack(recipe.output.getItem(), recipe.output.getCount()));
                }
                return super.getOutput(recipe);
            }
            return mapOutputs(recipe.output, recipe.outputFluid);
        }

        @Override
        public NSSInput getInput(DissolutionChamberRecipe recipe) {
            NSSInput input = super.getInput(recipe);
            if (recipe.inputFluid == null || recipe.inputFluid.isEmpty()) {
                return input;
            }
            if (input == null) {
                return NSSInput.createFluid(recipe.inputFluid);
            }
            if (input.successful) {
                addIngredient(input.ingredientMap, recipe.inputFluid);
            }
            return input;
        }

        @Override
        protected List<Ingredient> getIngredients(DissolutionChamberRecipe recipe) {
            ArrayList<Ingredient> list = new ArrayList<>(recipe.input.length);
            for (Ingredient.Value input : recipe.input) {
                if (recipe.output.getItem() instanceof ItemInfinity && input instanceof Ingredient.ItemValue
                        && input.getItems().size() == 1) {
                    ItemStack stack = input.getItems().iterator().next();
                    if (stack.is(ModuleCore.RANGE_ADDONS[11].get()) && !stack.hasTag()) {
                        // Infinity recipes name the item, while the chamber produces the tagged augment.
                        ItemStack rangeAddon = stack.copy();
                        AugmentWrapper.setType(rangeAddon, RangeAddonItem.RANGE, 11);
                        list.add(Ingredient.of(rangeAddon));
                        continue;
                    }
                }
                list.add(Ingredient.of(input.getItems().stream()));
            }
            return list;
        }
    }

    // OTHERS IN BETWEEN

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class IFStoneWorkGenerateMapper extends ARecipeTypeMapper<StoneWorkGenerateRecipe> {
        @Override
        public String getName() {
            return NAME("StoneWorksGenerate");
        }

        @Override
        public String getDescription() {
            return super.getDescription() + " NOTE: Disabled by default.";
        }

        @Override
        public boolean isAvailable() {
            return false;
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == stoneworkGenerateRecipeType;
        }

        @Override
        public NSSOutput getOutput(StoneWorkGenerateRecipe recipe) {
            ItemStack output = recipe.output.copy();
            if (output.isEmpty()) return null;
            return new NSSOutput(output);
        }

        @Override
        public NSSInput getInput(StoneWorkGenerateRecipe recipe) {
            int lavaRequired = recipe.lavaConsume;
            int waterRequired = recipe.waterConsume;
            if (lavaRequired == 0 && waterRequired == 0) {
                return null;
            }

            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();

            if (lavaRequired > 0)
                ingredientMap.addIngredient(NSSFluid.createFluid(Fluids.LAVA), lavaRequired);

            if (waterRequired > 0)
                ingredientMap.addIngredient(NSSFluid.createFluid(Fluids.WATER), waterRequired);

            return new NSSInput(ingredientMap, true);
        }
    }

    @ConversionProvider(MODID)
    public static class IFConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("Sets default conversions for Industrial Foregoing")
                    .before(ModuleCore.SEWAGE.getSourceFluid().get(), 1)
                    .before(ModuleCore.TINY_DRY_RUBBER.get(), 1)
                    .conversion(ModuleCore.LATEX.getSourceFluid().get(), 1600).ingredient(ItemTags.LOGS).end()
                    .conversion(ModuleCore.FERTILIZER.get()).ingredient(ModuleCore.SEWAGE.getSourceFluid().get(), 1000).end();

            // A full-health pig yields 200 mB in the factory or two raw porkchops on average when killed normally.
            builder.conversion(ModuleCore.PINK_SLIME.getSourceFluid().get(), 200).ingredient(Items.PORKCHOP, 2).end();
            // A Wither can be drilled repeatedly, so spread its Nether Star's value across four buckets.
            builder.conversion(ModuleCore.ETHER.getSourceFluid().get(), 4000).ingredient(Items.NETHER_STAR).end();
            //.conversion(ModuleCore.TINY_DRY_RUBBER).ingredient(Fluids.WATER, 500).ingredient(ModuleCore.LATEX.getSourceFluid(), 100).end();
        }
    }
}
