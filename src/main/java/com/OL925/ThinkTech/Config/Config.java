package com.OL925.ThinkTech.Config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    public static String greeting = "Hello World";
    public static boolean enableBrineFields = false;
    public static boolean syncExistingBrineFields = false;
    public static int chlorideBrineWeight = 15;
    public static int sulfateBrineWeight = 7;
    public static int carbonateBrineWeight = 3;
    public static boolean simpleMeltSpinner;

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        greeting = configuration.getString("greeting", Configuration.CATEGORY_GENERAL, greeting, "How shall I greet?");

        simpleMeltSpinner = configuration.getBoolean("simpleMeltSpinner", "client", false,
            "Reduce melt spinner detail. Skip drive gears, moving reflections and coolant pulses.");

        enableBrineFields = configuration.getBoolean(
            "enableBrineFields",
            "brine_fields",
            false,
            "Add missing Overworld brine fields to GregTech/UndergroundFluids.cfg. Existing entries are preserved "
                + "unless syncExistingBrineFields is enabled. Changes may shift old oil fields. The Drilling Rig is unaffected.");
        syncExistingBrineFields = configuration.getBoolean(
            "syncExistingBrineFields",
            "brine_fields",
            false,
            "Back up UndergroundFluids.cfg and saves first! On each startup, update existing ThinkTech brine weights "
                + "when enableBrineFields is true (zero removes that brine). If enableBrineFields is false, remove all "
                + "three brine entries. Disable sync after migration to preserve manual changes.");
        chlorideBrineWeight = brineWeight(configuration, "chlorideBrineWeight", 15);
        sulfateBrineWeight = brineWeight(configuration, "sulfateBrineWeight", 7);
        carbonateBrineWeight = brineWeight(configuration, "carbonateBrineWeight", 3);

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static int brineWeight(Configuration configuration, String key, int defaultWeight) {
        return configuration.getInt(key, "brine_fields", defaultWeight, 0, 1000,
            "Weight for new fields or explicit sync. Zero skips registration. Defaults 15+7+3 plus standard oil "
                + "weight 100 total 125, dividing GT's 1000 draw range evenly.");
    }
}
