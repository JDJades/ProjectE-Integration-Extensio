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

import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class IceAndFireAddon {
    public static final String MODID = "iceandfire";

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class IAFDragonForgeMapper extends ARecipeTypeMapper<Recipe<?>> {
        private static final ResourceLocation DRAGON_FORGE_TYPE = new ResourceLocation(MODID, "dragonforge");

        @Override
        public String getName() {
            return "IceAndFireDragonForgeMapper";
        }

        @Override
        public String getDescription() {
            return "Recipe mapper for Ice and Fire DragonForge recipes";
        }

        @Override
        public boolean canHandle(RecipeType<?> recipeType) {
            return DRAGON_FORGE_TYPE.equals(ForgeRegistries.RECIPE_TYPES.getKey(recipeType));
        }

        @Override
        protected List<Ingredient> getIngredients(Recipe<?> recipe) {
            // Both editions expose these accessors, but their recipe classes live in different packages.
            try {
                Class<?> recipeClass = recipe.getClass();
                Ingredient input = (Ingredient) recipeClass.getMethod("getInput").invoke(recipe);
                Ingredient blood = (Ingredient) recipeClass.getMethod("getBlood").invoke(recipe);
                return List.of(input, blood);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to read Dragon Forge ingredients", e);
            }
        }
    }

    @ConversionProvider(MODID)
    public static class IAFDataGenerator extends AConversionProvider {
        private static NormalizedSimpleStack item(String path) {
            return NSSItem.createItem(new ResourceLocation(MODID, path));
        }

        private static NormalizedSimpleStack iafTag(String path) {
            return tag(MODID + ":" + path);
        }

        private static NormalizedSimpleStack optionalItemTag(String path) {
            return tag(PEIntegration.MODID + ":" + MODID + "/" + path);
        }

        @Override
        public void convert(CustomConversionBuilder builder) {
            // Replace the matching Community Edition file to leave recipe-derived items unpriced.
            builder.replace().comment("default conversions for Ice and Fire: Dragons")
                    .before(gemTag("amethyst"), 2048)
                    .before(iafTag("mob_skulls"), 320)
                    .before(iafTag("dragon_skulls"), 624)
                    .before(optionalItemTag("wither_bones"), 288)
                    .before(item("ice_dragon_blood"), 512)
                    .before(item("lightning_dragon_blood"), 512)
                    .before(item("fire_dragon_blood"), 512)
                    .before(item("dread_shard"), 256)
                    .before(item("hippogryph_talon"), 4096)
                    .before(item("hippocampus_fin"), 512)
                    .before(item("shiny_scales"), 512)
                    .before(item("siren_tear"), 25600)
                    .before(item("cyclops_eye"), 40960)
                    .before(item("manuscript"), 64)
                    .before(item("pixie_dust"), 128)
                    .before(item("pixie_wings"), 8192);

            // Dragon materials.
            builder.before(item("fire_dragon_heart"), 24576)
                    .before(item("ice_dragon_heart"), 24576)
                    .before(item("lightning_dragon_heart"), 24576)
                    .before(iafTag("scales/dragon"), 512)
                    .before(item("dragonbone"), 288)
                    .before(item("fire_dragon_flesh"), 256)
                    .before(item("ice_dragon_flesh"), 256)
                    .before(item("lightning_dragon_flesh"), 256)
                    // A mature dragon can yield a heart and scales.
                    .before(item("dragonegg_red"), 524288)
                    .before(item("dragonegg_green"), 524288)
                    .before(item("dragonegg_bronze"), 524288)
                    .before(item("dragonegg_gray"), 524288)
                    .before(item("dragonegg_blue"), 524288)
                    .before(item("dragonegg_white"), 524288)
                    .before(item("dragonegg_sapphire"), 524288)
                    .before(item("dragonegg_silver"), 524288)
                    .before(item("dragonegg_electric"), 524288)
                    .before(optionalItemTag("amethyst_dragon_eggs"), 524288)
                    .before(item("dragonegg_copper"), 524288)
                    .before(item("dragonegg_black"), 524288);

            // Sea serpent, death worm and Myrmex materials.
            builder.before(iafTag("scales/sea_serpent"), 256)
                    .before(item("sea_serpent_fang"), 384)
                    .before(item("deathworm_chitin_red"), 96)
                    .before(item("deathworm_chitin_white"), 96)
                    .before(item("deathworm_chitin_yellow"), 96)
                    .before(item("deathworm_tounge"), 1024)
                    .before(item("deathworm_egg"), 2048)
                    .before(item("deathworm_egg_giant"), 2048);

            // Some editions do not register Myrmex items.
            builder.before(optionalItemTag("myrmex_chitin"), 96)
                    .before(optionalItemTag("myrmex_stingers"), 128)
                    .before(optionalItemTag("myrmex_eggs"), 512)
                    .before(optionalItemTag("myrmex_resin"), 32)
                    .before(optionalItemTag("myrmex_biolights"), 64);

            // Other creature drops and chest loot.
            builder.before(item("amphithere_feather"), 256)
                    .before(item("stymphalian_bird_feather"), 128)
                    .before(item("cockatrice_eye"), 16384)
                    .before(item("gorgon_head"), 2048)
                    .before(item("hydra_fang"), 2048)
                    .before(item("hydra_heart"), 40960)
                    .before(item("hippogryph_egg"), 1024)
                    .before(item("rotten_egg"), 2048)
                    .before(item("troll_leather_forest"), 256)
                    .before(item("troll_leather_frost"), 256)
                    .before(item("troll_leather_mountain"), 256)
                    .before(item("troll_tusk"), 512)
                    .before(item("troll_weapon_axe"), 512)
                    .before(item("troll_weapon_column"), 384)
                    .before(item("troll_weapon_column_forest"), 384)
                    .before(item("troll_weapon_column_frost"), 384)
                    .before(item("troll_weapon_hammer"), 512)
                    .before(item("troll_weapon_trunk"), 256)
                    .before(item("troll_weapon_trunk_frost"), 256)
                    .before(item("dread_key"), 512)
                    .before(item("dread_sword"), 512)
                    .before(item("dread_knight_sword"), 1024)
                    .before(item("lich_staff"), 2048)
                    .before(item("ectoplasm"), 640)
                    .before(item("ghost_ingot"), 2560)
                    .before(item("cannoli"), 256)
                    .before(item("weezer_blue_album"), 2048);

            // Ores and naturally generated blocks. Silver values account for ore multiplication and Fortune III.
            builder.before(item("raw_silver"), 3072)
                    .before(item("silver_ore"), 12288)
                    .before(item("deepslate_silver_ore"), 12288)
                    .before(item("sapphire_ore"), 8192)
                    .before(iafTag("charred_blocks"), 4)
                    .before(iafTag("frozen_blocks"), 4)
                    .before(iafTag("crackled_blocks"), 4)
                    // The crackled blocks tag omits gravel in this version.
                    .before(item("crackled_gravel"), 4)
                    .before(item("burnt_torch"), 1)
                    .before(item("dreadwood_log"), 64)
                    .before(item("fire_lily"), 64)
                    .before(item("frost_lily"), 64)
                    .before(item("lightning_lily"), 64)
                    .before(item("pixie_house_birch"), 64)
                    .before(item("pixie_house_dark_oak"), 64)
                    .before(item("pixie_house_mushroom_brown"), 64)
                    .before(item("pixie_house_mushroom_red"), 64)
                    .before(item("pixie_house_oak"), 64)
                    .before(item("pixie_house_spruce"), 64);

            // Items obtained through entity interactions.
            builder.before(item("pixie_jar_0"), 64)
                    .before(item("pixie_jar_1"), 64)
                    .before(item("pixie_jar_2"), 64)
                    .before(item("pixie_jar_3"), 64)
                    .before(item("pixie_jar_4"), 64)
                    .before(item("stone_statue"), 128);
        }
    }
}
