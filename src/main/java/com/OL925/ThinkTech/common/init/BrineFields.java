package com.OL925.ThinkTech.common.init;

import net.minecraftforge.common.config.ConfigCategory;

import com.OL925.ThinkTech.Config.Config;
import com.OL925.ThinkTech.ThinkTech;
import com.OL925.ThinkTech.common.Material.ThTMaterial;

import bartworks.system.material.Werkstoff;
import gregtech.GTMod;
import gregtech.api.objects.GTUODimension;
import gregtech.api.objects.GTUODimensionList;
import gregtech.api.objects.GTUOFluid;
import gregtech.api.util.GTConfig;

public final class BrineFields {

    private BrineFields() {}

    public static void register() {
        GTUODimensionList fields = GTMod.proxy.mUndergroundOil;
        GTUODimension overworld = fields.getDimensionList().get("0");
        if (overworld == null) return;

        for (ConfigCategory category : GTConfig.undergroundFluidsFile.getCategory("undergroundfluid").getChildren()) {
            if (!category.containsKey("Dimension") || !"0".equals(category.get("Dimension").getString())) continue;

            boolean changed = apply(fields, overworld, category, ThTMaterial.chlorideBrine, 100, 500, Config.chlorideBrineWeight);
            changed |= apply(fields, overworld, category, ThTMaterial.sulfateBrine, 75, 350, Config.sulfateBrineWeight);
            changed |= apply(fields, overworld, category, ThTMaterial.carbonateBrine, 50, 200, Config.carbonateBrineWeight);
            if (changed) {
                // GTUODimension caches the total weight in its constructor.
                fields.getDimensionList().put("0", new GTUODimension(category));
                fields.save();
            }
            return;
        }
    }

    private static boolean apply(GTUODimensionList fields, GTUODimension dimension, ConfigCategory category,
        Werkstoff brine, int min, int max, int weight) {
        String name = brine.getFluidOrGas(1).getFluid().getName();
        int desired = Config.enableBrineFields ? weight : 0;
        GTUOFluid existing = dimension.getFluids().get(name);
        if (existing == null) {
            if (desired == 0) return false;
            fields.SetConfigValues(category.getName(), "0", name, name, min, max, desired, 5);
            return true;
        }
        if (desired > 0 && existing.Chance == desired) return false;
        if (!Config.syncExistingBrineFields) {
            ThinkTech.LOG.warn("Keeping {} (Chance={}) in UndergroundFluids.cfg. Back up saves and config before "
                + "setting syncExistingBrineFields=true to {}.", name, existing.Chance,
                desired == 0 ? "remove it" : "set Chance=" + desired);
            return false;
        }
        // Match the registry, not the category label: pack authors can rename categories.
        for (ConfigCategory entry : category.getChildren()) {
            if (!entry.containsKey("Registry") || !name.equals(entry.get("Registry").getString())) continue;
            if (desired == 0) GTConfig.undergroundFluidsFile.removeCategory(entry);
            else GTConfig.undergroundFluidsFile.get(entry.getQualifiedName(), "Chance", desired).set(desired);
            ThinkTech.LOG.info("Updated Overworld {}: Chance={} -> {}", name, existing.Chance, desired);
            return true;
        }
        return false;
    }
}
