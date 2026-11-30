package com.wjx.neoforge.projecteintegration_ext.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EmcConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue PERSISTENT_NBT_EMC_FALLBACK;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        PERSISTENT_NBT_EMC_FALLBACK = builder
                .comment("Look up an item's persistent NBT before its bare item EMC when the exact NBT has no value.")
                .define("persistentNbtEmcFallback", true);
        SPEC = builder.build();
    }

    private EmcConfig() {
    }
}
