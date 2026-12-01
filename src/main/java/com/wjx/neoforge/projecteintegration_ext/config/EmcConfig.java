package com.wjx.neoforge.projecteintegration_ext.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EmcConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue PERSISTENT_NBT_EMC_FALLBACK;
    public static final ForgeConfigSpec.BooleanValue RECHISELED_EMC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        PERSISTENT_NBT_EMC_FALLBACK = builder
                .comment("Look up an item's persistent NBT before its bare item EMC when the exact NBT has no value.")
                .define("persistentNbtEmcFallback", true);
        RECHISELED_EMC = builder
                .comment("Derive EMC for Rechiseled blocks from the cheapest priced material in each chiseling recipe.")
                .define("rechiseledEmc", true);
        SPEC = builder.build();
    }

    private EmcConfig() {
    }
}
