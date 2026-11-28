/*
 * Copyright (c) 2019-2024 TagnumElite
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

import com.google.common.collect.ImmutableMap;
import com.wjx.neoforge.projecteintegration_ext.api.Utils;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vazkii.botania.api.recipe.*;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.crafting.BotaniaRecipeTypes;
import vazkii.botania.common.crafting.MarimorphosisRecipe;
import vazkii.botania.common.item.BotaniaItems;
import vazkii.botania.common.item.brew.BaseBrewItem;
import vazkii.botania.common.item.relic.DiceOfFateItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BotaniaAddon {
    public static final String MODID = "botania";

    private static final Map<Block, Block> METAMORPHIC_COBBLESTONE_DROPS = ImmutableMap.of(
            BotaniaBlocks.biomeStoneDesert, BotaniaBlocks.biomeCobblestoneDesert,
            BotaniaBlocks.biomeStoneForest, BotaniaBlocks.biomeCobblestoneForest,
            BotaniaBlocks.biomeStoneFungal, BotaniaBlocks.biomeCobblestoneFungal,
            BotaniaBlocks.biomeStoneMesa, BotaniaBlocks.biomeCobblestoneMesa,
            BotaniaBlocks.biomeStoneMountain, BotaniaBlocks.biomeCobblestoneMountain,
            BotaniaBlocks.biomeStonePlains, BotaniaBlocks.biomeCobblestonePlains,
            BotaniaBlocks.biomeStoneSwamp, BotaniaBlocks.biomeCobblestoneSwamp,
            BotaniaBlocks.biomeStoneTaiga, BotaniaBlocks.biomeCobblestoneTaiga);

    static String NAME(String name) {
        return "Botania" + name + "Mapper";
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BElvenTradeMapper extends ARecipeTypeMapper<ElvenTradeRecipe> {
        @Override
        public String getName() {
            return NAME("ElvenTrade");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.ELVEN_TRADE_TYPE;
        }

        @Override
        public NSSOutput getOutput(ElvenTradeRecipe recipe) {
            return mapOutputs(recipe.getOutputs().toArray());
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BManaInfusionMapper extends ARecipeTypeMapper<ManaInfusionRecipe> {
        @Override
        public String getName() {
            return NAME("ManaInfusion");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.MANA_INFUSION_TYPE;
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BBreweryMapper extends ARecipeTypeMapper<BotanicalBreweryRecipe> {
        @Override
        public String getName() {
            return NAME("Brewery");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.BREW_TYPE;
        }

        @Override
        public boolean convertRecipe(BotanicalBreweryRecipe recipe) {
            NSSInput reagents = getInput(recipe);
            if (reagents == null) {
                return false;
            }
            if (!reagents.successful) {
                return addConversionsAndReturn(reagents.fakeGroupMap, false);
            }

            boolean mapped = false;
            for (Item container : List.of(BotaniaItems.vial, BotaniaItems.flask)) {
                ItemStack output = recipe.getOutput(new ItemStack(container));
                if (output.isEmpty()) {
                    continue;
                }

                Map<NormalizedSimpleStack, Integer> ingredients = new HashMap<>(reagents.getMap());
                ingredients.merge(NSSItem.createItem(container), 1, Integer::sum);
                NSSItem brew = NSSItem.createItem(output);
                mapper.addConversion(output.getCount(), brew, ingredients);

                if (output.getItem() instanceof BaseBrewItem brewItem && brewItem.getSwigsLeft(output) == brewItem.getSwigs()) {
                    // Combining brews writes the dose count even when the resulting bottle is full.
                    ItemStack merged = output.copy();
                    brewItem.setSwigsLeft(merged, brewItem.getSwigs());
                    NSSItem mergedBrew = NSSItem.createItem(merged);
                    if (!mergedBrew.equals(brew)) {
                        mapper.addConversion(1, mergedBrew, Utils.getDummyMap(brew));
                    }
                }
                mapped = true;
            }
            return addConversionsAndReturn(reagents.fakeGroupMap, mapped);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BPetalMapper extends ARecipeTypeMapper<PetalApothecaryRecipe> {
        @Override
        public String getName() {
            return NAME("Petal");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.PETAL_TYPE;
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BPureDaisyMapper extends ARecipeTypeMapper<PureDaisyRecipe> {
        @Override
        public String getName() {
            return NAME("PureDaisy");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.PURE_DAISY_TYPE;
        }

        @Override
        public NSSOutput getOutput(PureDaisyRecipe recipe) {
            return new NSSOutput(recipe.getOutputState());
        }

        @Override
        public NSSInput getInput(PureDaisyRecipe recipe) {
            List<BlockState> matches = recipe.getInput().getDisplayed();
            IngredientMap<NormalizedSimpleStack> ingredientMap = new IngredientMap<>();
            List<Tuple<NormalizedSimpleStack, List<IngredientMap<NormalizedSimpleStack>>>> fakeGroupMap = new ArrayList<>();
            boolean res;
            if (matches == null) {
                return null;
            } else if (matches.size() == 1) {
                //Handle this ingredient as a direct representation of the stack it represents
                res = Utils.addBlockToIngredientMap(ingredientMap, matches.get(0).getBlock());
                return new NSSInput(ingredientMap, fakeGroupMap, res);
            } else if (matches.size() > 1) {
                Set<NormalizedSimpleStack> rawNSSMatches = new HashSet<>();
                List<Block> stacks = new ArrayList<>();

                for (BlockState match : matches) {
                    NormalizedSimpleStack nss = Utils.getNSSFromBlock(match.getBlock());
                    if (nss != null)
                        rawNSSMatches.add(nss);
                    stacks.add(match.getBlock());
                }

                int count = stacks.size();
                if (count == 1) {// I feel like this is unreachable code.... TODO: Unreachable Code?
                    res = Utils.addBlockToIngredientMap(ingredientMap, stacks.get(0).defaultBlockState().getBlock());
                    return new NSSInput(ingredientMap, fakeGroupMap, res);
                } else {
                    //Handle this ingredient as the representation of all the stacks it supports
                    Tuple<NormalizedSimpleStack, Boolean> group = fakeGroupManager.getOrCreateFakeGroup(rawNSSMatches);
                    NormalizedSimpleStack dummy = group.getA();
                    ingredientMap.addIngredient(dummy, 1);
                    if (group.getB()) {
                        //Only lookup the matching stacks for the group with conversion if we don't already have
                        // a group created for this dummy ingredient
                        // Note: We soft ignore cases where it fails/there are no matching group ingredients
                        // as then our fake ingredient will never actually have an emc value assigned with it
                        // so the recipe won't either
                        List<IngredientMap<NormalizedSimpleStack>> groupIngredientMaps = new ArrayList<>();
                        for (Block block : stacks) {
                            IngredientMap<NormalizedSimpleStack> groupIngredientMap = new IngredientMap<>();
                            if (!Utils.addBlockToIngredientMap(groupIngredientMap, block))
                                continue;
                            groupIngredientMaps.add(groupIngredientMap);
                        }
                        fakeGroupMap.add(new Tuple<>(dummy, groupIngredientMaps));
                    }
                }
            }
            return new NSSInput(ingredientMap, fakeGroupMap, true);
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BMarimorphosisMapper extends ARecipeTypeMapper<MarimorphosisRecipe> {
        @Override
        public String getName() {
            return NAME("Marimorphosis");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.MARIMORPHOSIS_TYPE;
        }

        @Override
        protected List<Ingredient> getIngredients(MarimorphosisRecipe recipe) {
            return List.of(Ingredient.of(recipe.getInput().getDisplayedStacks().stream()));
        }

        @Override
        public NSSOutput getOutput(MarimorphosisRecipe recipe) {
            int weight = recipe.getWeight();
            if (weight <= 0 && (long) weight + recipe.getWeightBonus() <= 0) {
                return NSSOutput.EMPTY;
            }

            // Biome weights select among the decorative stones, each of which replaces one input block.
            List<BlockState> outputs = recipe.getOutput().getDisplayed();
            if (outputs.size() != 1 || !METAMORPHIC_COBBLESTONE_DROPS.containsKey(outputs.get(0).getBlock())) {
                return NSSOutput.EMPTY;
            }
            return new NSSOutput(outputs.get(0));
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BRuneAlterMapper extends ARecipeTypeMapper<RunicAltarRecipe> {
        @Override
        public String getName() {
            return NAME("RuneAlter");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.RUNE_TYPE;
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class BTerraPlateMapper extends ARecipeTypeMapper<TerrestrialAgglomerationRecipe> {
        @Override
        public String getName() {
            return NAME("TerraPlate");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == BotaniaRecipeTypes.TERRA_PLATE_TYPE;
        }
    }

    @ConversionProvider(MODID)
    public static class BotaniaConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            // A die can be opened into one relic, so all seven items share an EMC value.
            int relicEmc = 131_072;
            builder.comment("Default conversions for Botania")
                    .before(BotaniaItems.pebble, 1)
                    .before(BotaniaItems.livingroot, 1)
                    .before(BotaniaItems.lifeEssence, 256)
                    .before(BotaniaItems.enderAirBottle, 1024)
                    .before(BotaniaBlocks.gaiaHead, 2_048)
                    .before(BotaniaItems.manaPowder, 1)
                    .before(BotaniaItems.blackLotus, 256)
                    .before(BotaniaItems.blackerLotus, 3_200)
                    .before(BotaniaItems.overgrowthSeed, 1_024)
                    .before(BotaniaItems.pinkinator, 8_192)
                    .before(BotaniaItems.dice, relicEmc);

            for (Item will : List.of(BotaniaItems.ancientWillAhrim, BotaniaItems.ancientWillDharok, BotaniaItems.ancientWillGuthan,
                    BotaniaItems.ancientWillKaril, BotaniaItems.ancientWillTorag, BotaniaItems.ancientWillVerac)) {
                builder.before(will, 4_096);
            }
            DiceOfFateItem.RELIC_STACKS.get().forEach(relic -> builder.before(relic.getItem(), relicEmc));

            // Mining without Silk Touch drops the matching cobblestone, outside the recipe system.
            METAMORPHIC_COBBLESTONE_DROPS.forEach((stone, cobblestone) ->
                    builder.conversion(cobblestone).ingredient(stone).end());

            builder.conversion(BotaniaBlocks.dryGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.drySeeds).end()
                    .conversion(BotaniaBlocks.goldenGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.goldenSeeds).end()
                    .conversion(BotaniaBlocks.vividGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.vividSeeds).end()
                    .conversion(BotaniaBlocks.scorchedGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.scorchedSeeds).end()
                    .conversion(BotaniaBlocks.infusedGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.infusedSeeds).end()
                    .conversion(BotaniaBlocks.mutatedGrass).ingredient(Items.DIRT).ingredient(BotaniaItems.mutatedSeeds).end();
        }
    }
}
