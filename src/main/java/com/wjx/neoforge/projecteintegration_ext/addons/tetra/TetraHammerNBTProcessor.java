package com.wjx.neoforge.projecteintegration_ext.addons.tetra;

import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.nbt.INBTProcessor;
import moze_intel.projecte.api.nbt.NBTProcessor;
import moze_intel.projecte.emc.EMCMappingHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Map;

@NBTProcessor(requiredMods = "tetra")
public class TetraHammerNBTProcessor implements INBTProcessor {
    private static final ResourceLocation MODULAR_DOUBLE = new ResourceLocation("tetra", "modular_double");

    // ProjectE already maps the shaped recipes. Tetra replaces their template UUIDs when the player crafts them.
    private static final Map<String, String> RECIPE_UUIDS_BY_HEAD_MATERIAL = Map.of(
            "basic_hammer/acacia", "9503de92-046c-4d61-8afe-8c0d71c6afae",
            "basic_hammer/andesite", "aaed8d9d-8b15-48fe-a03e-de1ebe112080",
            "basic_hammer/birch", "166d477c-c7fe-4dc8-acee-aa5e431147d9",
            "basic_hammer/dark_oak", "fbed6076-3f87-4795-b49b-f47f313b7e4e",
            "basic_hammer/diorite", "03f82617-6e49-4351-ba56-a3a0f2166412",
            "basic_hammer/granite", "c2783bc8-6f22-4f62-b464-80cb96403556",
            "basic_hammer/jungle", "d21c5dc4-f5de-4829-b155-09408b49cfc3",
            "basic_hammer/oak", "926fb0d2-0e40-48e9-a933-06c552c8b0ed",
            "basic_hammer/spruce", "40f0dd62-4904-4846-9585-dcce1b5f32ab",
            "basic_hammer/stone", "78b6924d-3506-43be-a1e7-9ae990c38570"
    );

    @Override
    public String getName() {
        return "TetraBasicHammer";
    }

    @Override
    public String getDescription() {
        return "Matches an unmodified wooden mallet or stone hammer to its crafting recipe.";
    }

    @Override
    public boolean hasPersistentNBT() {
        return true;
    }

    @Override
    public long recalculateEMC(ItemInfo info, long currentEMC) {
        return currentEMC;
    }

    @Override
    public @Nullable CompoundTag getPersistentNBT(ItemInfo info) {
        if (!info.hasNBT() || !MODULAR_DOUBLE.equals(ForgeRegistries.ITEMS.getKey(info.getItem()))) {
            return null;
        }

        CompoundTag tag = info.getNBT();
        boolean hasZeroDamage = IntTag.valueOf(0).equals(tag.get("Damage"));
        String material = tag.getString("double/basic_hammer_left_material");
        String recipeUuid = RECIPE_UUIDS_BY_HEAD_MATERIAL.get(material);
        // The recipe has six module fields and an id. Any additional state other than zero damage is excluded.
        if (recipeUuid == null || tag.size() != (hasZeroDamage ? 8 : 7) || tag.getString("id").isEmpty()
                || !material.equals(tag.getString("double/basic_hammer_right_material"))
                || !"double/basic_hammer_left".equals(tag.getString("double/head_left"))
                || !"double/basic_hammer_right".equals(tag.getString("double/head_right"))
                || !"double/basic_handle".equals(tag.getString("double/handle"))
                || !"basic_handle/stick".equals(tag.getString("double/basic_handle_material"))) {
            return null;
        }

        CompoundTag recipeTag = tag.copy();
        recipeTag.putString("id", recipeUuid);
        recipeTag.remove("Damage");
        if (EMCMappingHandler.hasEmcValue(ItemInfo.fromItem(info.getItem(), recipeTag))) {
            return recipeTag;
        }

        recipeTag.putInt("Damage", 0);
        return EMCMappingHandler.hasEmcValue(ItemInfo.fromItem(info.getItem(), recipeTag)) ? recipeTag : null;
    }
}
