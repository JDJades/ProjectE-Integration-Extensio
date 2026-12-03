package com.wjx.neoforge.projecteintegration_ext.mixin;

import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import moze_intel.projecte.utils.AnnotationHelper;
import net.minecraftforge.forgespi.language.ModFileScanData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = AnnotationHelper.class, remap = false)
public class ProjectEAnnotationHelperMixin {
    @Inject(method = "checkRequiredMods", at = @At("HEAD"), cancellable = true)
    private static void projecteintegration_ext$checkAddonEnabled(ModFileScanData.AnnotationData annotation,
                                                                  CallbackInfoReturnable<Boolean> callback) {
        // ProjectE reads this metadata before Class.forName for recipe mappers, EMC mappers and NBT processors.
        if (annotation.annotationData().get("requiredMods") instanceof List<?> requiredMods) {
            for (Object mod : requiredMods) {
                if (mod instanceof String modId && !EmcModConfig.isAddonEnabled(annotation, modId)) {
                    callback.setReturnValue(false);
                    return;
                }
            }
        }
    }
}
