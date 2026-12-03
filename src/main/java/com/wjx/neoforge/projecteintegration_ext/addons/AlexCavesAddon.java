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

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.AConversionProvider;
import com.wjx.neoforge.projecteintegration_ext.api.conversion.ConversionProvider;
import moze_intel.projecte.api.data.ConversionGroupBuilder;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Items;

import java.util.List;

public class AlexCavesAddon {
    public static final String MODID = "alexscaves";

    // ProjectE runs lower-priority mappers last. Setting a before value also clears the blacklist's final zero.
    @EMCMapper(requiredMods = MODID, priority = -1)
    public static final class UraniumMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
        @Override
        public String getName() {
            return "AlexCavesUraniumMapper";
        }

        @Override
        public String getDescription() {
            return "Gives Alex's Caves uranium EMC as an exception to the raw ore blacklist.";
        }

        @Override
        public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                                ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
            // Nine shards make one uranium. Each shard smelts from waste made with nine 16-EMC toxic paste.
            collector.setValueBefore(NSSItem.createItem(ACItemRegistry.URANIUM.get()), 1_296L);
        }
    }

    @ConversionProvider(MODID)
    public static final class ATMConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("Default conversions for Alex's Caves");

            // Magnetic Caves
            builder
                    .before(ACBlockRegistry.GALENA.get(), 4)
                    .before(ACItemRegistry.RAW_AZURE_NEODYMIUM.get(), 32)
                    .before(ACItemRegistry.RAW_SCARLET_NEODYMIUM.get(), 32)
                    .before(ACItemRegistry.FERROUSLIME_BALL.get(), 32)
                    .before(ACBlockRegistry.HEART_OF_IRON.get(), 4_096)
                    .before(ACItemRegistry.HEAVYWEIGHT.get(), 1_024)
                    .before(ACItemRegistry.NOTOR_COMPONENT.get(), 256)
                    .before(ACItemRegistry.TELECORE.get(), 512)
                    .before(ACBlockRegistry.SCRAP_METAL.get(), 144);

            // Primordial Caves
            builder
                    .before(ACBlockRegistry.LIMESTONE.get(), 4)
                    .before(ACBlockRegistry.FLOOD_BASALT.get(), 4)
                    .before(ACBlockRegistry.AMBERSOL.get(), 128)
                    .before(ACBlockRegistry.ARCHAIC_VINE.get(), 4)
                    .before(ACBlockRegistry.CURLY_FERN.get(), 32)
                    .before(ACBlockRegistry.CYCAD.get(), 16)
                    .before(ACBlockRegistry.FIDDLEHEAD.get(), 16)
                    .before(ACBlockRegistry.FLYTRAP.get(), 16)
                    .before(ACBlockRegistry.PEWEN_BRANCH.get(), 8)
                    .before(ACBlockRegistry.PEWEN_PINES.get(), 8)
                    .before(ACItemRegistry.PINE_NUTS.get(), 8)
                    .before(ACBlockRegistry.TREE_STAR.get(), 16)
                    .before(ACBlockRegistry.DINOSAUR_CHOP.get(), 96)
                    .before(ACItemRegistry.TRILOCARIS_TAIL.get(), 64)
                    .before(ACItemRegistry.HEAVY_BONE.get(), 384)
                    .before(ACItemRegistry.TOUGH_HIDE.get(), 96)
                    .before(ACBlockRegistry.ATLATITAN_EGG.get(), 1_024)
                    .before(ACBlockRegistry.GROTTOCERATOPS_EGG.get(), 512)
                    .before(ACBlockRegistry.RELICHEIRUS_EGG.get(), 1_024)
                    .before(ACBlockRegistry.SUBTERRANODON_EGG.get(), 512)
                    .before(ACBlockRegistry.TREMORSAURUS_EGG.get(), 2_048)
                    .before(ACBlockRegistry.VALLUMRAPTOR_EGG.get(), 512)
                    .before(ACItemRegistry.TECTONIC_SHARD.get(), 8_192);

            // Toxic Caves
            builder
                    .before(ACItemRegistry.TOXIC_PASTE.get(), 16)
                    .before(ACItemRegistry.RADON_BOTTLE.get(), 64)
                    .before(ACBlockRegistry.GEOTHERMAL_VENT.get(), 24)
                    .before(ACItemRegistry.CHARRED_REMNANT.get(), 128)
                    .before(ACItemRegistry.FISSILE_CORE.get(), 1_024)
                    .before(ACItemRegistry.GREEN_SOYLENT.get(), 64)
                    .before(ACItemRegistry.RADGILL.get(), 64)
                    .before(ACItemRegistry.MUSIC_DISC_FUSION_FRAGMENT.get(), 2_048);

            // Abyssal Chasm
            builder
                    .before(ACBlockRegistry.ABYSSMARINE.get(), 4)
                    .before(ACBlockRegistry.BALEEN_BONE.get(), 64)
                    .before(ACBlockRegistry.BONE_WORMS.get(), 16)
                    .before(ACBlockRegistry.TUBE_WORM.get(), 16)
                    .before(ACItemRegistry.BIOLUMINESSCENCE.get(), 24)
                    .before(ACItemRegistry.DEPTH_CHARGE.get(), 384)
                    .before(ACItemRegistry.DIVING_BOOTS.get(), 768)
                    .before(ACItemRegistry.DIVING_CHESTPLATE.get(), 1_536)
                    .before(ACItemRegistry.DIVING_HELMET.get(), 1_024)
                    .before(ACItemRegistry.DIVING_LEGGINGS.get(), 1_280)
                    .before(ACBlockRegistry.DUSK_ANEMONE.get(), 32)
                    .before(ACBlockRegistry.MIDNIGHT_ANEMONE.get(), 32)
                    .before(ACBlockRegistry.TWILIGHT_ANEMONE.get(), 32)
                    .before(ACBlockRegistry.MUCK.get(), 8)
                    .before(ACItemRegistry.MARINE_SNOW.get(), 8)
                    .before(ACBlockRegistry.PING_PONG_SPONGE.get(), 32)
                    .before(ACBlockRegistry.MUSSEL.get(), 64)
                    .before(ACItemRegistry.PEARL.get(), 64)
                    .before(ACItemRegistry.GAZING_PEARL.get(), 128)
                    .before(ACItemRegistry.SEA_GLASS_SHARDS.get(), 16)
                    .before(ACItemRegistry.LANTERNFISH.get(), 64)
                    .before(ACItemRegistry.SEA_PIG.get(), 64)
                    .before(ACItemRegistry.TRIPODFISH.get(), 64)
                    .before(ACItemRegistry.INK_BOMB.get(), 256)
                    .before(ACItemRegistry.GLOW_INK_BOMB.get(), 512)
                    .before(ACItemRegistry.MAGIC_CONCH.get(), 4_096)
                    .before(ACItemRegistry.ORTHOLANCE.get(), 4_096)
                    .before(ACItemRegistry.SEA_STAFF.get(), 8_192)
                    .before(ACItemRegistry.GAME_CONTROLLER.get(), 1_024)
                    .before(ACBlockRegistry.ENIGMATIC_ENGINE.get(), 8_192)
                    .before(ACItemRegistry.IMMORTAL_EMBRYO.get(), 32_768);

            // Forlorn Hollows
            builder
                    .before(ACItemRegistry.GUANO.get(), 16)
                    .before(ACItemRegistry.CORRODENT_TEETH.get(), 128)
                    .before(ACItemRegistry.DARK_TATTERS.get(), 32)
                    .before(ACItemRegistry.DESOLATE_DAGGER.get(), 1_024)
                    .before(ACItemRegistry.MOTH_DUST.get(), 24)
                    .before(ACItemRegistry.OCCULT_GEM.get(), 1_024)
                    .before(ACItemRegistry.PURE_DARKNESS.get(), 4_096)
                    .before(ACBlockRegistry.THORNWOOD_BRANCH.get(), 8)
                    .before(ACBlockRegistry.UNDERWEED.get(), 8)
                    .before(ACItemRegistry.VESPER_WING.get(), 128);

            // Candy Cavity terrain, forage and mob or chest loot
            builder
                    .before(ACBlockRegistry.BLOCK_OF_CHOCOLATE.get(), 4)
                    .before(ACBlockRegistry.CAKE_LAYER.get(), 8)
                    .before(ACBlockRegistry.DOUGH_BLOCK.get(), 8)
                    .before(ACBlockRegistry.SWEET_PUFF.get(), 8)
                    .before(ACBlockRegistry.SPRINKLES.get(), 8)
                    .before(ACBlockRegistry.GIANT_SWEETBERRY.get(), 32)
                    .before(ACBlockRegistry.LICOROOT_VINE.get(), 8)
                    .before(ACBlockRegistry.LOLLIPOP_BUNCH.get(), 16)
                    .before(ACBlockRegistry.CANDY_CANE.get(), 16)
                    .before(ACItemRegistry.SHARPENED_CANDY_CANE.get(), 64)
                    .before(ACItemRegistry.VANILLA_ICE_CREAM_SCOOP.get(), 8)
                    .before(ACItemRegistry.CHOCOLATE_ICE_CREAM_SCOOP.get(), 8)
                    .before(ACItemRegistry.SWEETBERRY_ICE_CREAM_SCOOP.get(), 8)
                    .before(ACItemRegistry.SWEETISH_FISH_RED.get(), 48)
                    .before(ACItemRegistry.SWEETISH_FISH_GREEN.get(), 48)
                    .before(ACItemRegistry.SWEETISH_FISH_YELLOW.get(), 48)
                    .before(ACItemRegistry.SWEETISH_FISH_BLUE.get(), 48)
                    .before(ACItemRegistry.SWEETISH_FISH_PINK.get(), 48)
                    .before(ACItemRegistry.CARAMEL.get(), 24)
                    .before(ACItemRegistry.GINGERBREAD_CRUMBS.get(), 16)
                    .before(ACItemRegistry.GUMBALL_PILE.get(), 48)
                    .before(ACItemRegistry.RADIANT_ESSENCE.get(), 512)
                    .before(ACItemRegistry.SWEET_TOOTH.get(), 1_024)
                    .before(ACItemRegistry.SUGAR_STAFF.get(), 4_096)
                    .before(ACItemRegistry.MUSIC_DISC_TASTY_FRAGMENT.get(), 2_048);

            builder.group("candy_cavity_interactions")
                    .comment("Axes strip candy cane blocks and poles in place. Collect soda with a bucket or bottle, and capture each Sweetish Fish with a soda bucket.")
                    .conversion(ACBlockRegistry.STRIPPED_CANDY_CANE_BLOCK.get())
                    .ingredient(ACBlockRegistry.CANDY_CANE_BLOCK.get()).end()
                    .conversion(ACBlockRegistry.STRIPPED_CANDY_CANE_BLOCK.get())
                    .ingredient(ACBlockRegistry.CHISELED_CANDY_CANE_BLOCK.get()).end()
                    .conversion(ACBlockRegistry.STRIPPED_CANDY_CANE_POLE.get())
                    .ingredient(ACBlockRegistry.CANDY_CANE_POLE.get()).end()
                    .conversion(ACItemRegistry.PURPLE_SODA_BUCKET.get())
                    .ingredient(Items.BUCKET).end()
                    .conversion(ACItemRegistry.PURPLE_SODA_BOTTLE.get())
                    .ingredient(Items.GLASS_BOTTLE).end()
                    .conversion(ACItemRegistry.SWEETISH_FISH_RED_BUCKET.get())
                    .ingredient(ACItemRegistry.PURPLE_SODA_BUCKET.get()).ingredient(ACItemRegistry.SWEETISH_FISH_RED.get()).end()
                    .conversion(ACItemRegistry.SWEETISH_FISH_GREEN_BUCKET.get())
                    .ingredient(ACItemRegistry.PURPLE_SODA_BUCKET.get()).ingredient(ACItemRegistry.SWEETISH_FISH_GREEN.get()).end()
                    .conversion(ACItemRegistry.SWEETISH_FISH_YELLOW_BUCKET.get())
                    .ingredient(ACItemRegistry.PURPLE_SODA_BUCKET.get()).ingredient(ACItemRegistry.SWEETISH_FISH_YELLOW.get()).end()
                    .conversion(ACItemRegistry.SWEETISH_FISH_BLUE_BUCKET.get())
                    .ingredient(ACItemRegistry.PURPLE_SODA_BUCKET.get()).ingredient(ACItemRegistry.SWEETISH_FISH_BLUE.get()).end()
                    .conversion(ACItemRegistry.SWEETISH_FISH_PINK_BUCKET.get())
                    .ingredient(ACItemRegistry.PURPLE_SODA_BUCKET.get()).ingredient(ACItemRegistry.SWEETISH_FISH_PINK.get()).end();

            ConversionGroupBuilder gingerbreadArmor = builder.group("gingerbread_armor")
                    .comment("A Gingerbread Man consumes nine distinct treats from a Gingerbarrel to make a random armor piece. Use one valid set of treats for each possible result.");
            for (var piece : List.of(ACItemRegistry.GINGERBREAD_HELMET, ACItemRegistry.GINGERBREAD_CHESTPLATE,
                    ACItemRegistry.GINGERBREAD_LEGGINGS, ACItemRegistry.GINGERBREAD_BOOTS)) {
                gingerbreadArmor.conversion(piece.get())
                        .ingredient(ACBlockRegistry.CANDY_CANE.get())
                        .ingredient(ACItemRegistry.GUMBALL_PILE.get())
                        .ingredient(ACItemRegistry.SUNDAE.get())
                        .ingredient(ACItemRegistry.CARAMEL_APPLE.get())
                        .ingredient(ACItemRegistry.HOT_CHOCOLATE_BOTTLE.get())
                        .ingredient(ACBlockRegistry.FROSTMINT.get())
                        .ingredient(Items.CAKE)
                        .ingredient(Items.COOKIE)
                        .ingredient(Items.PUMPKIN_PIE).end();
            }

            // Underground cabins
            builder
                    .before(ACItemRegistry.CAVE_BOOK.get(), 320)
                    .before(ACBlockRegistry.SPELUNKERY_TABLE.get(), 1_024);

            builder.group("world_interactions")
                    .comment("Scrap metal gives its one-to-one smelting input a value when raw iron has none. Acid rusts metal in place. Amber Curiosity replaces one amber block when mined.")
                    .conversion(ACBlockRegistry.METAL_SWARF.get())
                    .ingredient(ACBlockRegistry.SCRAP_METAL.get()).end()
                    .conversion(ACBlockRegistry.RUSTY_SCRAP_METAL.get())
                    .ingredient(ACBlockRegistry.SCRAP_METAL.get()).end()
                    .conversion(ACBlockRegistry.RUSTY_BARREL.get())
                    .ingredient(ACBlockRegistry.METAL_BARREL.get()).end()
                    .conversion(ACBlockRegistry.RUSTY_REBAR.get())
                    .ingredient(ACBlockRegistry.METAL_REBAR.get()).end()
                    .conversion(ACBlockRegistry.RUSTY_SCAFFOLDING.get())
                    .ingredient(ACBlockRegistry.METAL_SCAFFOLDING.get()).end()
                    .conversion(ACItemRegistry.AMBER_CURIOSITY.get())
                    .ingredient(ACBlockRegistry.AMBER.get()).end()
                    .conversion(ACItemRegistry.ACID_BUCKET.get())
                    .ingredient(Items.LAVA_BUCKET).end()
                    .conversion(ACBlockRegistry.CARMINE_FROGLIGHT.get())
                    .ingredient(Items.OCHRE_FROGLIGHT).end()
                    .conversion(ACItemRegistry.POLARITY_ARMOR_TRIM_SMITHING_TEMPLATE.get())
                    .ingredient(Items.DIAMOND, 7).ingredient(ACBlockRegistry.GALENA.get()).end();

            builder.group("sulfur_crystals")
                    .comment("Use the maximum dust yield from mining each crystal with Fortune III.")
                    .conversion(ACBlockRegistry.SULFUR_BUD_SMALL.get())
                    .ingredient(ACItemRegistry.SULFUR_DUST.get(), 4).end()
                    .conversion(ACBlockRegistry.SULFUR_BUD_MEDIUM.get())
                    .ingredient(ACItemRegistry.SULFUR_DUST.get(), 4).end()
                    .conversion(ACBlockRegistry.SULFUR_BUD_LARGE.get())
                    .ingredient(ACItemRegistry.SULFUR_DUST.get(), 4).end()
                    .conversion(ACBlockRegistry.SULFUR_CLUSTER.get())
                    .ingredient(ACItemRegistry.SULFUR_DUST.get(), 5).end();

            builder.group("mob_buckets")
                    .comment("Use a filled bucket and the creature loot. A Gossamer Worm can drop up to nine bioluminescence with Looting III.")
                    .conversion(ACItemRegistry.TRILOCARIS_BUCKET.get())
                    .ingredient(Items.WATER_BUCKET).ingredient(ACItemRegistry.TRILOCARIS_TAIL.get()).end()
                    .conversion(ACItemRegistry.RADGILL_BUCKET.get())
                    .ingredient(ACItemRegistry.ACID_BUCKET.get()).ingredient(ACItemRegistry.RADGILL.get()).end()
                    .conversion(ACItemRegistry.LANTERNFISH_BUCKET.get())
                    .ingredient(Items.WATER_BUCKET).ingredient(ACItemRegistry.LANTERNFISH.get()).end()
                    .conversion(ACItemRegistry.TRIPODFISH_BUCKET.get())
                    .ingredient(Items.WATER_BUCKET).ingredient(ACItemRegistry.TRIPODFISH.get()).end()
                    .conversion(ACItemRegistry.SEA_PIG_BUCKET.get())
                    .ingredient(Items.WATER_BUCKET).ingredient(ACItemRegistry.SEA_PIG.get()).end()
                    .conversion(ACItemRegistry.GOSSAMER_WORM_BUCKET.get())
                    .ingredient(Items.WATER_BUCKET).ingredient(ACItemRegistry.BIOLUMINESSCENCE.get(), 9).end();

            ConversionGroupBuilder paintings = builder.group("cave_paintings")
                    .comment("A charcoal draws one regular painting or a nine-block mystery mural. Value each part of the mural at the underlying stone cost.");
            for (var painting : List.of(
                    ACBlockRegistry.CAVE_PAINTING_AMBERSOL,
                    ACBlockRegistry.CAVE_PAINTING_DARK,
                    ACBlockRegistry.CAVE_PAINTING_DINO_NUGGETS,
                    ACBlockRegistry.CAVE_PAINTING_ENDERMAN,
                    ACBlockRegistry.CAVE_PAINTING_FOOTPRINT,
                    ACBlockRegistry.CAVE_PAINTING_FOOTPRINTS,
                    ACBlockRegistry.CAVE_PAINTING_GROTTOCERATOPS,
                    ACBlockRegistry.CAVE_PAINTING_GROTTOCERATOPS_FRIEND,
                    ACBlockRegistry.CAVE_PAINTING_PEWEN,
                    ACBlockRegistry.CAVE_PAINTING_PORTAL,
                    ACBlockRegistry.CAVE_PAINTING_RELICHEIRUS,
                    ACBlockRegistry.CAVE_PAINTING_RELICHEIRUS_SLASH,
                    ACBlockRegistry.CAVE_PAINTING_SUBTERRANODON,
                    ACBlockRegistry.CAVE_PAINTING_SUBTERRANODON_RIDE,
                    ACBlockRegistry.CAVE_PAINTING_TREE_STARS,
                    ACBlockRegistry.CAVE_PAINTING_TREMORSAURUS,
                    ACBlockRegistry.CAVE_PAINTING_TREMORSAURUS_FRIEND,
                    ACBlockRegistry.CAVE_PAINTING_TRILOCARIS,
                    ACBlockRegistry.CAVE_PAINTING_VALLUMRAPTOR_CHEST,
                    ACBlockRegistry.CAVE_PAINTING_VALLUMRAPTOR_FRIEND)) {
                paintings.conversion(painting.get()).ingredient(ACBlockRegistry.SMOOTH_LIMESTONE.get())
                        .ingredient(Items.CHARCOAL).end();
            }
            for (var painting : List.of(
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_1,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_2,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_3,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_4,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_5,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_6,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_7,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_8,
                    ACBlockRegistry.CAVE_PAINTING_MYSTERY_9)) {
                paintings.conversion(painting.get()).ingredient(ACBlockRegistry.SMOOTH_LIMESTONE.get())
                        .end();
            }
        }
    }
}
