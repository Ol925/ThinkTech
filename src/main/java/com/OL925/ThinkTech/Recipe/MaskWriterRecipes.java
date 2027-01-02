package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static gregtech.api.enums.TierEU.*;
import static gregtech.api.util.GTOreDictUnificator.get;

import net.minecraft.item.ItemStack;

import com.OL925.ThinkTech.common.Material.ThTMaterial;
import com.OL925.ThinkTech.common.item.MaskLayout;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gtPlusPlus.core.material.MaterialsAlloy;

public final class MaskWriterRecipes {
    private MaskWriterRecipes() {}

    public static void register() {
        GTValues.RA.stdBuilder()
            .itemInputs(vacuumEquipmentCasing.get(1), ItemList.Emitter_IV.get(1),
                get(OrePrefixes.wireFine, Materials.Tungsten, 16), get(OrePrefixes.plate, Materials.Molybdenum, 4),
                get(OrePrefixes.ring, Materials.Titanium, 4), get(OrePrefixes.circuit, Materials.IV, 2))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(electronGun.get(1))
            .duration(20 * 30).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(vacuumEquipmentCasing.get(1), ItemList.Sensor_IV.get(1), AMORPHOUS_CORE.get(4),
                get(OrePrefixes.wireGt01, Materials.AnnealedCopper, 32), PRECISION_MICROPORE_PLATE.get(2),
                get(OrePrefixes.circuit, Materials.IV, 2))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(basicColumn.get(1))
            .duration(20 * 30).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(basicColumn.get(1), ItemList.Sensor_LuV.get(1), NANOCRYSTALLINE_CORE.get(4),
                get(OrePrefixes.wireFine, Materials.Silver, 64), MAGNETIC_SHIELD.get(4),
                get(OrePrefixes.circuit, Materials.LuV, 2))
            .fluidInputs(MaterialsAlloy.INDALLOY_140.getFluidStack(576))
            .itemOutputs(precisionColumn.get(1))
            .duration(20 * 45).eut(RECIPE_LuV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Hull_IV.get(1), vacuumEquipmentCasing.get(2), ItemList.Robot_Arm_IV.get(2),
                ItemList.Sensor_IV.get(2), ItemList.Tool_DataStick.get(2), get(OrePrefixes.circuit, Materials.IV, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(MaskWriter.get(1))
            .duration(20 * 40).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        // Separate coated glass blanks keep this line independent of wafer processing and GT beamline masks.
        GTValues.RA.stdBuilder()
            .itemInputs(get(OrePrefixes.plate, Materials.Glass, 1), get(OrePrefixes.foil, Materials.Chrome, 2))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(250))
            .itemOutputs(MASK_BLANK.get(1))
            .duration(20 * 10).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        layout(MaskLayout.TRANSISTOR, 1, ItemList.Circuit_Parts_TransistorSMD.get(4));
        layout(MaskLayout.DIODE, 2, ItemList.Circuit_Parts_DiodeSMD.get(4));
        layout(MaskLayout.MIXED, 3, ItemList.Circuit_Parts_TransistorSMD.get(4), ItemList.Circuit_Parts_DiodeSMD.get(1));

        for (MaskLayout layout : MaskLayout.values()) {
            GTValues.RA.stdBuilder()
                .itemInputs(MASK_BLANK.get(1), layout.data.get(0))
                .itemOutputs(layout.d1.get(1))
                .duration(20 * 30).eut(RECIPE_IV).addTo(RecipeMaps.laserEngraverRecipes);
            GTValues.RA.stdBuilder()
                .itemInputs(MASK_BLANK.get(1), layout.data.get(0)).circuit(2)
                .itemOutputs(layout.d2.get(1)).specialValue(1)
                .duration(20 * 60).eut(RECIPE_IV).addTo(ThTRecipeMap.MaskWriter);
            GTValues.RA.stdBuilder()
                .itemInputs(MASK_BLANK.get(1), layout.data.get(0)).circuit(3)
                .itemOutputs(layout.d3.get(1)).specialValue(2)
                .duration(20 * 90).eut(RECIPE_LuV).addTo(ThTRecipeMap.MaskWriter);
        }
    }

    private static void layout(MaskLayout layout, int circuit, ItemStack... samples) {
        ItemStack[] parts = new ItemStack[samples.length + 1];
        parts[0] = ItemList.Tool_DataStick.get(1);
        System.arraycopy(samples, 0, parts, 1, samples.length);
        GTValues.RA.stdBuilder().itemInputs(parts).circuit(circuit)
            .itemOutputs(layout.data.get(1))
            .duration(20 * 10).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);
    }
}
