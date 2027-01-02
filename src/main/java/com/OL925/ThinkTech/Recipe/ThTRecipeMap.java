package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.Recipe.implosionGeneratorFlueRecipe.IMPLOSION_GENERATOR_BASIC_OUTPUT;
import static com.OL925.ThinkTech.gui.ThTUITexture.PICTURE_Implosion_Generator;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import gregtech.api.enums.Materials;
import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBackend;
import gregtech.api.recipe.RecipeMapBuilder;
import gregtech.api.recipe.maps.LargeNEIFrontend;
import gregtech.api.util.GTRecipeMapUtil;
import gregtech.nei.formatter.SimpleSpecialValueFormatter;

public class ThTRecipeMap {

    static {
        GTRecipeMapUtil.SPECIAL_VALUE_ALIASES.add(IMPLOSION_GENERATOR_BASIC_OUTPUT);
    }

    public static final RecipeMap<RecipeMapBackend> implosionGeneratorFuels = RecipeMapBuilder
        .of("tht.recipe.implosion_generator")
        .maxIO(0, 0, 1, 1)
        .minInputs(0, 1)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.implosion_generator"))
        .progressBar(PICTURE_Implosion_Generator)
        .progressBarPos(65, 16)
        .progressBarSize(44, 41)
        .build();

    public static final RecipeMap<RecipeMapBackend> CzochralskiSingleCrystalFurnace = RecipeMapBuilder
        .of("tht.recipe.CSCF")
        .maxIO(3, 2, 4, 1)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .frontend(LargeNEIFrontend::new)
        .build();

    public static final RecipeMap<RecipeMapBackend> GeneralChemicalFactory = RecipeMapBuilder
        .of("tht.recipe.SAF")
        .maxIO(12, 12, 9, 9)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiHandlerInfo(builder -> builder.setShiftY(8).setHeight(184))
        .frontend(LargeNEIFrontend::new)
        .build();

    public static final RecipeMap<RecipeMapBackend> Kiln = RecipeMapBuilder
        .of("tht.recipe.kiln")
        .maxIO(6, 6, 0, 0)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .frontend(LargeNEIFrontend::new)
        .build();

    public static final RecipeMap<RecipeMapBackend> NobleGasEnrichmentSystem = RecipeMapBuilder
        .of("tht.recipe.NGES")
        .maxIO(3, 0, 9, 9)
        .progressBar(GTUITextures.PROGRESSBAR_BATH)
        .frontend(LargeNEIFrontend::new)
        .build();

    public static final RecipeMap<RecipeMapBackend> DrillingRig = RecipeMapBuilder
        .of("tht.recipe.DR")
        .maxIO(3, 0, 3, 3)
        .minInputs(1, 1)
        .progressBar(GTUITextures.PROGRESSBAR_FISHING)
        .frontend(LargeNEIFrontend::new)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.machineLevel"))
        .build();

    public static final RecipeMap<RecipeMapBackend> RollToRollVacuumCoater = RecipeMapBuilder
        .of("tht.recipe.R2R")
        .maxIO(3, 1, 0, 0)
        .minInputs(3, 0)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.R2R.vacuum"))
        .build();

    public static final RecipeMap<RecipeMapBackend> ProjectionStepper = RecipeMapBuilder
        .of("tht.recipe.projection_stepper")
        .maxIO(2, 1, 0, 0)
        .minInputs(2, 0)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.Stepper.objective"))
        .build();

    public static final RecipeMap<RecipeMapBackend> MaskWriter = RecipeMapBuilder
        .of("tht.recipe.mask_writer")
        .maxIO(3, 1, 0, 0)
        .minInputs(3, 0)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.MaskWriter.column"))
        .build();

    public static final RecipeMap<RecipeMapBackend> MeltSpinner = RecipeMapBuilder
        .<RecipeMapBackend>of("tht.recipe.melt_spinner", properties -> new RecipeMapBackend(properties) {
            // Allow filtered hatches to accept optional coolant even though only the melt is a recipe input.
            @Override
            public boolean containsInput(Fluid fluid) {
                return fluid == FluidRegistry.getFluid("ic2coolant") || super.containsInput(fluid);
            }
        })
        .maxIO(0, 1, 1, 0)
        .minInputs(0, 1)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.MS.roller"))
        .build();

    public static final RecipeMap<RecipeMapBackend> FixedBedAdsorptionTower = RecipeMapBuilder
        .of("tht.recipe.FBAT")
        .maxIO(2, 2, 3, 3)
        .minInputs(1, 1)
        .progressBar(GTUITextures.PROGRESSBAR_BATH)
        .build();

    public static final RecipeMap<RecipeMapBackend> MultiEffectEvaporator = RecipeMapBuilder
        .<RecipeMapBackend>of("tht.recipe.MEE", properties -> new RecipeMapBackend(properties) {
            // 普通输入仓按配方表过滤流体，蒸汽由控制器单独扣除。
            @Override
            public boolean containsInput(Fluid fluid) {
                return fluid == Materials.Steam.mGas || super.containsInput(fluid);
            }
        })
        .maxIO(0, 3, 1, 2)
        .minInputs(0, 1)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.MEE.steam"))
        .build();

    public static final RecipeMap<RecipeMapBackend> Crucible = RecipeMapBuilder
        .of("tht.recipe.crucible")
        .maxIO(9, 3, 9, 6)
        .neiSpecialInfoFormatter(new SimpleSpecialValueFormatter("value.crucible_tier"))
        .progressBar(GTUITextures.PROGRESSBAR_ARROW_MULTIPLE)
        .neiHandlerInfo(builder -> builder.setShiftY(8).setHeight(166))
        .frontend(LargeNEIFrontend::new)
        .build();
}
