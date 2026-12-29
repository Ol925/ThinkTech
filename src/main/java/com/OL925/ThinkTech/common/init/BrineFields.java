package com.OL925.ThinkTech.common.init;

import net.minecraftforge.common.config.ConfigCategory;

import com.OL925.ThinkTech.common.Material.ThTMaterial;

import bartworks.system.material.Werkstoff;
import gregtech.GTMod;
import gregtech.api.objects.GTUODimension;
import gregtech.api.objects.GTUODimensionList;
import gregtech.api.util.GTConfig;

public final class BrineFields {

    private BrineFields() {}

    public static void register() {
        GTUODimensionList fields = GTMod.proxy.mUndergroundOil;
        GTUODimension overworld = fields.getDimensionList().get("0");
        if (overworld == null) return;

        for (ConfigCategory category : GTConfig.undergroundFluidsFile.getCategory("undergroundfluid").getChildren()) {
            if (!category.containsKey("Dimension") || !"0".equals(category.get("Dimension").getString())) continue;

            boolean changed = add(fields, overworld, category, ThTMaterial.chlorideBrine, 100, 500, 6);
            changed |= add(fields, overworld, category, ThTMaterial.sulfateBrine, 75, 350, 3);
            changed |= add(fields, overworld, category, ThTMaterial.carbonateBrine, 50, 200, 1);
            if (changed) {
                // GTUODimension caches the total weight in its constructor.
                fields.getDimensionList().put("0", new GTUODimension(category));
                fields.save();
            }
            return;
        }
    }

    private static boolean add(GTUODimensionList fields, GTUODimension dimension, ConfigCategory category,
        Werkstoff brine, int min, int max, int weight) {
        String name = brine.getFluidOrGas(1).getFluid().getName();
        if (dimension.getFluids().containsKey(name)) return false;
        fields.SetConfigValues(category.getName(), "0", name, name, min, max, weight, 5);
        return true;
    }
}
