package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.recipe.ShapedEnergyTransferRecipe;
import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ACustomRecipeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.CustomRecipeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.mapper.recipe.INSSFakeGroupManager;
import moze_intel.projecte.api.mapper.recipe.IRecipeTypeMapper;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@CustomRecipeMapper("gtceu")
@RecipeTypeMapper(requiredMods = "gtceu", priority = 10)
public final class GregTechToolRecipeMapper extends ACustomRecipeMapper<Recipe<?>> implements IRecipeTypeMapper {
    private static final Set<String> TRACKED_RECIPES = Set.of("shaped/scythe_iron", "shaped/scythe_diamond",
            "shaped/steel_lv_drill", "shaped/steel_ev_drill", "shaped/lv_power_unit_lv_cadmium_battery",
            "shaped/lv_magnet_lv_cadmium_battery", "shaped/portable_scanner_mv_lithium_battery",
            "shaped/crowbar_iron_red", "shaped/crowbar_steel_red");
    private final Map<Item, Set<NSSItem>> powerUnits = new HashMap<>();
    private final List<ItemStack> handTools = new ArrayList<>();

    @Override
    public String getName() {
        return "GregTechCraftedTools";
    }

    @Override
    public String getDescription() {
        return "Uses GregTech's tool and power unit recipes for EMC at the crafted battery capacity.";
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == RecipeType.CRAFTING || recipeType == RecipeType.SMITHING;
    }

    @Override
    public boolean handleRecipe(IMappingCollector<NormalizedSimpleStack, Long> mapper, Recipe<?> recipe,
                                RegistryAccess registries, INSSFakeGroupManager fakeGroupManager) {
        // The custom mapper has the full recipe set. Reserve these outputs from ProjectE's bare-item fallback.
        return isToolRecipe(recipe, registries);
    }

    @Override
    public List<Recipe<?>> getRecipes(RecipeManager recipeManager) {
        powerUnits.clear();
        handTools.clear();
        List<Recipe<?>> recipes = new ArrayList<>();
        recipeManager.getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(recipe -> {
                    boolean selected = isToolRecipe(recipe, RegistryAccess.EMPTY);
                    if (tracksRecipe(recipe.getId())) {
                        PEIntegration.LOGGER.info("[GT tool EMC] Recipe {} selected={} outputNBT={}", recipe.getId(),
                                selected, recipe.getResultItem(RegistryAccess.EMPTY).getTag());
                    }
                    return selected;
                }).forEach(recipes::add);
        for (Recipe<?> recipe : recipes) {
            ItemStack result = recipe.getResultItem(RegistryAccess.EMPTY);
            if (GregTechToolNBTProcessor.isPowerUnit(result.getItem())) {
                CompoundTag tag = GregTechToolNBTProcessor.craftedTag(result.getItem(), result.getTag());
                if (tag != null) {
                    powerUnits.computeIfAbsent(result.getItem(), ignored -> new LinkedHashSet<>())
                            .add(NSSItem.createItem(result.getItem(), tag));
                }
            } else if (GregTechToolNBTProcessor.isGregTechTool(result.getItem())
                    && !GregTechToolNBTProcessor.isElectricTool(result)) {
                ItemStack canonical = canonicalResult(result);
                if (!canonical.isEmpty()) {
                    handTools.add(canonical);
                }
            }
        }
        recipeManager.getAllRecipesFor(RecipeType.SMITHING).stream()
                .filter(recipe -> isToolRecipe(recipe, RegistryAccess.EMPTY)).forEach(recipes::add);
        return recipes;
    }

    private static boolean tracksRecipe(ResourceLocation id) {
        return id.getNamespace().equals("gtceu") && TRACKED_RECIPES.contains(id.getPath());
    }

    private static boolean isToolRecipe(Recipe<?> recipe, RegistryAccess registries) {
        if (!recipe.getId().getNamespace().equals("gtceu")
                || !(recipe.getClass() == ShapedRecipe.class || recipe instanceof ShapedEnergyTransferRecipe
                        || recipe instanceof SmithingTransformRecipe)) {
            return false;
        }
        ItemStack result = recipe.getResultItem(registries);
        if (GregTechToolNBTProcessor.isGregTechTool(result.getItem())) {
            return !GregTechToolNBTProcessor.isElectricTool(result) || recipe instanceof ShapedEnergyTransferRecipe;
        }
        return recipe instanceof ShapedEnergyTransferRecipe
                && GregTechToolNBTProcessor.hasCraftedCapacity(result.getItem());
    }

    @Override
    protected List<Ingredient> getIngredients(Recipe<?> recipe) {
        Item powerUnit = getPowerUnitIngredient(recipe);
        List<Ingredient> consumed = new ArrayList<>();
        int powerUnitSlots = 0;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.isEmpty()) {
                continue;
            }
            ItemStack[] stacks = ingredient.getItems();
            if (powerUnit != null && stacks.length == 1 && stacks[0].is(powerUnit)) {
                powerUnitSlots++;
            } else if (!isReusableTool(ingredient, stacks)) {
                consumed.add(ingredient);
            }
        }
        return powerUnit == null || powerUnitSlots == 1 ? consumed : List.of();
    }

    private static boolean isReusableTool(Ingredient ingredient, ItemStack[] stacks) {
        return stacks.length > 0 && (Arrays.stream(stacks).allMatch(
                stack -> GregTechToolNBTProcessor.isGregTechTool(stack.getItem()) && stack.hasCraftingRemainingItem())
                || GregTechToolCraftingMapper.hasReusableToolAlternative(ingredient));
    }

    private Item getPowerUnitIngredient(Recipe<?> recipe) {
        if (recipe instanceof ShapedEnergyTransferRecipe energyRecipe
                && GregTechToolNBTProcessor.isElectricTool(recipe.getResultItem(registryAccess))) {
            ItemStack[] sources = energyRecipe.getChargeIngredient().getItems();
            if (sources.length == 1 && GregTechToolNBTProcessor.isPowerUnit(sources[0].getItem())) {
                return sources[0].getItem();
            }
        }
        return null;
    }

    @Override
    protected ItemStack getResult(Recipe<?> recipe) {
        return canonicalResult(recipe.getResultItem(registryAccess));
    }

    @Override
    public NSSInput getInput(Recipe<?> recipe) {
        NSSInput input = super.getInput(recipe);
        if (tracksRecipe(recipe.getId())) {
            PEIntegration.LOGGER.info("[GT tool EMC] Conversion {} normalizedNBT={} accepted={} ingredients={}",
                    recipe.getId(), getResult(recipe).getTag(), input != null && input.successful,
                    input == null ? null : input.getMap());
        }
        return input;
    }

    private static ItemStack canonicalResult(ItemStack result) {
        CompoundTag tag = GregTechToolNBTProcessor.craftedTag(result.getItem(), result.getTag());
        if (tag == null) {
            return ItemStack.EMPTY;
        }
        ItemStack canonical = result.copy();
        canonical.setTag(tag);
        return canonical;
    }

    @Override
    public NSSOutput getOutput(Recipe<?> recipe) {
        ItemStack result = getResult(recipe);
        return result.isEmpty() ? null : new NSSOutput(result, true);
    }

    @Override
    public boolean convertRecipe(Recipe<?> recipe) {
        if (recipe instanceof SmithingTransformRecipe smithing) {
            return convertSmithing(smithing);
        }
        ItemStack result = getResult(recipe);
        if (result.isEmpty()) {
            return false;
        }
        if (!GregTechToolNBTProcessor.isElectricTool(result)) {
            return super.convertRecipe(recipe);
        }
        Set<NSSItem> variants = powerUnits.get(getPowerUnitIngredient(recipe));
        if (tracksRecipe(recipe.getId())) {
            PEIntegration.LOGGER.info("[GT tool EMC] Power unit variants for {}: {}", recipe.getId(), variants);
        }
        if (variants == null) {
            return false;
        }
        NSSInput input = getInput(recipe);
        if (input == null || !input.successful || input.getMap().isEmpty()) {
            return addConversionsAndReturn(input == null ? null : input.fakeGroupMap, false);
        }
        for (NSSItem powerUnit : variants) {
            CompoundTag tag = result.getTag().copy();
            tag.putLong(ToolHelper.MAX_CHARGE_KEY, powerUnit.getNBT().getLong(ToolHelper.MAX_CHARGE_KEY));
            Map<NormalizedSimpleStack, Integer> ingredients = new HashMap<>(input.getMap());
            ingredients.merge(powerUnit, 1, Integer::sum);
            mapper.addConversion(result.getCount(), NSSItem.createItem(result.getItem(), tag), ingredients);
        }
        return addConversionsAndReturn(input.fakeGroupMap, true);
    }

    private boolean convertSmithing(SmithingTransformRecipe recipe) {
        ItemStack template = new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
        ItemStack addition = new ItemStack(Items.NETHERITE_INGOT);
        if (!recipe.isTemplateIngredient(template) || !recipe.isAdditionIngredient(addition)) {
            return false;
        }
        boolean converted = false;
        for (ItemStack base : handTools) {
            if (!recipe.isBaseIngredient(base)) {
                continue;
            }
            ItemStack result = canonicalResult(recipe.assemble(
                    new SimpleContainer(template.copy(), base.copy(), addition.copy()), registryAccess));
            if (!result.isEmpty()) {
                IngredientMap<NormalizedSimpleStack> ingredients = new IngredientMap<>();
                ingredients.addIngredient(NSSItem.createItem(template), 1);
                ingredients.addIngredient(NSSItem.createItem(base.getItem(), base.getTag()), 1);
                ingredients.addIngredient(NSSItem.createItem(addition), 1);
                mapper.addConversion(result.getCount(), NSSItem.createItem(result.getItem(), result.getTag()),
                        ingredients.getMap());
                converted = true;
            }
        }
        return converted;
    }
}
