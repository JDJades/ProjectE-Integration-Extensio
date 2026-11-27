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

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

// TODO: Can you see this below, maybe not gut.
public class CreateAddon {
    public static final String MODID = "create";

    static String NAME(String name) {
        return "Create" + name + "Mapper";
    }

    private abstract static class CreateProcessingRecipeMapper<R extends ProcessingRecipe<?>> extends ARecipeTypeMapper<R> {
        @Override
        public NSSInput getInput(R recipe) {
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            NonNullList<FluidIngredient> fluidIngredients = recipe.getFluidIngredients();
            if (ingredients.isEmpty() && fluidIngredients.isEmpty()) {
                PEIntegration.debugLog("Recipe ({}) contains no inputs: (Ingredients: {}; Fluids: {})", recipeID, ingredients, fluidIngredients);
                return null;
            }

            // A 'Map' of NormalizedSimpleStack and List<IngredientMap>
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();

            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ingredient = ingredients.get(i);
                if (recipe instanceof ItemApplicationRecipe iaRecipe && iaRecipe.shouldKeepHeldItem() && i == 1)
                    continue; // Skip ItemApplicationRecipe's held item if it is not consumed.
                if (!convertIngredient(ingredient, ingredientMap, fakeGroupMap)) {
                    return new NSSInput(ingredientMap, fakeGroupMap, false);
                }
            }

            for (FluidIngredient fluidIngredient : fluidIngredients) {
                if (!convertFluidIngredient(fluidIngredient.getRequiredAmount(), fluidIngredient.getMatchingFluidStacks(), ingredientMap, fakeGroupMap)) {
                    return new NSSInput(ingredientMap, fakeGroupMap, false);
                }
            }

            return new NSSInput(ingredientMap, fakeGroupMap, true);
        }

        @Override
        public NSSOutput getOutput(R recipe) {
            List<Object> outputs = new ArrayList<>();
            List<ItemStack> results = recipe.getRollableResults().stream().filter(pO -> pO.getChance() >= 1.0f).map(ProcessingOutput::getStack).toList();
            outputs.addAll(results);
            outputs.addAll(recipe.getFluidResults());

            if (outputs.size() == 0) return NSSOutput.EMPTY;
            return mapOutputs(outputs.toArray());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateBasinMapper extends CreateProcessingRecipeMapper<BasinRecipe> {

        @Override
        public String getName() {
            return NAME("BASIN");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.BASIN.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateCompactingMapper extends CreateProcessingRecipeMapper<CompactingRecipe> {
        @Override
        public String getName() {
            return NAME("Compacting");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.COMPACTING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateCrushingMapper extends CreateProcessingRecipeMapper<CrushingRecipe> {
        @Override
        public String getName() {
            return NAME("Crushing");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.CRUSHING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateCuttingMapper extends CreateProcessingRecipeMapper<CuttingRecipe> {
        @Override
        public String getName() {
            return NAME("Cutting");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.CUTTING.getType();
        }
    }

    // TODO: BELOW
    //@RecipeTypeMapper(requiredMods = MODID, priority = 1)
    //public static class CreateConversionMapper extends CreateProcessingRecipeMapper<ConversionRecipe> {
    //    @Override
    //    public String getName() {
    //        return NAME("Conversion");
    //    }
    //
    //    @Override
    //    public String getDescription() {
    //        return DESC("Conversion");
    //    }
    //
    //    @Override
    //    public boolean canHandle(RecipeType<?>recipeType) {
    //        returnrecipeType == AllRecipeTypes.CONVERSION.getType();
    //    }
    //}

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateFillingMapper extends CreateProcessingRecipeMapper<FillingRecipe> {
        @Override
        public String getName() {
            return NAME("Filling");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.FILLING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateHauntingMapper extends CreateProcessingRecipeMapper<HauntingRecipe> {
        @Override
        public String getName() {
            return NAME("Haunting");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.HAUNTING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateMillingMapper extends CreateProcessingRecipeMapper<MillingRecipe> {
        @Override
        public String getName() {
            return NAME("Milling");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.MILLING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateMixingMapper extends CreateProcessingRecipeMapper<MixingRecipe> {
        @Override
        public String getName() {
            return NAME("CUTTING");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.MIXING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreatePressingMapper extends CreateProcessingRecipeMapper<PressingRecipe> {
        @Override
        public String getName() {
            return NAME("Pressing");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.PRESSING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateSplashingMapper extends CreateProcessingRecipeMapper<SplashingRecipe> {
        @Override
        public String getName() {
            return NAME("Splashing");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.SPLASHING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateDeployerApplicationMapper extends CreateProcessingRecipeMapper<DeployerApplicationRecipe> {
        @Override
        public String getName() {
            return NAME("DeployerApplication");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.DEPLOYING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateMechanicalCraftingMapper extends ARecipeTypeMapper<MechanicalCraftingRecipe> {
        @Override
        public String getName() {
            return NAME("MechanicalCrafting");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.MECHANICAL_CRAFTING.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateItemApplicationMapper extends CreateProcessingRecipeMapper<ItemApplicationRecipe> {
        @Override
        public String getName() {
            return NAME("ItemApplication");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.ITEM_APPLICATION.getType();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateSequencedAssemblyMapper extends ARecipeTypeMapper<SequencedAssemblyRecipe> {
        @Override
        public String getName() {
            return NAME("SequencedAssembly");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.SEQUENCED_ASSEMBLY.getType();
        }

        @Override
        public NSSInput getInput(SequencedAssemblyRecipe recipe) {
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            int loops = recipe.getLoops();
            if (loops <= 0 || !convertIngredient(recipe.getIngredient(), ingredientMap, fakeGroupMap)) {
                return new NSSInput(ingredientMap, fakeGroupMap, false);
            }

            IngredientMap<NormalizedSimpleStack> perLoop = new IngredientMap<>();
            for (SequencedRecipe<?> step : recipe.getSequence()) {
                ProcessingRecipe<?> processing = step.getRecipe();
                List<Ingredient> ingredients = processing.getIngredients();
                // The first input is the workpiece, already accounted for by the starting ingredient.
                for (int i = 1; i < ingredients.size(); i++) {
                    if (i == 1 && processing instanceof ItemApplicationRecipe application && usesReusableHeldItem(application)) {
                        continue;
                    }
                    if (!convertIngredient(ingredients.get(i), perLoop, fakeGroupMap)) {
                        return new NSSInput(ingredientMap, fakeGroupMap, false);
                    }
                }
                for (FluidIngredient fluid : processing.getFluidIngredients()) {
                    if (!convertFluidIngredient(fluid.getRequiredAmount(), fluid.getMatchingFluidStacks(), perLoop, fakeGroupMap)) {
                        return new NSSInput(ingredientMap, fakeGroupMap, false);
                    }
                }
            }
            perLoop.getMap().forEach((stack, amount) -> ingredientMap.addIngredient(stack, Math.multiplyExact(amount, loops)));
            return new NSSInput(ingredientMap, fakeGroupMap, true);
        }

        private boolean usesReusableHeldItem(ItemApplicationRecipe recipe) {
            // A deployer damages tools instead of consuming one tool per step.
            return recipe.shouldKeepHeldItem()
                    || Arrays.stream(recipe.getRequiredHeldItem().getItems()).anyMatch(ItemStack::isDamageableItem);
        }

        @Override
        public boolean convertRecipe(SequencedAssemblyRecipe recipe) {
            // Create chooses one result from a weighted pool, rather than rolling each result independently.
            BigDecimal totalWeight = BigDecimal.ZERO;
            Map<NormalizedSimpleStack, BigDecimal> yields = new LinkedHashMap<>();
            for (ProcessingOutput result : recipe.resultPool) {
                float chance = result.getChance();
                if (!Float.isFinite(chance) || chance < 0) return false;
                BigDecimal weight = new BigDecimal(Float.toString(chance));
                totalWeight = totalWeight.add(weight);
                ItemStack stack = result.getStack();
                if (chance > 0 && !stack.isEmpty()) {
                    NSSOutput output = new NSSOutput(stack);
                    yields.merge(output.nss, weight.multiply(BigDecimal.valueOf(output.amount)), BigDecimal::add);
                }
            }
            if (totalWeight.signum() <= 0 || yields.isEmpty()) return false;

            NSSInput input = getInput(recipe);
            if (input == null || !input.successful) {
                return addConversionsAndReturn(input != null ? input.fakeGroupMap : null, true);
            }
            boolean mapped = false;
            for (Map.Entry<NormalizedSimpleStack, BigDecimal> yield : yields.entrySet()) {
                // Expected output per run is weighted item count / total pool weight.
                BigDecimal weightedYield = yield.getValue();
                int scale = Math.max(totalWeight.scale(), weightedYield.scale());
                BigInteger cost = totalWeight.movePointRight(scale).toBigIntegerExact();
                BigInteger amount = weightedYield.movePointRight(scale).toBigIntegerExact();
                BigInteger gcd = cost.gcd(amount);
                cost = cost.divide(gcd);
                amount = amount.divide(gcd);
                try {
                    int outputAmount = amount.intValueExact();
                    int inputMultiplier = cost.intValueExact();
                    Map<NormalizedSimpleStack, Integer> scaledInputs = new HashMap<>();
                    for (Map.Entry<NormalizedSimpleStack, Integer> ingredient : input.getMap().entrySet()) {
                        scaledInputs.put(ingredient.getKey(), Math.multiplyExact(ingredient.getValue(), inputMultiplier));
                    }
                    mapper.addConversion(outputAmount, yield.getKey(), scaledInputs);
                    mapped = true;
                } catch (ArithmeticException ignored) {
                    PEIntegration.debugLog("Recipe ({}) weighted output exceeds mapping limits: {}", recipeID, yield.getKey());
                }
            }
            return addConversionsAndReturn(input.fakeGroupMap, mapped);
        }

        @Override
        public NSSOutput getOutput(SequencedAssemblyRecipe recipe) {
            ItemStack output = recipe.getResultItem(registryAccess);
            return output.isEmpty() ? null : new NSSOutput(output);
        }

    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class CreateSandPaperPolishingMapper extends CreateProcessingRecipeMapper<SandPaperPolishingRecipe> {
        @Override
        public String getName() {
            return NAME("SandpaperPolishing");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == AllRecipeTypes.SANDPAPER_POLISHING.getType();
        }
    }
}
