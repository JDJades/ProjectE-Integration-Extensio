/*
 * Copyright (c) 2019-2023 TagnumElite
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

import com.klikli_dev.occultism.common.item.spirit.BookOfCallingItem;
import com.klikli_dev.occultism.crafting.recipe.CrushingRecipe;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import com.klikli_dev.occultism.crafting.recipe.SpiritFireRecipe;
import com.klikli_dev.occultism.crafting.recipe.SpiritTradeRecipe;
import com.klikli_dev.occultism.registry.OccultismRecipes;
import com.klikli_dev.occultism.registry.OccultismRituals;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;

public class OccultismAddon {
    public static final String MODID = "occultism";

    public static String NAME(String name) {
        return "Occultism" + name + "Mapper";
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class OccultismCrushingMapper extends ARecipeTypeMapper<CrushingRecipe> {
        @Override
        public String getName() {
            return NAME("Crushing");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == OccultismRecipes.CRUSHING_TYPE.get();
        }
    }

    //@RecipeTypeMapper(requiredMods = MODID, priority = 1)
    //public static class OccultismMinerMapper extends ARecipeTypeMapper<MinerRecipe> {
    //    @Override
    //    public String getName() {
    //        return NAME("Miner");
    //    }

    //    @Override
    //    public boolean canHandle(RecipeType<?> recipeType) {
    //        return recipeType == OccultismRecipes.CRUSHING_TYPE.get();
    //    }
    //}

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class OccultismRitualMapper extends ARecipeTypeMapper<RitualRecipe> {
        @Override
        public String getName() {
            return NAME("Ritual");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == OccultismRecipes.RITUAL_TYPE.get();
        }

        @Override
        public boolean convertRecipe(RitualRecipe recipe) {
            ResourceLocation ritualType = recipe.getRitualType();
            boolean craftsItem = OccultismRituals.CRAFT_RITUAL.getId().equals(ritualType)
                    || OccultismRituals.CRAFT_WITH_SPIRIT_NAME_RITUAL.getId().equals(ritualType);
            boolean createsCallingBook = OccultismRituals.SUMMON_SPIRIT_WITH_JOB_RITUAL.getId().equals(ritualType)
                    && recipe.getResultItem(registryAccess).getItem() instanceof BookOfCallingItem;
            // Summon displays can show an entity or its loot without crafting that item.
            if ((!craftsItem && !createsCallingBook) || recipe.requiresSacrifice() || recipe.requiresItemUse()) {
                return false;
            }
            return super.convertRecipe(recipe);
        }

        @Override
        protected List<Ingredient> getIngredients(RitualRecipe recipe) {
            List<Ingredient> ingredients = new ArrayList<>(recipe.getIngredients());
            // Crafting and summoning a spirit with a calling book consume the activation item.
            if (!recipe.getActivationItem().isEmpty()) {
                ingredients.add(recipe.getActivationItem());
            }
            return ingredients;
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class OccultismSpiritFireMapper extends ARecipeTypeMapper<SpiritFireRecipe> {
        @Override
        public String getName() {
            return NAME("SpiritFire");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == OccultismRecipes.SPIRIT_FIRE_TYPE.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class OccultismSpiritTradeMapper extends ARecipeTypeMapper<SpiritTradeRecipe> {
        @Override
        public String getName() {
            return NAME("SpiritTrade");
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == OccultismRecipes.SPIRIT_TRADE_TYPE.get();
        }
    }

    //@ConversionProvider(MODID)
    //public static class OccultismConversionProvider extends AConversionProvider {
    //    @Override
    //    public void convert(CustomConversionBuilder builder) {
    //        builder.comment("default conversions for occultism")
    //                .before(OccultismItems.TALLOW.get(), 16)
    //                .before(OccultismItems.AFRIT_ESSENCE.get(), 64)
    //                .before(#forge:ingots/iesnium, 512);
    //    }
    //}
}
