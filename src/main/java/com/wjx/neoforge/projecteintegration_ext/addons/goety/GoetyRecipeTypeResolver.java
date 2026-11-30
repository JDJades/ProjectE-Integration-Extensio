package com.wjx.neoforge.projecteintegration_ext.addons.goety;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * Resolves Goety recipe types without linking against Goety's version-specific
 * {@code ModRecipeSerializer} fields.
 *
 * <p>Goety 2.5.52.1 does not define the cauldron recipe type at all, while
 * newer releases do. Looking up the registered ID keeps the optional
 * integration binary-compatible with both API shapes.</p>
 */
public final class GoetyRecipeTypeResolver {
    private static final String NAMESPACE = GoetyIntegration.MOD_ID;

    private GoetyRecipeTypeResolver() {
    }

    public static boolean is(@Nullable RecipeType<?> type, String path) {
        if (type == null) {
            return false;
        }
        return new ResourceLocation(NAMESPACE, path).equals(ForgeRegistries.RECIPE_TYPES.getKey(type));
    }

    /**
     * Reads the newer cauldron recipe's optional take-with ingredient without
     * putting CauldronRecipe in this class's linkage table. Older Goety builds
     * do not ship that class.
     */
    @Nullable
    public static Ingredient getCauldronTakeWith(@Nullable Recipe<?> recipe) {
        if (recipe == null || !is(recipe.getType(), "cauldron")) {
            return null;
        }

        try {
            Object value = recipe.getClass().getMethod("getTakeWith").invoke(recipe);
            return value instanceof Ingredient ingredient ? ingredient : null;
        } catch (ReflectiveOperationException | SecurityException | LinkageError ignored) {
            return null;
        }
    }
}
