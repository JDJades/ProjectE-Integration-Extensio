package com.wjx.neoforge.projecteintegration_ext;

import com.wjx.neoforge.projecteintegration_ext.addons.goety.GoetyIntegration;
import com.wjx.neoforge.projecteintegration_ext.addons.minecraft.MinecraftIntegration;
import com.wjx.neoforge.projecteintegration_ext.api.recipe.PEIRecipeMapper;
import com.wjx.neoforge.projecteintegration_ext.config.EmcConfig;
import com.wjx.neoforge.projecteintegration_ext.config.EmcModConfig;
import moze_intel.projecte.config.ProjectEConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(PEIntegration.MODID)
public class PEIntegration {
    public static final String MODID = "projecteintegration_ext";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public PEIntegration() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EmcConfig.SPEC);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::enqueueIMC);
    }

    public static void debugLog(String msg, Object... args) {
        if (!FMLEnvironment.production || ProjectEConfig.common.debugLogging.get()) {
            LOGGER.info(msg, args);
        } else {
            LOGGER.debug(msg, args);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        PEIRecipeMapper.loadMappers();
    }

    private void enqueueIMC(InterModEnqueueEvent event) {
        if (EmcModConfig.isEnabled(MinecraftIntegration.MOD_ID)) {
            MinecraftIntegration.sendIMC();
        }
        if (EmcModConfig.isEnabled(GoetyIntegration.MOD_ID) && ModList.get().isLoaded(GoetyIntegration.MOD_ID)) {
            GoetyIntegration.sendIMC();
        }
    }
}
