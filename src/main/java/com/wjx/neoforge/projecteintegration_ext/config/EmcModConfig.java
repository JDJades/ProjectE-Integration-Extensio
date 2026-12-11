package com.wjx.neoforge.projecteintegration_ext.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.ModFileScanData;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

public final class EmcModConfig {
    private static final String FILE_NAME = "projecteintegration_ext_enable_mod.toml";
    private static final String ADDON_PACKAGE = "com.wjx.neoforge.projecteintegration_ext.addons.";
    private static final List<String> SUPPORTED_MODS = List.of(
            "ae2", "aether", "alchemistry", "alexscaves", "allthemodium", "alltheores",
            "apocalypsenow", "apotheosis", "aquaculture", "ars_nouveau", "bloodmagic", "blue_skies", "bosses_of_mass_destruction", "botania",
            "call_of_drowner", "cataclysm", "celestial_artifacts", "chipped", "confluence", "corail_woodcutter", "crabbersdelight", "create", "culturaldelights", "draconicevolution",
            "elementalcraft", "enigmaticaddons", "enigmaticlegacy", "esoteric_spell", "evilcraft",
            "exnihilosequentia", "extendedcrafting", "faded_conquest_2", "fantasy_ending", "farmersdelight",
            "farmingforblockheads", "fruitsdelight", "goety", "grimoireofgaia", "gtceu", "hmag", "iceandfire", "immersiveengineering",
            "industrialforegoing", "irons_spellbooks", "l2hostility", "legendary_delicacies", "legendary_monsters", "lightmanscurrency", "malum", "meetyourfight",
            "minecraft", "mna", "mowziesmobs", "mynethersdelight", "mysticalagriculture",
            "naturesaura", "occultism", "pneumaticcraft", "projecteintegration_ext", "rechiseled",
            "soulsweapons", "spore", "tacz", "terra_equipment", "tetra", "teyvatdelight", "touhou_little_maid",
            "traveloptics", "vintagedelight", "wizard_terra_cuiros", "zombiekit"
    );

    // Mixins and ProjectE's discovery must use the same settings for the entire launch.
    private static final Set<String> DISABLED_MODS = loadDisabledMods();

    private EmcModConfig() {
    }

    public static boolean isEnabled(String modId) {
        return !DISABLED_MODS.contains(modId);
    }

    public static boolean hasDisabledMods() {
        return !DISABLED_MODS.isEmpty();
    }

    public static boolean isAddonEnabled(ModFileScanData.AnnotationData annotation, String modId) {
        return !annotation.clazz().getClassName().startsWith(ADDON_PACKAGE) || isEnabled(modId);
    }

    private static Set<String> loadDisabledMods() {
        Path file = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
        CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);
        if (!Files.notExists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                new TomlParser().parse(reader, config, ParsingMode.REPLACE);
            } catch (IOException e) {
                throw new IllegalStateException("Could not read " + file, e);
            }
        }

        Set<String> disabledMods = new HashSet<>();
        boolean changed = false;
        for (String modId : SUPPORTED_MODS) {
            String key = "mods." + modId;
            if (config.add(key, true)) {
                changed = true;
            } else if (config.get(key) instanceof Boolean enabled) {
                if (!enabled) {
                    disabledMods.add(modId);
                }
            } else {
                throw new IllegalArgumentException(file + " requires a boolean for " + key);
            }
        }

        if (changed) {
            config.setComment("mods", "Extensio EMC integrations by mod ID. Changes require a game or server restart.");
            config.setComment("mods.minecraft", "Extensio's Minecraft EMC adjustments.");
            config.setComment("mods.projecteintegration_ext", "Extensio's shared metal tag values.");
            save(file, config);
        }
        return Set.copyOf(disabledMods);
    }

    private static void save(Path file, CommentedConfig config) {
        try {
            Files.createDirectories(file.getParent());
            Path pending = Files.createTempFile(file.getParent(), FILE_NAME, ".tmp");
            try {
                new TomlWriter().write(config, pending, WritingMode.REPLACE);
                try {
                    Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(pending, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(pending);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + file, e);
        }
    }
}
