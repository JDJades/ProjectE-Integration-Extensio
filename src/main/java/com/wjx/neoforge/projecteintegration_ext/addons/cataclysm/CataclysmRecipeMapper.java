package com.wjx.neoforge.projecteintegration_ext.addons.cataclysm;

import com.github.L_Ender.cataclysm.crafting.AltarOfAmethystRecipe;
import com.github.L_Ender.cataclysm.crafting.WeaponfusionRecipe;
import com.github.L_Ender.cataclysm.init.ModRecipeTypes;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.emc.mappers.recipe.BaseRecipeTypeMapper;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Collection;
import java.util.List;

@RecipeTypeMapper(requiredMods = "cataclysm")
public class CataclysmRecipeMapper extends BaseRecipeTypeMapper {
    @Override
    public String getName() {
        return "CataclysmRecipes";
    }

    @Override
    public String getDescription() {
        return "Calculates EMC from Cataclysm weapon fusion and amethyst altar recipes.";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == ModRecipeTypes.WEAPON_FUSION.get()
                || recipeType == ModRecipeTypes.AMETHYST_BLESS.get();
    }

    @Override
    protected Collection<Ingredient> getIngredients(Recipe<?> recipe) {
        if (recipe instanceof WeaponfusionRecipe fusion) {
            return List.of(fusion.getbaseIngredient(), fusion.getAdditionIngredient());
        }
        if (recipe instanceof AltarOfAmethystRecipe blessing) {
            return List.of(blessing.getbaseIngredient());
        }
        return List.of();
    }
}
