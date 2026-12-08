package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.gregtechceu.gtceu.config.ConfigHolder;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.IngredientMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Items;

@EMCMapper(requiredMods = "gtceu")
public final class GregTechLootEmcMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    @Override
    public String getName() {
        return "GregTechLoot";
    }

    @Override
    public String getDescription() {
        return "Values the GregTech Zero Point Module when GregTech adds it to jungle temple loot.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess,
                            ResourceManager resourceManager) {
        if (ConfigHolder.INSTANCE.worldgen.addLoot) {
            // The same jungle temple pool rolls one module at weight 1, or an average of two diamonds at weight 3.
            IngredientMap<NormalizedSimpleStack> ingredients = new IngredientMap<>();
            ingredients.addIngredient(NSSItem.createItem(Items.DIAMOND), 6);
            collector.addConversion(1, NSSItem.createItem(ResourceLocation.fromNamespaceAndPath("gtceu", "zero_point_module")),
                    ingredients.getMap());
        }
    }
}
