package com.wjx.neoforge.projecteintegration_ext.addons;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.sammy.malum.common.item.impetus.ImpetusItem;
import com.sammy.malum.common.recipe.SpiritRepairRecipe;
import com.sammy.malum.registry.common.item.ItemRegistry;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFake;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EMCMapper(requiredMods = MalumAddon.MOD_ID)
public final class MalumMetallurgyMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    // ProjectE's standard ingot values, with Extensio's cobalt and zinc defaults.
    private static final Map<String, Long> INGOT_REFERENCES = Map.ofEntries(
            Map.entry("aluminum", 128L), Map.entry("cobalt", 412L), Map.entry("copper", 128L),
            Map.entry("gold", 2048L), Map.entry("iron", 256L), Map.entry("lead", 512L),
            Map.entry("nickel", 1024L), Map.entry("osmium", 512L), Map.entry("silver", 512L),
            Map.entry("tin", 256L), Map.entry("uranium", 4096L), Map.entry("zinc", 128L)
    );
    private static final Map<String, Item> WASHING_BYPRODUCTS = Map.of(
            "copper", Items.CLAY_BALL, "gold", Items.QUARTZ, "iron", Items.REDSTONE, "zinc", Items.GUNPOWDER
    );

    @Override
    public String getName() {
        return "MalumMetallurgyMapper";
    }

    @Override
    public String getDescription() {
        return "Values Malum metal nodes and cracked impetus, and values optional impetus when their ingot tag is empty.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
        RecipeManager recipes = resources.getRecipeManager();
        NSSFake.setCurrentNamespace(getName());
        try {
            ImpetusItem alchemical = ItemRegistry.ALCHEMICAL_IMPETUS.get();
            addCrackedConversion(collector, recipes, alchemical, "alchemical");

            for (var metal : INGOT_REFERENCES.entrySet()) {
                String name = metal.getKey();
                ResourceLocation impetusId = id(name + "_impetus");
                if (!(ForgeRegistries.ITEMS.getValue(impetusId) instanceof ImpetusItem impetus)) {
                    continue;
                }

                TagKey<Item> ingotTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ingots/" + name));
                NormalizedSimpleStack ingot = NSSItem.createTag(ingotTag);
                if (registryAccess.registryOrThrow(Registries.ITEM).getTag(ingotTag).map(tag -> tag.size() == 0).orElse(true)) {
                    ingot = NSSFake.create(name + "_ingot_reference");
                    collector.setValueBefore(ingot, metal.getValue());
                    addOptionalImpetusConversion(collector, recipes, name, impetus, alchemical, ingot);
                }

                addNodeConversion(collector, recipes, name, ingot);
                addCrackedConversion(collector, recipes, impetus, "metal");
            }
        } finally {
            NSSFake.resetNamespace();
        }
    }

    private static void addOptionalImpetusConversion(IMappingCollector<NormalizedSimpleStack, Long> collector,
                                                     RecipeManager recipes, String metal, ImpetusItem impetus,
                                                     ImpetusItem alchemical, NormalizedSimpleStack ingot) {
        if (recipes.byKey(id("impetus_creation_" + metal)).isPresent()
                || recipes.byKey(id("spirit_infusion/" + metal + "_impetus")).isPresent()) {
            return;
        }

        Map<NormalizedSimpleStack, Integer> cost = new HashMap<>();
        cost.put(ingot, 6);
        cost.put(NSSItem.createItem(alchemical), 1);
        cost.put(NSSItem.createTag(ResourceLocation.fromNamespaceAndPath("forge", "gunpowder")), 4);
        cost.put(NSSItem.createItem(ItemRegistry.CTHONIC_GOLD.get()), 1);
        cost.put(NSSItem.createItem(ItemRegistry.EARTHEN_SPIRIT.get()), 8);
        cost.put(NSSItem.createItem(ItemRegistry.INFERNAL_SPIRIT.get()), 8);
        collector.addConversion(1, NSSItem.createItem(impetus), cost);
    }

    private static void addNodeConversion(IMappingCollector<NormalizedSimpleStack, Long> collector,
                                          RecipeManager recipes, String metal, NormalizedSimpleStack ingot) {
        Map<NormalizedSimpleStack, Integer> recovery = new HashMap<>();
        recovery.put(ingot, 2); // Three nodes each smelt to six nuggets.
        Item byproduct = WASHING_BYPRODUCTS.get(metal);
        if (byproduct != null && recipes.byKey(id("create/washing/" + metal + "_node")).isPresent()) {
            recovery.put(NSSItem.createItem(byproduct), 3);
        }
        collector.addConversion(3, NSSItem.createItem(id(metal + "_node")), recovery);
    }

    private static void addCrackedConversion(IMappingCollector<NormalizedSimpleStack, Long> collector,
                                             RecipeManager recipes, ImpetusItem impetus, String restoration) {
        Item cracked = impetus.getCrackedVariant();
        if (!(recipes.byKey(id("spirit_crucible/repair/" + restoration + "_impetus_restoration")).orElse(null)
                instanceof SpiritRepairRecipe repair) || !repair.inputs.contains(cracked)) {
            return;
        }

        List<NSSItem> materials = Arrays.stream(repair.repairMaterial.ingredient.getItems())
                .filter(stack -> !stack.isEmpty())
                .map(NSSItem::createItem)
                .distinct()
                .toList();
        if (materials.isEmpty()) {
            return;
        }

        NormalizedSimpleStack repairMaterial = materials.get(0);
        if (materials.size() > 1) {
            repairMaterial = NSSFake.create(restoration + "_repair_material");
            for (NSSItem material : materials) {
                collector.addConversion(1, repairMaterial, Collections.singletonMap(material, 1));
            }
        }

        // A cracked impetus retains the fresh item's value minus what the Crucible consumes to restore it.
        Map<NormalizedSimpleStack, Integer> remaining = new HashMap<>();
        remaining.put(NSSItem.createItem(impetus), 1);
        remaining.merge(repairMaterial, -repair.repairMaterial.count, Integer::sum);
        repair.spirits.forEach(spirit -> remaining.merge(NSSItem.createItem(spirit.getItem()), -spirit.count, Integer::sum));
        collector.addConversion(1, NSSItem.createItem(cracked), remaining);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MalumAddon.MOD_ID, path);
    }
}
