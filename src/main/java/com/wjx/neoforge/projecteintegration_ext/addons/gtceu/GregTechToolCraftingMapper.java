package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.google.gson.JsonObject;
import com.gregtechceu.gtceu.api.data.tag.TagUtil;
import com.gregtechceu.gtceu.api.recipe.StrictShapedRecipe;
import com.gregtechceu.gtceu.common.item.armor.GTArmorItem;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@RecipeTypeMapper(requiredMods = "gtceu", priority = 10)
public class GregTechToolCraftingMapper extends ARecipeTypeMapper<Recipe<?>> {
    private static final List<TagKey<Item>> CRAFTING_TOOLS = craftingToolTags();
    private static final Class<?> MATERIAL_ARMOR = materialArmorClass();

    private static List<TagKey<Item>> craftingToolTags() {
        try {
            return List.of(CustomTags.CRAFTING_CROWBARS, CustomTags.CRAFTING_FILES, CustomTags.CRAFTING_HAMMERS,
                    CustomTags.CRAFTING_KNIVES, CustomTags.CRAFTING_MALLETS, CustomTags.CRAFTING_MORTARS,
                    CustomTags.CRAFTING_SAWS, CustomTags.CRAFTING_SCREWDRIVERS, CustomTags.CRAFTING_WIRE_CUTTERS,
                    CustomTags.CRAFTING_WRENCHES);
        } catch (NoSuchFieldError ignored) {
            // Older GTCEu uses the regular Forge tool tags in its crafting recipes.
            return Stream.of("crowbars", "files", "hammers", "knives", "mallets", "mortars", "saws",
                    "screwdrivers", "wire_cutters", "wrenches").map(tool -> TagUtil.createItemTag("tools/" + tool))
                    .toList();
        }
    }

    private static Class<?> materialArmorClass() {
        try {
            return GTArmorItem.class;
        } catch (NoClassDefFoundError ignored) {
            return null;
        }
    }

    @Override
    public String getName() {
        return "GregTechToolCrafting";
    }

    @Override
    public String getDescription() {
        return "Calculates EMC for GregTech crafting recipes that return their tools with reduced durability.";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == RecipeType.CRAFTING;
    }

    @Override
    public boolean convertRecipe(Recipe<?> recipe) {
        if (!recipe.getId().getNamespace().equals("gtceu")) {
            return false;
        }
        RecipeSerializer<?> serializer = recipe.getSerializer();
        if (serializer != RecipeSerializer.SHAPED_RECIPE && serializer != RecipeSerializer.SHAPELESS_RECIPE
                && serializer != StrictShapedRecipe.SERIALIZER) {
            return false;
        }
        ItemStack result = recipe.getResultItem(registryAccess);
        if (result.isEmpty() || (result.hasTag() && !isPristineMaterialArmor(result))) {
            return false;
        }

        List<Ingredient> consumables = new ArrayList<>();
        boolean usesTool = false;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.isEmpty()) {
                continue;
            }
            if (!ingredient.isSimple()) {
                return false;
            }
            if (isReusableTool(ingredient)) {
                usesTool = true;
            } else {
                consumables.add(ingredient);
            }
        }
        if (!usesTool || consumables.isEmpty()) {
            return false;
        }

        NSSInput input = new NSSInput(new IngredientMap<>(), true);
        for (Ingredient ingredient : consumables) {
            if (ingredient.getItems().length == 0
                    || !convertIngredient(ingredient, input.ingredientMap, input.fakeGroupMap)) {
                return addConversionsAndReturn(input.fakeGroupMap, false);
            }
        }
        if (input.getMap().isEmpty()) {
            return addConversionsAndReturn(input.fakeGroupMap, false);
        }

        // ProjectE would otherwise require an EMC value for the returned tool's specific damage tag.
        NSSOutput output = new NSSOutput(result);
        mapper.addConversion(output.amount, output.nss, input.getMap());
        if (recipe.getId().getPath().equals("shaped/chestplate_steel")) {
            PEIntegration.LOGGER.info("[GT tool EMC] Armor recipe {} output={} outputNBT={} ingredients={}",
                    recipe.getId(), output.nss, result.getTag(), input.getMap());
        }
        return addConversionsAndReturn(input.fakeGroupMap, true);
    }

    private static boolean isPristineMaterialArmor(ItemStack result) {
        CompoundTag tag = result.getTag();
        // Forge writes Damage:0 when it constructs a damageable stack, including crafted armor.
        return MATERIAL_ARMOR != null && MATERIAL_ARMOR.isInstance(result.getItem()) && tag != null && tag.size() == 1
                && tag.contains(ItemStack.TAG_DAMAGE, Tag.TAG_INT) && tag.getInt(ItemStack.TAG_DAMAGE) == 0;
    }

    private static boolean isReusableTool(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        if (options.length == 0) {
            return false;
        }
        for (ItemStack option : options) {
            if (!option.getItem().hasCraftingRemainingItem(option) || CRAFTING_TOOLS.stream().noneMatch(option::is)) {
                return hasReusableToolAlternative(ingredient);
            }
        }
        return true;
    }

    static boolean hasReusableToolAlternative(Ingredient ingredient) {
        if (!ingredient.isVanilla() || !(ingredient.toJson() instanceof JsonObject json) || !json.has("tag")) {
            return false;
        }
        String tag = json.get("tag").getAsString();
        if (CRAFTING_TOOLS.stream().noneMatch(tool -> tool.location().toString().equals(tag))) {
            return false;
        }
        // Older GTCEu shares tool tags with items such as ProjectE hammers. A GT tool can fill the slot and be returned.
        for (ItemStack option : ingredient.getItems()) {
            if (GregTechToolNBTProcessor.isGregTechTool(option.getItem()) && option.hasCraftingRemainingItem()) {
                return true;
            }
        }
        return false;
    }
}
