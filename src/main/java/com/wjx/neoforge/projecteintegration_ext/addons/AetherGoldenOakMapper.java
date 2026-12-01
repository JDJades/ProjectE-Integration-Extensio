package com.wjx.neoforge.projecteintegration_ext.addons;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NSSTag;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.config.CustomEMCParser;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.HashMap;
import java.util.Map;

// ProjectE collects lower-priority mappers later. Its default #minecraft:logs value otherwise replaces these prices.
@EMCMapper(requiredMods = "aether", priority = -1)
public final class AetherGoldenOakMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    @Override
    public String getName() {
        return "AetherGoldenOakMapper";
    }

    @Override
    public String getDescription() {
        return "Values Golden Oak logs and wood based on their maximum Golden Amber yield.";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> collector, CommentedFileConfig config,
                            ReloadableServerResources resources, RegistryAccess registryAccess, ResourceManager resourceManager) {
        Map<NormalizedSimpleStack, Long> values = new HashMap<>();
        // Fortune III can return eight 32-EMC amber and one 32-EMC Skyroot log. Four logs craft three wood.
        values.put(NSSItem.createItem(new ResourceLocation("aether", "golden_oak_log")), 288L);
        values.put(NSSItem.createItem(new ResourceLocation("aether", "golden_oak_wood")), 384L);

        if (config.getOrElse("enabledMappers.CustomEMCMapper", true)) {
            for (var entry : CustomEMCParser.currentEntries.entries) {
                if (entry.item instanceof NSSTag tag && tag.representsTag()) {
                    tag.forEachElement(values::remove);
                } else {
                    values.remove(entry.item);
                }
            }
        }

        values.forEach(collector::setValueBefore);
    }
}
