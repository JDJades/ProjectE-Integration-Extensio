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

import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import me.desht.pneumaticcraft.api.crafting.ingredient.FluidIngredient;
import me.desht.pneumaticcraft.api.crafting.recipe.*;
import me.desht.pneumaticcraft.common.core.ModRecipeTypes;
import me.desht.pneumaticcraft.common.recipes.amadron.AmadronOffer;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fluids.FluidStack;

import java.util.*;

public class PneumaticCraftAddon {
    // TODO: PneumaticCraft implements a special FluidIngredient.
    // TODO: I noticed this way too late. Need to inspect the other recipes.
    public static final String MODID = "pneumaticcraft";

    static String NAME(String name) {
        return "PneumaticCraft" + name + "Mapper";
    }

    public static abstract class PCRMapper<R extends PneumaticCraftRecipe> extends ARecipeTypeMapper<R> {
        @Override
        protected boolean convertIngredient(Ingredient ingredient, IngredientMap<NormalizedSimpleStack> ingredientMap, List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap) {
            if (ingredient instanceof FluidIngredient) {
                return convertFluidIngredient((FluidIngredient) ingredient, ingredientMap, fakeGroupMap);
            } else {
                return super.convertIngredient(ingredient, ingredientMap, fakeGroupMap);
            }
        }

        protected boolean convertFluidIngredient(FluidIngredient ingredient, IngredientMap<NormalizedSimpleStack> ingredientMap, List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap) {
            return convertFluidIngredient(ingredient.getAmount(), ingredient.getFluidStacks(), ingredientMap, fakeGroupMap);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRAmadronOfferMapper extends ARecipeTypeMapper<AmadronOffer> {
        @Override
        public String getName() {
            return NAME("AmadronOffer");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.AMADRON.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRAssemblyMapper extends ARecipeTypeMapper<AssemblyRecipe> {
        @Override
        public String getName() {
            return NAME("Assembly");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.ASSEMBLY_DRILL.get() ||
                    recipeType == ModRecipeTypes.ASSEMBLY_LASER.get() ||
                    recipeType == ModRecipeTypes.ASSEMBLY_DRILL_LASER.get();
        }

        @Override
        public NSSInput getInput(AssemblyRecipe recipe) {
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            convertIngredient(recipe.getInputAmount(), recipe.getInput(), ingredientMap, fakeGroupMap);
            return new NSSInput(ingredientMap, fakeGroupMap, true);
        }

        @Override
        public NSSOutput getOutput(AssemblyRecipe recipe) {
            return new NSSOutput(recipe.getOutput());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRExplosionCraftingMapper extends ARecipeTypeMapper<ExplosionCraftingRecipe> {
        @Override
        public String getName() {
            return NAME("ExplosionCrafting");
        }

        @Override
        public String getDescription() {
            return super.getDescription() + " NOTE: Disabled by default because this mapper ignore loss rate.";
        }

        @Override
        public boolean isAvailable() {
            return false;
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.EXPLOSION_CRAFTING.get();
        }

        @Override
        protected List<Ingredient> getIngredients(ExplosionCraftingRecipe recipe) {
            return Collections.singletonList(recipe.getInput());
        }

        @Override
        public NSSOutput getOutput(ExplosionCraftingRecipe recipe) {
            return mapOutputs(recipe.getOutputs().toArray());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRHeatFrameCoolingMapper extends PCRMapper<HeatFrameCoolingRecipe> {
        @Override
        public String getName() {
            return NAME("HeatFrameCooling");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.HEAT_FRAME_COOLING.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRPressureChamberMapper extends ARecipeTypeMapper<PressureChamberRecipe> {
        @Override
        public String getName() {
            return NAME("PressureChamber");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.PRESSURE_CHAMBER.get();
        }

        @Override
        protected List<Ingredient> getIngredients(PressureChamberRecipe recipe) {
            return recipe.getInputsForDisplay();
        }

        @Override
        public NSSOutput getOutput(PressureChamberRecipe recipe) {
            return mapOutputs(recipe.getResultsForDisplay().toArray());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRRefineryMapper extends PCRMapper<RefineryRecipe> {
        @Override
        public String getName() {
            return NAME("Refinery");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.REFINERY.get();
        }

        @Override
        public NSSOutput getOutput(RefineryRecipe recipe) {
            return mapOutputs(recipe.getOutputs().toArray());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class PCRThermoPlantMapper extends PCRMapper<ThermoPlantRecipe> {
        @Override
        public String getName() {
            return NAME("ThermopneumaticProcessingPlant");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.THERMO_PLANT.get();
        }

        @Override
        public NSSOutput getOutput(ThermoPlantRecipe recipe) {
            ItemStack outputItem = recipe.getOutputItem();
            FluidStack outputFluid = recipe.getOutputFluid();
            boolean itemEmpty = outputItem == null || outputItem.isEmpty();
            boolean fluidEmpty = outputFluid == null || outputFluid.isEmpty();
            if (itemEmpty && fluidEmpty) return NSSOutput.EMPTY;

            if (!itemEmpty && fluidEmpty) {
                return new NSSOutput(outputItem);
            } else if (itemEmpty/* && !fluidEmpty*/) {
                return new NSSOutput(outputFluid);
            } else {
                return mapOutputs(outputItem, outputFluid);
            }
        }

        @Override
        protected List<Ingredient> getIngredients(ThermoPlantRecipe recipe) {
            List<Ingredient> inputs = new ArrayList<>();

            if (!(recipe.getInputItem() == null || recipe.getInputItem().isEmpty())) {
                inputs.add(recipe.getInputItem());
            }

            FluidIngredient fluidInput = recipe.getInputFluid();
            if (fluidInput != null && (fluidInput.getAmount() != 0 || !fluidInput.isEmpty())) {
                inputs.add(fluidInput);
            }

            return inputs;
        }
    }

    //FLUID_MIXER
}
