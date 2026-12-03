package com.wjx.neoforge.projecteintegration_ext.mixin;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import moze_intel.projecte.emc.EMCMappingHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EMCMappingHandler.class, remap = false)
public class ProjectEEmcCacheMixin {
    @Inject(method = "getOrSetDefault", at = @At("RETURN"), cancellable = true)
    private static void projecteintegration_ext$skipPregeneratedEmc(CommentedFileConfig config, String key,
                                                                  String comment, Object defaultValue,
                                                                  CallbackInfoReturnable<Object> callback) {
        // ProjectE uses this option for both reading and writing the same installation-wide cache.
        if ("general.pregenerate".equals(key) && EmcModConfig.hasDisabledMods()) {
            callback.setReturnValue(false);
        }
    }
}
