package com.wjx.neoforge.projecteintegration_ext.mixin;

import com.wjx.neoforge.projecteintegration_ext.PEIntegration;
import com.wjx.neoforge.projecteintegration_ext.emc.EmcDataPackResources;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.resource.PathPackResources;
import net.minecraftforge.resource.ResourcePackLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ResourcePackLoader.class, remap = false)
public class ResourcePackLoaderMixin {
    @Inject(method = "createPackForMod", at = @At("HEAD"), cancellable = true)
    private static void projecteintegration_ext$filterEmcData(IModFileInfo modFile,
                                                              CallbackInfoReturnable<PathPackResources> callback) {
        if (modFile.getMods().stream().anyMatch(mod -> PEIntegration.MODID.equals(mod.getModId()))) {
            callback.setReturnValue(new EmcDataPackResources(modFile.getFile()));
        }
    }
}
