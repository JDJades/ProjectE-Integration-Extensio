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

import com.blakebr0.mysticalagriculture.api.crafting.IAwakeningRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.IInfusionRecipe;
import com.blakebr0.mysticalagriculture.api.crafting.IReprocessorRecipe;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.init.ModRecipeTypes;
import com.blakebr0.mysticalagriculture.lib.ModCrops;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import net.minecraft.world.item.crafting.RecipeType;

public class MysticalAgricultureAddon {
    public static final String MODID = "mysticalagriculture";

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class MAInfusionMapper extends ARecipeTypeMapper<IInfusionRecipe> {
        @Override
        public String getName() {
            return "MysticalAgricultureInfusionMapper";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.INFUSION.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class MAAwakeningMapper extends ARecipeTypeMapper<IAwakeningRecipe> {
        @Override
        public String getName() {
            return "MysticalAgricultureAwakeningMapper";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.AWAKENING.get();
        }
    }

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class MAReprocessorMapper extends ARecipeTypeMapper<IReprocessorRecipe> {
        @Override
        public String getName() {
            return "MysticalAgricultureReprocessorMapper";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return recipeType == ModRecipeTypes.REPROCESSOR.get();
        }
    }

    @ConversionProvider(MODID)
    public static class MysticalAgricultureConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("default conversions for Mystical Agriculture")
                    .before(ModItems.COGNIZANT_DUST.get(), 8192)
                    .before(ModItems.FERTILIZED_ESSENCE.get(), 32)
                    .before(ModItems.PROSPERITY_SHARD.get(), 128)
                    .before(ModItems.INFERIUM_ESSENCE.get(), 32)
                    .before(ModItems.SOULIUM_DUST.get(), 128)
                    .before(ModBlocks.SOULSTONE_COBBLE.get(), 16)
                    // Harvest values reflect essence recipe yields and the availability of their products.
                    .before(ModCrops.BLAZE.getEssenceItem(), 1152)
                    .before(ModCrops.CHICKEN.getEssenceItem(), 128)
                    .before(ModCrops.COW.getEssenceItem(), 128)
                    .before(ModCrops.CREEPER.getEssenceItem(), 384)
                    .before(ModCrops.ENDERMAN.getEssenceItem(), 512)
                    .before(ModCrops.EXPERIENCE.getEssenceItem(), 128)
                    .before(ModCrops.FISH.getEssenceItem(), 128)
                    .before(ModCrops.GHAST.getEssenceItem(), 1024)
                    .before(ModCrops.PIG.getEssenceItem(), 128)
                    .before(ModCrops.RABBIT.getEssenceItem(), 128)
                    .before(ModCrops.SHEEP.getEssenceItem(), 128)
                    .before(ModCrops.SKELETON.getEssenceItem(), 216)
                    .before(ModCrops.SLIME.getEssenceItem(), 96)
                    .before(ModCrops.SPIDER.getEssenceItem(), 64)
                    .before(ModCrops.SQUID.getEssenceItem(), 32)
                    .before(ModCrops.TURTLE.getEssenceItem(), 48)
                    .before(ModCrops.WITHER_SKELETON.getEssenceItem(), 1024)
                    .before(ModCrops.ZOMBIE.getEssenceItem(), 128);
        }
    }
}
