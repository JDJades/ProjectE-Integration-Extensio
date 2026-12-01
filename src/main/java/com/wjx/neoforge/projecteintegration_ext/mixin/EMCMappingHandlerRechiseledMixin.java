package com.wjx.neoforge.projecteintegration_ext.mixin;

import com.wjx.neoforge.projecteintegration_ext.addons.RechiseledAddon;
import com.wjx.neoforge.projecteintegration_ext.config.EmcConfig;
import moze_intel.projecte.api.mapper.generator.IValueGenerator;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.EMCMappingHandler;
import moze_intel.projecte.shaded.org.apache.commons.math3.fraction.BigFraction;
import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EMCMappingHandler.class, remap = false)
public class EMCMappingHandlerRechiseledMixin {
    @ModifyArg(method = "map", at = @At(value = "INVOKE", target =
            "Lmoze_intel/projecte/emc/generator/BigFractionToLongGenerator;<init>(Lmoze_intel/projecte/api/mapper/generator/IValueGenerator;)V"),
            remap = false)
    private static IValueGenerator<NormalizedSimpleStack, BigFraction> projecteintegration_ext$addRechiseledValues(
            IValueGenerator<NormalizedSimpleStack, BigFraction> generator) {
        // Use the server's chiseling API when available. Modify the generated map before ProjectE drops zero values.
        var rechiseled = ModList.get().getModContainerById(RechiseledAddon.MOD_ID);
        if (rechiseled.isEmpty() || !EmcConfig.RECHISELED_EMC.get()
                || rechiseled.get().getModInfo().getVersion().compareTo(new DefaultArtifactVersion("1.2.6")) < 0) {
            return generator;
        }
        return RechiseledAddon.withChiselingValues(generator);
    }
}
