package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.LampBlockItem;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.common.block.LampBlock;
import com.gregtechceu.gtceu.common.recipe.condition.CleanroomCondition;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.ARecipeTypeMapper;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSInput;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.nss.NSSOutput;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RecipeTypeMapper(requiredMods = "gtceu")
public class GregTechRecipeMapper extends ARecipeTypeMapper<GTRecipe> {
    private static final boolean HAS_RECIPE_CATEGORIES = hasRecipeCategories();
    private static final ResourceLocation ASSEMBLER = ResourceLocation.fromNamespaceAndPath("gtceu", "assembler");
    private static final ResourceLocation HELIUM = ResourceLocation.fromNamespaceAndPath("gtceu", "helium");
    private static final ResourceLocation LIQUID_HELIUM = ResourceLocation.fromNamespaceAndPath("gtceu", "liquid_helium");
    private static final ResourceLocation MATCHBOX_RECIPE = ResourceLocation.fromNamespaceAndPath("gtceu", "packer/matchbox");
    private static final ResourceLocation PACKER = ResourceLocation.fromNamespaceAndPath("gtceu", "packer");
    private static final ResourceLocation TURBINE_ROTOR = ResourceLocation.fromNamespaceAndPath("gtceu", "turbine_rotor");
    private static final Map<ResourceLocation, ResourceLocation> DYNAMITE_FEEDSTOCKS = Map.of(
            ResourceLocation.fromNamespaceAndPath("gtceu", "chemical_reactor/glycerol_from_seed_oil_methanol"),
            ResourceLocation.fromNamespaceAndPath("gtceu", "glycerol"),
            ResourceLocation.fromNamespaceAndPath("gtceu", "chemical_reactor/glyceryl_trinitrate"),
            ResourceLocation.fromNamespaceAndPath("gtceu", "glyceryl_trinitrate"));
    private static final Set<String> PROCESSING_TYPES = Set.of(
            "alloy_blast_smelter", "alloy_smelter", "assembler", "assembly_line", "autoclave", "bender",
            "brewery", "canner", "centrifuge", "chemical_bath", "chemical_reactor", "circuit_assembler", "coke_oven",
            "compressor", "cracker", "cutter", "distillation_tower", "distillery", "electric_blast_furnace",
            "electrolyzer", "extractor", "extruder", "fermenter", "fluid_heater", "fluid_solidifier",
            "forge_hammer", "forming_press",
            "implosion_compressor", "large_chemical_reactor", "laser_engraver", "lathe", "macerator", "mixer",
            "ore_washer", "polarizer", "primitive_blast_furnace", "sifter", "thermal_centrifuge",
            "vacuum_freezer", "wiremill"
    );

    @Override
    public String getName() {
        return "GregTechRecipes";
    }

    @Override
    public String getDescription() {
        return "Calculates EMC from GregTech processing recipes with one guaranteed product.";
    }

    private static boolean hasRecipeCategories() {
        try {
            GTRecipe.class.getField("recipeCategory");
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        }
    }

    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType instanceof GTRecipeType type && type.registryName.getNamespace().equals("gtceu")
                && (PROCESSING_TYPES.contains(type.registryName.getPath()) || PACKER.equals(type.registryName));
    }

    @Override
    public boolean convertRecipe(GTRecipe recipe) {
        if (!canHandle(recipe.getType())
                || (PACKER.equals(recipe.recipeType.registryName) && !MATCHBOX_RECIPE.equals(recipe.getId()))
                || isRecycling(recipe)
                || !recipe.ingredientActions.isEmpty()
                // An assembly line's research data gates the recipe without being consumed.
                || !recipe.conditions.stream().allMatch(condition -> condition instanceof CleanroomCondition
                        || (recipe.recipeType.registryName.getPath().equals("assembly_line")
                                && condition instanceof ResearchCondition))
                || !recipe.tickInputs.keySet().stream().allMatch(capability -> capability == EURecipeCapability.CAP)
                || !recipe.tickOutputs.isEmpty()
                || !recipe.inputs.keySet().stream().allMatch(GregTechRecipeMapper::isMaterial)
                || !recipe.outputs.keySet().stream().allMatch(GregTechRecipeMapper::isMaterial)) {
            return false;
        }

        NSSOutput output = getOutput(recipe);
        if (output == null) {
            return false;
        }
        NSSInput input = getInput(recipe);
        if (!input.successful || input.getMap().isEmpty()) {
            return addConversionsAndReturn(input.fakeGroupMap, false);
        }
        mapper.addConversion(output.amount, output.nss, input.getMap());
        return addConversionsAndReturn(input.fakeGroupMap, true);
    }

    @Override
    public NSSOutput getOutput(GTRecipe recipe) {
        List<Content> items = guaranteed(recipe.getOutputContents(ItemRecipeCapability.CAP));
        List<Content> fluids = guaranteed(recipe.getOutputContents(FluidRecipeCapability.CAP));
        if (items.isEmpty() && fluids.size() == 2) {
            // Assign each batch's input cost to the fluid needed downstream for the in-game dynamite recipe.
            ResourceLocation pricedFluid = DYNAMITE_FEEDSTOCKS.get(recipe.getId());
            if (pricedFluid != null) {
                return fluids.stream().filter(content -> isFluid(content, pricedFluid)).findFirst()
                        .map(content -> getFluidOutput(content.content)).orElse(null);
            }
        }
        // Charge the full input cost to the guaranteed product. Leave random byproducts out of the map.
        if (items.size() + fluids.size() != 1 && !returnsHeliumCoolant(recipe, items, fluids)) {
            return null;
        }
        if (!items.isEmpty()) {
            return getItemOutput(recipe, items.get(0).content);
        }
        return getFluidOutput(fluids.get(0).content);
    }

    private static NSSOutput getFluidOutput(Object content) {
        var ingredient = GregTechFluidIngredient.from(content);
        if (ingredient != null && ingredient.stacks().length == 1 && !ingredient.stacks()[0].isEmpty()) {
            return new NSSOutput(ingredient.amount(), NSSFluid.createFluid(ingredient.stacks()[0]));
        }
        return null;
    }

    private static boolean isRecycling(GTRecipe recipe) {
        String path = recipe.getId().getPath();
        if (path.endsWith("_recycling")) {
            return true;
        }
        if (HAS_RECIPE_CATEGORIES) {
            return recipe.recipeCategory != null && recipe.recipeCategory.registryKey.getPath().endsWith("_recycling");
        }
        // GTCEu 1.4.4 identifies generated recycling recipes by their IDs.
        String name = path.substring(path.lastIndexOf('/') + 1);
        return switch (recipe.recipeType.registryName.getPath()) {
            case "macerator" -> name.startsWith("macerate_");
            case "extractor" -> name.startsWith("extract_");
            case "arc_furnace" -> name.startsWith("arc_");
            default -> false;
        };
    }

    private static NSSOutput getItemOutput(GTRecipe recipe, Object content) {
        if (!(content instanceof Ingredient ingredient)) {
            return null;
        }
        boolean exactAssemblerOutput = ASSEMBLER.equals(recipe.recipeType.registryName)
                && ingredient instanceof SizedIngredient sized && sized.getInner() instanceof StrictNBTIngredient;
        if (!exactAssemblerOutput && !isFixedItem(ingredient)) {
            return null;
        }
        ItemStack[] stacks = ingredient.getItems();
        if (stacks.length != 1 || stacks[0].isEmpty()) {
            return null;
        }
        ItemStack stack = stacks[0];
        if (exactAssemblerOutput) {
            return hasSupportedAssemblerTag(stack) ? new NSSOutput(stack, true) : null;
        }
        return stack.hasTag() ? null : new NSSOutput(stack);
    }

    private static boolean hasSupportedAssemblerTag(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (tag == null || id == null || !ASSEMBLER.getNamespace().equals(id.getNamespace())) {
            return false;
        }
        if (stack.getItem() instanceof LampBlockItem) {
            return tag.size() == 3 && isBooleanTag(tag, LampBlock.TAG_BLOOM)
                    && isBooleanTag(tag, LampBlock.TAG_INVERTED) && isBooleanTag(tag, LampBlock.TAG_LIT);
        }
        if (!TURBINE_ROTOR.equals(id) || tag.size() != 1 || !tag.contains("GT.PartStats", Tag.TAG_COMPOUND)) {
            return false;
        }
        CompoundTag partStats = tag.getCompound("GT.PartStats");
        if (partStats.size() != 1 || !partStats.contains("Material", Tag.TAG_STRING)) {
            return false;
        }
        String materialName = partStats.getString("Material");
        ResourceLocation materialId = ResourceLocation.tryParse(materialName);
        if (materialId == null || !materialName.equals(materialId.toString())) {
            return false;
        }
        Material material = GTCEuAPI.materialManager.getMaterial(materialName);
        return material != null && materialId.equals(material.getResourceLocation())
                && material.hasProperty(PropertyKey.INGOT) && hasTurbineBladeRecipe(material);
    }

    private static boolean hasTurbineBladeRecipe(Material material) {
        try {
            return material.shouldGenerateRecipesFor(TagPrefix.turbineBlade);
        } catch (NoSuchMethodError ignored) {
            return !material.hasFlag(MaterialFlags.NO_UNIFICATION)
                    && !ChemicalHelper.get(TagPrefix.turbineBlade, material).isEmpty();
        }
    }

    private static boolean isBooleanTag(CompoundTag tag, String key) {
        if (!tag.contains(key, Tag.TAG_BYTE)) {
            return false;
        }
        byte value = tag.getByte(key);
        return value == 0 || value == 1;
    }

    private static boolean returnsHeliumCoolant(GTRecipe recipe, List<Content> items, List<Content> fluids) {
        return recipe.recipeType.registryName.getPath().equals("vacuum_freezer") && items.size() == 1
                && fluids.size() == 1 && isFluid(fluids.get(0), HELIUM)
                && recipe.getInputContents(FluidRecipeCapability.CAP).stream()
                        .anyMatch(content -> isGuaranteed(content) && isFluid(content, LIQUID_HELIUM));
    }

    private static boolean isFluid(Content content, ResourceLocation id) {
        var ingredient = GregTechFluidIngredient.from(content.content);
        return ingredient != null && ingredient.stacks().length == 1
                && id.equals(ForgeRegistries.FLUIDS.getKey(ingredient.stacks()[0].getFluid()));
    }

    @Override
    public NSSInput getInput(GTRecipe recipe) {
        NSSInput input = new NSSInput(new IngredientMap<>(), true);
        for (Content content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            // GT uses chance zero for reusable molds, lenses and circuit settings.
            if (!isReusable(content) && (!isGuaranteed(content) || !addItem(content.content, input))) {
                return new NSSInput(input.ingredientMap, input.fakeGroupMap, false);
            }
        }
        for (Content content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            if (isReusable(content)) {
                continue;
            }
            var ingredient = isGuaranteed(content) ? GregTechFluidIngredient.from(content.content) : null;
            if (ingredient == null || !convertFluidIngredient(ingredient.amount(),
                    Arrays.asList(ingredient.stacks()), input.ingredientMap, input.fakeGroupMap)) {
                return new NSSInput(input.ingredientMap, input.fakeGroupMap, false);
            }
        }
        return input;
    }

    private boolean addItem(Object content, NSSInput input) {
        if (!(content instanceof Ingredient ingredient) || !isFixedItem(ingredient)) {
            return false;
        }
        ItemStack[] stacks = ingredient.getItems();
        if (stacks.length == 0) {
            return false;
        }
        int amount = stacks[0].getCount();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty() || stack.getCount() != amount || stack.hasTag()
                    || stack.getItem().hasCraftingRemainingItem(stack)) {
                return false;
            }
        }
        Ingredient alternatives = Ingredient.of(Arrays.stream(stacks).map(stack -> stack.copyWithCount(1)));
        return convertIngredient(amount, alternatives, input.ingredientMap, input.fakeGroupMap);
    }

    private static boolean isFixedItem(Ingredient ingredient) {
        if (ingredient instanceof SizedIngredient sized) {
            return isFixedItem(sized.getInner());
        }
        return !(ingredient instanceof IntProviderIngredient) && ingredient.isSimple();
    }

    private static boolean isMaterial(RecipeCapability<?> capability) {
        return capability == ItemRecipeCapability.CAP || capability == FluidRecipeCapability.CAP;
    }

    private static List<Content> guaranteed(List<Content> contents) {
        return contents.stream().filter(GregTechRecipeMapper::isGuaranteed).toList();
    }

    private static boolean isGuaranteed(Content content) {
        return content.chance >= content.maxChance;
    }

    private static boolean isReusable(Content content) {
        return content.chance == 0 && content.maxChance > 0 && content.tierChanceBoost <= 0;
    }
}
