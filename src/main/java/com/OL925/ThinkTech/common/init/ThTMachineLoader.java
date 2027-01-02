package com.OL925.ThinkTech.common.init;

import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import com.OL925.ThinkTech.common.MTE.*;
import com.OL925.ThinkTech.common.hatch.ThT_HatchFuelBus;
import net.minecraft.item.ItemStack;

public class ThTMachineLoader {

    public static ItemStack ExplosiveGenerator;
    public static ItemStack CzochralskiSingleCrystalFurnace;
    public static ItemStack GeneralFactory;
    public static ItemStack Kiln;
    public static ItemStack NobleGasEnrichmentSystem;
    public static ItemStack DrillingRig;
    public static ItemStack SteelCrucible;
    public static ItemStack FuelInputBus;
    public static ItemStack InvarCrucible;
    public static ItemStack StainlessCrucible;
    public static ItemStack TitaniumCrucible;
    public static ItemStack TungstenSteelCrucible;
    public static ItemStack ThermalDrill;
    public static ItemStack ThT50DF;
    public static ItemStack MultiEffectEvaporator;
    public static ItemStack FixedBedAdsorptionTower;
    public static ItemStack RollToRollVacuumCoater;
    public static ItemStack MeltSpinner;
    public static ItemStack MaskWriter;
    public static ItemStack ProjectionStepper;

    public static void loadMachine() {
        ExplosiveGenerator = new ThT_ImplosionGenerator(
            27000,
            "NameThTImplosionGenerator",
            translateToLocalFormatted("mte.ImplosionGenerator")).getStackForm(1);
        ThTList.ExplosiveGenerator.set(ExplosiveGenerator);

        CzochralskiSingleCrystalFurnace = new ThT_CzochralskiSingleCrystalFurnace(
            27001,
            "NameIndustrialVaporDeposition",
            translateToLocalFormatted("mte.CSCF")).getStackForm(1);
        ThTList.CzochralskiSingleCrystalFurnace.set(CzochralskiSingleCrystalFurnace);

        GeneralFactory = new ThT_GeneralChemicalFactory(
            27002,
            "NameGeneralFactory",
            translateToLocalFormatted("mte.SAF")).getStackForm(1);
        ThTList.GeneralFactory.set(GeneralFactory);

        Kiln = new ThT_Kiln(
            27003,
            "NameKiln",
            translateToLocalFormatted("mte.kiln")).getStackForm(1);
        ThTList.Kiln.set(Kiln);

        NobleGasEnrichmentSystem = new ThT_NobleGasEnrichmentSystem(
            27004,
            "NameNobleGasEnrichmentSystem",
            translateToLocalFormatted("mte.NGES")).getStackForm(1);
        ThTList.NobleGasEnrichmentSystem.set(NobleGasEnrichmentSystem);

        DrillingRig = new ThT_DrillingRig(
            27005,
            "NameDrillingRig",
            translateToLocalFormatted("mte.DR")).getStackForm(1);
        ThTList.DrillingRig.set(DrillingRig);

        SteelCrucible = new ThT_SteelCrucible(
            27006,
            "NameSteelCrucible",
            translateToLocalFormatted("mte.steelCrucible")).getStackForm(1);
        ThTList.SteelCrucible.set(SteelCrucible);

        FuelInputBus = new ThT_HatchFuelBus(
            27007,
            "NameThTFuelInputBus",
            translateToLocalFormatted("mte.FuelInputBus")).getStackForm(1);
        ThTList.FuelInputBus.set(FuelInputBus);

        InvarCrucible = new ThT_InvarCrucible(
            27008,
            "NameInvarCrucible",
            translateToLocalFormatted("mte.invarCrucible")).getStackForm(1);
        ThTList.InvarCrucible.set(InvarCrucible);

        StainlessCrucible = new ThT_StainlessCrucible(
            27009,
            "NameStainlessCrucible",
            translateToLocalFormatted("mte.stainlessCrucible")).getStackForm(1);
        ThTList.StainlessCrucible.set(StainlessCrucible);

        TitaniumCrucible = new ThT_TitaniumCrucible(
            27010,
            "NameTitaniumCrucible",
            translateToLocalFormatted("mte.titaniumCrucible")).getStackForm(1);
        ThTList.TitaniumCrucible.set(TitaniumCrucible);

        TungstenSteelCrucible = new ThT_TungstenSteelCrucible(
            27011,
            "NameTungstenSteelCrucible",
            translateToLocalFormatted("mte.tungstenSteelCrucible")).getStackForm(1);
        ThTList.TungstenSteelCrucible.set(TungstenSteelCrucible);

        ThermalDrill = new ThT_ThermalDrill(
            27012,
            "NameThermalDrill",
            translateToLocalFormatted("mte.ThermalDrill")).getStackForm(1);
        ThTList.ThermalDrill.set(ThermalDrill);

        ThT50DF = new ThT_50DF(
            27013,
            "NameThT50DF",
            translateToLocalFormatted("mte.50DF")).getStackForm(1);
        ThTList.ThT50DF.set(ThT50DF);

        MultiEffectEvaporator = new ThT_MultiEffectEvaporator(
            27014,
            "NameMultiEffectEvaporator",
            translateToLocalFormatted("mte.MEE")).getStackForm(1);
        ThTList.MultiEffectEvaporator.set(MultiEffectEvaporator);

        FixedBedAdsorptionTower = new ThT_FixedBedAdsorptionTower(
            27015,
            "NameFixedBedAdsorptionTower",
            translateToLocalFormatted("mte.FBAT")).getStackForm(1);
        ThTList.FixedBedAdsorptionTower.set(FixedBedAdsorptionTower);

        RollToRollVacuumCoater = new ThT_RollToRollVacuumCoater(
            27016,
            "NameRollToRollVacuumCoater",
            translateToLocalFormatted("mte.R2R")).getStackForm(1);
        ThTList.RollToRollVacuumCoater.set(RollToRollVacuumCoater);

        MeltSpinner = new ThT_MeltSpinner(27017, "NameMeltSpinner", translateToLocalFormatted("mte.MS"))
            .getStackForm(1);
        ThTList.MeltSpinner.set(MeltSpinner);

        MaskWriter = new ThT_MaskWriter(27018, "NameMaskWriter", translateToLocalFormatted("mte.MaskWriter"))
            .getStackForm(1);
        ThTList.MaskWriter.set(MaskWriter);

        ProjectionStepper = new ThT_ProjectionStepper(27019, "NameProjectionStepper", translateToLocalFormatted("mte.Stepper"))
            .getStackForm(1);
        ThTList.ProjectionStepper.set(ProjectionStepper);
    }
}
