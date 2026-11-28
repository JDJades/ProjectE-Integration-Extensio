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

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.recipe.DragonForgeRecipe;
import com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Arrays;
import java.util.List;

public class IceAndFireAddon {
    public static final String MODID = "iceandfire";

    @RecipeTypeMapper(requiredMods = MODID, priority = 1)
    public static class IAFDragonForgeMapper extends ARecipeTypeMapper<DragonForgeRecipe> {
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
            return recipeType == IafRecipeRegistry.DRAGON_FORGE_TYPE.get();
        }

        @Override
        protected List<Ingredient> getIngredients(DragonForgeRecipe recipe) {
            return Arrays.asList(recipe.getInput(), recipe.getBlood());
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

        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("default conversions for Ice and Fire: Dragons")
                    .before(gemTag("amethyst"), 2048)
                    .before(iafTag("mob_skulls"), 320)
                    .before(iafTag("dragon_skulls"), 624)
                    .before(forgeTag("bones/wither"), 156)
                    .before(IafItemRegistry.ICE_DRAGON_BLOOD.get(), 256)
                    .before(IafItemRegistry.LIGHTNING_DRAGON_BLOOD.get(), 256)
                    .before(IafItemRegistry.FIRE_DRAGON_BLOOD.get(), 256)
                    .before(IafItemRegistry.DREAD_SHARD.get(), 144)
                    .before(IafItemRegistry.HIPPOGRYPH_TALON.get(), 128)
                    .before(IafItemRegistry.HIPPOCAMPUS_FIN.get(), 512)
                    .before(IafItemRegistry.SHINY_SCALES.get(), 512)
                    .before(IafItemRegistry.SIREN_TEAR.get(), 768)
                    .before(IafItemRegistry.CYCLOPS_EYE.get(), 96)
                    .before(IafItemRegistry.MANUSCRIPT.get(), 128)
                    .before(IafItemRegistry.PIXIE_DUST.get(), 1)
                    .before(IafItemRegistry.PIXIE_WINGS.get(), 1);

            // Dragon materials.
            builder.before(iafTag("dragon_hearts"), 262144)
                    .before(iafTag("scales/dragon"), 512)
                    .before(item("dragonbone"), 156)
                    .before(item("fire_dragon_flesh"), 128)
                    .before(item("ice_dragon_flesh"), 128)
                    .before(item("lightning_dragon_flesh"), 128)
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
                    .before(item("dragonegg_amythest"), 524288)
                    .before(item("dragonegg_copper"), 524288)
                    .before(item("dragonegg_black"), 524288);

            // Sea serpent, death worm and Myrmex materials.
            builder.before(iafTag("scales/sea_serpent"), 256)
                    .before(item("sea_serpent_fang"), 384)
                    .before(item("deathworm_chitin_red"), 96)
                    .before(item("deathworm_chitin_white"), 96)
                    .before(item("deathworm_chitin_yellow"), 96)
                    .before(item("deathworm_tounge"), 128)
                    .before(item("deathworm_egg"), 1024)
                    .before(item("deathworm_egg_giant"), 2048)
                    .before(item("myrmex_desert_chitin"), 96)
                    .before(item("myrmex_jungle_chitin"), 96)
                    .before(item("myrmex_stinger"), 128)
                    .before(item("myrmex_desert_egg"), 512)
                    .before(item("myrmex_jungle_egg"), 512)
                    .before(item("myrmex_desert_resin"), 32)
                    .before(item("myrmex_jungle_resin"), 32)
                    .before(item("myrmex_desert_resin_block"), 32)
                    .before(item("myrmex_jungle_resin_block"), 32)
                    .before(item("myrmex_desert_biolight"), 64)
                    .before(item("myrmex_jungle_biolight"), 64);

            // Other creature drops and chest loot.
            builder.before(item("amphithere_feather"), 128)
                    .before(item("stymphalian_bird_feather"), 128)
                    .before(item("cockatrice_eye"), 192)
                    .before(item("gorgon_head"), 2048)
                    .before(item("hydra_fang"), 384)
                    .before(item("hydra_heart"), 8192)
                    .before(item("hippogryph_egg"), 1024)
                    .before(item("rotten_egg"), 64)
                    .before(item("troll_leather_forest"), 256)
                    .before(item("troll_leather_frost"), 256)
                    .before(item("troll_leather_mountain"), 256)
                    .before(item("troll_tusk"), 192)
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
                    .before(item("ectoplasm"), 128)
                    .before(item("ghost_ingot"), 512)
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
