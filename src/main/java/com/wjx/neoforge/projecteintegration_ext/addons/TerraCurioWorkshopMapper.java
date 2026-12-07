package com.wjx.neoforge.projecteintegration_ext.addons;

import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.mapper.recipe.INSSFakeGroupManager;
import moze_intel.projecte.api.mapper.recipe.IRecipeTypeMapper;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

@RecipeTypeMapper(requiredMods = "confluence", priority = 1)
public class TerraCurioWorkshopMapper implements IRecipeTypeMapper {
    private static final ResourceLocation WORKSHOP_TYPE = ResourceLocation.tryBuild("confluence", "workshop_type");

    @Override
    public String getName() {
        return "TerraCurioWorkshopMapper";
    }

    @Override
    public String getDescription() {
        return "Calculates EMC from Terra Curio's workshop recipes.";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return WORKSHOP_TYPE.equals(ForgeRegistries.RECIPE_TYPES.getKey(recipeType));
    }

    @Override
    public boolean handleRecipe(IMappingCollector<NormalizedSimpleStack, Long> mapper, Recipe<?> recipe,
                                RegistryAccess registryAccess, INSSFakeGroupManager fakeGroupManager) {
        if (!EmcModConfig.isEnabled(recipe.getId().getNamespace())) {
            return false;
        }

        ItemStack result = recipe.getResultItem(registryAccess);
        List<Ingredient> ingredients = recipe.getIngredients();
        if (result.isEmpty() || hasCustomTag(result) || ingredients.isEmpty()) {
            return false;
        }

        IngredientMap<NormalizedSimpleStack> inputs = new IngredientMap<>();
        for (Ingredient ingredient : ingredients) {
            // The workshop consumes the full count of each ingredient's single stack.
            ItemStack[] stacks = ingredient.getItems();
            if (stacks.length != 1 || stacks[0].isEmpty() || hasCustomTag(stacks[0])) {
                return false;
            }
            ItemStack stack = stacks[0];
            inputs.addIngredient(NSSItem.createItem(stack), stack.getCount());
        }

        mapper.addConversion(result.getCount(), NSSItem.createItem(result), inputs.getMap());
        return true;
    }

    private static boolean hasCustomTag(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || tag.isEmpty()) {
            return false;
        }
        // A fresh damageable stack can carry a default Damage tag, e.g. the workshop's iron sword.
        return !(stack.isDamageableItem() && tag.size() == 1
                && tag.contains("Damage", Tag.TAG_INT) && tag.getInt("Damage") == 0);
    }
}
