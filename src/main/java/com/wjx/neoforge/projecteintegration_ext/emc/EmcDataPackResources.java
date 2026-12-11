package com.wjx.neoforge.projecteintegration_ext.emc;

import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;

import java.io.InputStream;
import java.nio.file.Path;

public final class EmcDataPackResources extends PathPackResources {
    private static final String CONVERSIONS = "pe_custom_conversions/";
    private final IModFile modFile;

    public EmcDataPackResources(IModFile modFile) {
        super(modFile.getFileName(), true, modFile.getFilePath());
        this.modFile = modFile;
    }

    @Override
    protected Path resolve(String... paths) {
        return modFile.findResource(paths);
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
        return isEnabled(type, id) ? super.getResource(type, id) : null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        super.listResources(type, namespace, path, (id, resource) -> {
            if (isEnabled(type, id)) {
                output.accept(id, resource);
            }
        });
    }

    private static boolean isEnabled(PackType type, ResourceLocation id) {
        if (type != PackType.SERVER_DATA || !id.getPath().startsWith(CONVERSIONS)) {
            return true;
        }
        if (id.getNamespace().equals("gtceu")) {
            return EmcModConfig.isEnabled("gtceu") && ModList.get().isLoaded("gtceu");
        }

        // These files keep their existing resource locations so data packs can still override them.
        return switch (id.toString()) {
            case "projecteintegration_ext:pe_custom_conversions/elytra.json",
                    "projecteintegration_ext:pe_custom_conversions/experience_bottle.json",
                    "projecteintegration_ext:pe_custom_conversions/gold_nugget.json",
                    "projecteintegration_ext:pe_custom_conversions/milk_bucket.json",
                    "projecteintegration_ext:pe_custom_conversions/totem_of_undying.json",
                    "projecteintegration_ext:pe_custom_conversions/water.json" -> EmcModConfig.isEnabled("minecraft");
            case "cataclysm:pe_custom_conversions/traveloptics_materials.json" ->
                    EmcModConfig.isEnabled("cataclysm") && EmcModConfig.isEnabled("traveloptics");
            case "crabbersdelight:pe_custom_conversions/survival.json",
                    "projecte:pe_custom_conversions/defaults.json" ->
                    EmcModConfig.isEnabled("crabbersdelight") && ModList.get().isLoaded("crabbersdelight");
            case "culturaldelights:pe_custom_conversions/pickles.json" ->
                    EmcModConfig.isEnabled("culturaldelights") && ModList.get().isLoaded("culturaldelights")
                            && ModList.get().isLoaded("brewinandchewin");
            case "legendary_delicacies:pe_custom_conversions/survival.json" ->
                    EmcModConfig.isEnabled("legendary_delicacies") && ModList.get().isLoaded("legendary_delicacies");
            case "wizard_terra_cuiros:pe_custom_conversions/workshop_ingredients.json" ->
                    EmcModConfig.isEnabled("wizard_terra_cuiros") && ModList.get().isLoaded("wizard_terra_cuiros");
            default -> EmcModConfig.isEnabled(id.getNamespace());
        };
    }
}
