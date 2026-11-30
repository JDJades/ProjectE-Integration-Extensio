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
import com.thevortex.allthemodium.registry.ItemRegistry;
import com.thevortex.allthemodium.registry.ModRegistry;
import moze_intel.projecte.api.data.CustomConversionBuilder;
import net.minecraft.world.item.Items;

public class AllTheModiumAddon {
    @ConversionProvider("allthemodium")
    public static final class ATMConversionProvider extends AConversionProvider {
        @Override
        public void convert(CustomConversionBuilder builder) {
            builder.comment("Default conversions for Allthemodium")
                    .before(ModRegistry.ALLTHEMODIUM_INGOT.get(), 122800)
                    // Use whole nugget values for the two new metal tiers.
                    .before(ModRegistry.VIBRANIUM_INGOT.get(), 245_700)
                    .before(ModRegistry.UNOBTAINIUM_INGOT.get(), 491_400)
                    .before(ModRegistry.ANCIENT_CAVEVINES_PLANT_.get(), 16)
                    .before(ModRegistry.ANCIENT_SOULBERRY.get(), 16)
                    .before(ModRegistry.ANCIENT_STONE.get(), 8)
                    .before(ModRegistry.ANCIENT_DIRT.get(), 1)
                    .before(ModRegistry.ANCIENT_GRASS.get(), 1)
                    .before(ModRegistry.ANCIENT_LEAVES.get(), 1)
                    .before(ModRegistry.DEMONIC_LEAVES.get(), 1)
                    .before(ModRegistry.SOUL_LEAVES.get(), 1)
                    .before(ModRegistry.PIGLICH_HEART.get(), 65_536);

            builder.group("template_copying")
                    .comment("Copying yields one extra template for seven ingots and one block.")
                    .conversion(ModRegistry.ATM_SMITHING.get())
                    .ingredient(Items.NETHERITE_INGOT, 7).ingredient(Items.DEEPSLATE).end()
                    .conversion(ModRegistry.VIB_SMITHING.get())
                    .ingredient(ModRegistry.ALLTHEMODIUM_INGOT.get(), 7).ingredient(ModRegistry.ANCIENT_STONE.get()).end()
                    .conversion(ModRegistry.UNO_SMITHING.get())
                    .ingredient(ModRegistry.VIBRANIUM_INGOT.get(), 7).ingredient(Items.END_STONE).end();

            builder.group("hammered_stone_bricks")
                    .comment("The ore hammer returns with reduced durability. Use the value of the consumed brick.")
                    .conversion(ModRegistry.ANCIENT_CRACKED_STONE_BRICKS.get())
                    .ingredient(ModRegistry.ANCIENT_STONE_BRICKS.get()).end()
                    .conversion(ModRegistry.ANCIENT_CHISELED_STONE_BRICKS.get())
                    .ingredient(ModRegistry.ANCIENT_CRACKED_STONE_BRICKS.get()).end();

            builder.group("material_equivalents")
                    .comment("Each dust smelts into one ingot. A soul lava bucket has the value of a lava bucket.")
                    .conversion(ModRegistry.VIBRANIUM_DUST.get()).ingredient(ModRegistry.VIBRANIUM_INGOT.get()).end()
                    .conversion(ModRegistry.UNOBTAINIUM_DUST.get()).ingredient(ModRegistry.UNOBTAINIUM_INGOT.get()).end()
                    .conversion(ItemRegistry.SOUL_LAVA_BUCKET.get()).ingredient(Items.LAVA_BUCKET).end();
        }
    }
}
