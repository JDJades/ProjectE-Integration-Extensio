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

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.init.InitRecipes;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ACustomRecipeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.CustomRecipeMapper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

public class TouhouLittleMaidAddon {
    @CustomRecipeMapper("touhou_little_maid")
    public static class TLMAltarMapper extends ACustomRecipeMapper<AltarRecipe> {
        @Override
        public String getName() {
            return "TouhouLittleMaidAltarMapper";
        }

        @Override
        public List<AltarRecipe> getRecipes(RecipeManager recipeManager) {
            // Touhou Little Maid does not put the altar recipe type in Forge's recipe type registry.
            return recipeManager.getAllRecipesFor(InitRecipes.ALTAR_CRAFTING).stream()
                    .filter(AltarRecipe::isItemCraft)
                    .toList();
        }

        @Override
        protected List<Ingredient> getIngredients(AltarRecipe recipe) {
            // The altar pads recipes with fewer than six ingredients with unused slots.
            return recipe.getIngredients().stream()
                    .filter(ingredient -> ingredient != Ingredient.EMPTY)
                    .toList();
        }

        @Override
        protected ItemStack getResult(AltarRecipe recipe) {
            return recipe.getResultItem(registryAccess);
        }
    }
}
