package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static gregtech.api.enums.TierEU.*;
import static gregtech.api.util.GTOreDictUnificator.get;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.OL925.ThinkTech.common.MTE.ExposureCycle;
import com.OL925.ThinkTech.common.init.ThTList;
import com.OL925.ThinkTech.common.item.MaskLayout;

import bartworks.system.material.CircuitGeneration.CircuitWraps;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gtPlusPlus.core.material.MaterialsAlloy;

public final class ProjectionStepperRecipes {
    private static final int DIES_PER_STRIP = 512;
    private static final int STRIPS_PER_REEL = 16;
    private static final int PARTS_PER_WRAP = 16;
    private static final int WRAPS_PER_STRIP = DIES_PER_STRIP / PARTS_PER_WRAP;

    private ProjectionStepperRecipes() {}

    public static void register() {
        assemble(ProjectionStepper, RECIPE_IV, 40, Materials.SolderingAlloy.getMolten(576),
            ItemList.Hull_IV.get(1), vacuumEquipmentCasing.get(2), ItemList.Robot_Arm_IV.get(2),
            ItemList.Emitter_IV.get(1), ItemList.Sensor_IV.get(2), get(OrePrefixes.circuit, Materials.IV, 4));
        assemble(reticleStage, RECIPE_IV, 20, Materials.SolderingAlloy.getMolten(288),
            get(OrePrefixes.frameGt, Materials.Titanium, 1), get(OrePrefixes.plate, Materials.Invar, 4),
            get(OrePrefixes.screw, Materials.Titanium, 8), ItemList.Electric_Piston_IV.get(2),
            ItemList.Sensor_IV.get(1), get(OrePrefixes.circuit, Materials.IV, 1));
        assemble(illuminationIntegrator, RECIPE_IV, 20, Materials.SolderingAlloy.getMolten(288),
            vacuumEquipmentCasing.get(1), get(OrePrefixes.lens, Materials.Glass, 8),
            get(OrePrefixes.foil, Materials.Silver, 8), get(OrePrefixes.plate, Materials.Glass, 4),
            get(OrePrefixes.ring, Materials.Titanium, 4));
        assemble(mercuryLamp, RECIPE_IV, 20, Materials.Mercury.getFluid(1_000),
            vacuumEquipmentCasing.get(1), ItemList.Emitter_IV.get(1), get(OrePrefixes.wireFine, Materials.Tungsten, 16),
            get(OrePrefixes.lens, Materials.Glass, 2), get(OrePrefixes.foil, Materials.Aluminium, 8),
            get(OrePrefixes.circuit, Materials.IV, 1));
        assemble(enhancedMercuryLamp, RECIPE_LuV, 30, MaterialsAlloy.INDALLOY_140.getFluidStack(288),
            mercuryLamp.get(1), ItemList.Emitter_LuV.get(1), get(OrePrefixes.lens, Materials.Sapphire, 2),
            get(OrePrefixes.foil, Materials.Silver, 16), CORRUGATED_TITANIUM_TUBE.get(4),
            get(OrePrefixes.circuit, Materials.LuV, 1));
        assemble(highFluxMercuryLamp, RECIPE_ZPM, 40, MaterialsAlloy.INDALLOY_140.getFluidStack(576),
            enhancedMercuryLamp.get(1), ItemList.Emitter_ZPM.get(1), get(OrePrefixes.lens, Materials.Diamond, 2),
            ItemList.Electric_Pump_ZPM.get(1), PRECISION_MICROPORE_PLATE.get(4),
            get(OrePrefixes.circuit, Materials.ZPM, 1));
        assemble(projectionObjective, RECIPE_IV, 30, Materials.SolderingAlloy.getMolten(288),
            get(OrePrefixes.frameGt, Materials.Titanium, 1), get(OrePrefixes.lens, Materials.Glass, 8),
            get(OrePrefixes.ring, Materials.Invar, 8), get(OrePrefixes.foil, Materials.Gold, 4),
            ItemList.Sensor_IV.get(1), get(OrePrefixes.circuit, Materials.IV, 2));
        assemble(precisionObjective, RECIPE_LuV, 40, MaterialsAlloy.INDALLOY_140.getFluidStack(288),
            projectionObjective.get(1), get(OrePrefixes.lens, Materials.Sapphire, 8),
            get(OrePrefixes.ring, Materials.TungstenSteel, 8), get(OrePrefixes.foil, Materials.Platinum, 8),
            ItemList.Sensor_LuV.get(1), get(OrePrefixes.circuit, Materials.LuV, 2));
        assemble(wideFieldObjective, RECIPE_ZPM, 50, MaterialsAlloy.INDALLOY_140.getFluidStack(576),
            precisionObjective.get(1), get(OrePrefixes.lens, Materials.Diamond, 8),
            get(OrePrefixes.plate, Materials.Iridium, 4), get(OrePrefixes.foil, Materials.Platinum, 16),
            ItemList.Sensor_ZPM.get(1), get(OrePrefixes.circuit, Materials.ZPM, 2));

        for (MaskLayout layout : MaskLayout.values()) {
            for (int density = 1; density <= 3; density++) expose(layout, density);
        }
        // BartWorks populates the wrap ItemList entries in its own after-postload callback.
        GregTechAPI.sAfterGTPostload.add(() -> {
            packageStrips(TRANSISTOR_DIE_REEL, TRANSISTOR_DIE_STRIP, Materials.Tantalum, CircuitWraps.SMDTransistors);
            packageStrips(DIODE_DIE_REEL, DIODE_DIE_STRIP, Materials.Platinum, CircuitWraps.SMDDiodes);
        });
    }

    private static void assemble(ThTList part, long eut, int seconds, FluidStack fluid, ItemStack... inputs) {
        GTValues.RA.stdBuilder().itemInputs(inputs).fluidInputs(fluid).itemOutputs(part.get(1))
            .duration(seconds * 20).eut(eut).addTo(RecipeMaps.assemblerRecipes);
    }

    private static void expose(MaskLayout layout, int density) {
        // NEI shows the first wafer at IV with the lowest compatible objective, T1 drives and heads.
        int ticks = ExposureCycle.plan(density, 1, 1, 1, RECIPE_IV, false).duration;
        GTValues.RA.stdBuilder()
            .itemInputs(PWAFER.get(1), layout.mask(density).get(0))
            .itemOutputs(layout.wafer(density).get(1)).specialValue(density)
            .duration(ticks).eut(RECIPE_IV).addTo(ThTRecipeMap.ProjectionStepper);

        List<ItemStack> dies = new ArrayList<>();
        split(dies, layout.transistors(density), TRANSISTOR_DIE_REEL, TRANSISTOR_DIE_STRIP);
        split(dies, layout.diodes(density), DIODE_DIE_REEL, DIODE_DIE_STRIP);
        GTValues.RA.stdBuilder().itemInputs(layout.wafer(density).get(1))
            .fluidInputs(GTModHandler.getDistilledWater(1_000)).itemOutputs(dies.toArray(new ItemStack[0]))
            .duration(20 * 20).eut(RECIPE_IV).addTo(RecipeMaps.cutterRecipes);
    }

    // At most two output slots per product, even for the 288-strip pure diode wafer.
    private static void split(List<ItemStack> output, int dies, ThTList reel, ThTList strip) {
        if (dies % DIES_PER_STRIP != 0) throw new IllegalArgumentException("Partial die strip");
        int count = dies / DIES_PER_STRIP;
        if (count >= STRIPS_PER_REEL) output.add(reel.get(count / STRIPS_PER_REEL));
        if (count % STRIPS_PER_REEL != 0) output.add(strip.get(count % STRIPS_PER_REEL));
    }

    private static void packageStrips(ThTList reel, ThTList strip, Materials wire, CircuitWraps wrap) {
        GTValues.RA.stdBuilder().itemInputs(reel.get(1)).itemOutputs(strip.get(STRIPS_PER_REEL))
            .duration(20 * 2).eut(RECIPE_HV).addTo(RecipeMaps.unpackagerRecipes);
        // Lead wires, encapsulant and 72 L PE per GT wrap. The wafer already supplied the semiconductor dies.
        GTValues.RA.stdBuilder().itemInputs(strip.get(1), get(OrePrefixes.wireFine, wire, 32))
            .fluidInputs(Materials.Polyethylene.getMolten(576 + 72 * WRAPS_PER_STRIP))
            .itemOutputs(wrap.itemWrap.get(WRAPS_PER_STRIP)).duration(20 * 4).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);
        GTValues.RA.stdBuilder().itemInputs(wrap.itemWrap.get(1)).itemOutputs(wrap.itemSingle.get(PARTS_PER_WRAP))
            .duration(20).eut(RECIPE_LV).addTo(RecipeMaps.unpackagerRecipes);
    }
}
