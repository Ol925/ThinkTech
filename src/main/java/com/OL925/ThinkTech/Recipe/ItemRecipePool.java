package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static gregtech.api.enums.TierEU.*;

import com.OL925.ThinkTech.common.init.ThTList;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.OL925.ThinkTech.common.Material.ThTMaterial;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;

public class ItemRecipePool {

    private static void registerTubeBundles() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Bronze, 6),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Bronze, 2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Bronze, 4))
            .itemOutputs(bronzeTubeBundle.get(2))
            .duration(20 * 10)
            .eut(RECIPE_LV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Cupronickel, 8),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Steel, 2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Steel, 4))
            .fluidInputs(Materials.Tin.getMolten(144))
            .itemOutputs(cupronickelTubeBundle.get(2))
            .duration(20 * 10)
            .eut(RECIPE_MV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeTiny, Materials.StainlessSteel, 12),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.StainlessSteel, 2),
                GTOreDictUnificator.get(OrePrefixes.foil, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.StainlessSteel, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(144))
            .itemOutputs(stainlessSteelTubeBundle.get(2))
            .duration(20 * 10)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Titanium, 1))
            .circuit(4)
            .itemOutputs(CORRUGATED_TITANIUM_TUBE.get(1))
            .duration(20 * 2)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.benderRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                CORRUGATED_TITANIUM_TUBE.get(12),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Polytetrafluoroethylene, 2))
            .itemOutputs(titaniumTubeBundle.get(2))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void registerLiquidDistributors() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Steel, 4),
                GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Steel, 2),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Steel, 2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Steel, 4))
            .fluidInputs(Materials.Tin.getMolten(144))
            .itemOutputs(steelSieveDistributor.get(2))
            .duration(20 * 10)
            .eut(RECIPE_MV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.foil, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.StainlessSteel, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(144))
            .itemOutputs(stainlessSteelTroughDistributor.get(2))
            .duration(20 * 10)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeTiny, Materials.Titanium, 1),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Titanium, 1))
            .itemOutputs(TITANIUM_SPRAY_NOZZLE.get(1))
            .duration(20 * 2)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.pipeTiny, Materials.Titanium, 6),
                TITANIUM_SPRAY_NOZZLE.get(4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Polytetrafluoroethylene, 4))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(titaniumSprayDistributor.get(2))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PRECISION_MICROPORE_PLATE.get(1))
            .duration(20 * 5)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.laserEngraverRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                PRECISION_MICROPORE_PLATE.get(4),
                GTOreDictUnificator.get(OrePrefixes.pipeTiny, Materials.Titanium, 8),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Titanium, 2),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Polytetrafluoroethylene, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(precisionMicroporeDistributor.get(2))
            .duration(20 * 10)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void registerVacuumCoater() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.StainlessSteel, 6),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Titanium, 1),
                new OreDictItemStack("ringAnySyntheticRubber", 4))
            .fluidInputs(Materials.Polytetrafluoroethylene.getMolten(144))
            .itemOutputs(vacuumEquipmentCasing.get(2))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.Titanium, 2),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.RubberSilicone, 2),
                ItemList.Electric_Motor_EV.get(1),
                ItemList.Conveyor_Module_EV.get(1))
            .fluidInputs(Materials.Lubricant.getFluid(250))
            .itemOutputs(webRoller.get(1))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Copper, 8),
                GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.StainlessSteel, 2),
                GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Copper, 4),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.StainlessSteel, 4),
                ItemList.Electric_Pump_EV.get(1))
            .fluidInputs(Materials.Tin.getMolten(144))
            .itemOutputs(copperCoolingRoller.get(1))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.stick, Materials.Tungsten, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Copper, 4),
                ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 8),
                CERAMIC_EVAPORATION_BOAT.get(2),
                ItemList.Conveyor_Module_EV.get(1),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.EV, 1))
            .itemOutputs(resistiveEvaporationSource.get(1))
            .duration(20 * 20)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.pipeMedium, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.rotor, Materials.Titanium, 2),
                ItemList.Electric_Pump_EV.get(2),
                ItemList.Electric_Motor_EV.get(2),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.EV, 2),
                vacuumEquipmentCasing.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(diffusionPumpAssembly.get(1))
            .duration(20 * 20)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_IV.get(1),
                ItemList.Sensor_IV.get(2),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 4),
                vacuumEquipmentCasing.get(2),
                webRoller.get(2),
                resistiveEvaporationSource.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(RollToRollVacuumCoater.get(1))
            .duration(20 * 30)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void registerCoaterUpgrades() {
        upgradeCoaterPart(diffusionPumpAssembly, turbomolecularPumpAssembly, RECIPE_LuV,
            ItemList.Electric_Pump_LuV.get(1), ItemList.Electric_Motor_LuV.get(1),
            GTOreDictUnificator.get(OrePrefixes.rotor, Materials.TungstenSteel, 2),
            GTOreDictUnificator.get(OrePrefixes.circuit, Materials.LuV, 2));
        upgradeCoaterPart(turbomolecularPumpAssembly, cryogenicPumpAssembly, RECIPE_ZPM,
            ItemList.Electric_Pump_ZPM.get(1), ItemList.Sensor_ZPM.get(1),
            GTOreDictUnificator.get(OrePrefixes.plate, Materials.Iridium, 8),
            GTOreDictUnificator.get(OrePrefixes.circuit, Materials.ZPM, 2));
        upgradeCoaterPart(cryogenicPumpAssembly, ionGetterPumpAssembly, RECIPE_UV,
            ItemList.Electric_Pump_UV.get(1), ItemList.Emitter_UV.get(1),
            GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 16),
            GTOreDictUnificator.get(OrePrefixes.circuit, Materials.UV, 2));

        upgradeCoaterPart(resistiveEvaporationSource, inductionEvaporationSource, RECIPE_LuV,
            ItemList.Emitter_LuV.get(1), GTOreDictUnificator.get(OrePrefixes.wireGt04, Materials.Copper, 8),
            ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 16), CERAMIC_EVAPORATION_BOAT.get(2));
        upgradeCoaterPart(inductionEvaporationSource, electronBeamEvaporationSource, RECIPE_ZPM,
            ItemList.Emitter_ZPM.get(1), ItemList.Sensor_ZPM.get(1),
            GTOreDictUnificator.get(OrePrefixes.plate, Materials.Tungsten, 8), CERAMIC_EVAPORATION_BOAT.get(4));
        upgradeCoaterPart(electronBeamEvaporationSource, multiBeamEvaporationSource, RECIPE_UV,
            ItemList.Emitter_UV.get(2), ItemList.Sensor_UV.get(2),
            GTOreDictUnificator.get(OrePrefixes.plate, Materials.Osmium, 8), CERAMIC_EVAPORATION_BOAT.get(8));

        upgradeCoaterPart(copperCoolingRoller, silverCoolingRoller, RECIPE_LuV,
            ItemList.Electric_Pump_LuV.get(1), GTOreDictUnificator.get(OrePrefixes.plate, Materials.Silver, 8),
            GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Titanium, 4),
            GTOreDictUnificator.get(OrePrefixes.ring, Materials.Titanium, 4));
        upgradeCoaterPart(silverCoolingRoller, diamondCoolingRoller, RECIPE_ZPM,
            ItemList.Electric_Pump_ZPM.get(1), GTOreDictUnificator.get(OrePrefixes.plate, Materials.Diamond, 8),
            CORRUGATED_TITANIUM_TUBE.get(8), ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 16));
        upgradeCoaterPart(diamondCoolingRoller, microchannelCoolingRoller, RECIPE_UV,
            ItemList.Electric_Pump_UV.get(1), GTOreDictUnificator.get(OrePrefixes.plate, Materials.Osmium, 8),
            PRECISION_MICROPORE_PLATE.get(8), CORRUGATED_TITANIUM_TUBE.get(16));
    }

    private static void upgradeCoaterPart(ThTList previous, ThTList next, long eut,
        ItemStack a, ItemStack b, ItemStack c, ItemStack d) {
        GTValues.RA.stdBuilder()
            .itemInputs(previous.get(1), a, b, c, d)
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(next.get(1))
            .duration(20 * 30)
            .eut(eut)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    public void loadRecipes() {
        registerTubeBundles();
        registerLiquidDistributors();
        registerVacuumCoater();
        registerCoaterUpgrades();

        // 化工设备外壳
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Steel, 4),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Cupronickel, 2),
                ItemList.Circuit_Parts_GlassFiber.get(2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Steel, 4))
            .fluidInputs(Materials.Tin.getMolten(144))
            .itemOutputs(chemicalEquipmentCasing.get(4))
            .duration(20 * 10)
            .eut(RECIPE_MV)
            .addTo(RecipeMaps.assemblerRecipes);

        // 多效蒸发器
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_MV.get(1),
                ItemList.Electric_Pump_MV.get(2),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.MV, 2),
                chemicalEquipmentCasing.get(2),
                bronzeTubeBundle.get(2))
            .fluidInputs(Materials.Tin.getMolten(288))
            .itemOutputs(MultiEffectEvaporator.get(1))
            .duration(20 * 30)
            .eut(RECIPE_MV)
            .addTo(RecipeMaps.assemblerRecipes);

        // 固定床吸附塔
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_HV.get(1),
                ItemList.Electric_Pump_HV.get(2),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.HV, 2),
                chemicalEquipmentCasing.get(2),
                steelSieveDistributor.get(2))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(FixedBedAdsorptionTower.get(1))
            .duration(20 * 30)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.assemblerRecipes);

        // Briquette
        GTValues.RA.stdBuilder()
            .itemInputs(
                Materials.Saltpeter.getDust(4),
                new ItemStack(Items.coal, 8),
                new ItemStack(Items.coal, 2, 1),
                new ItemStack(Items.clay_ball, 1))
            .itemOutputs(BRIQUETTE.get(8))
            .eut(RECIPE_LV)
            .duration(60)
            .addTo(RecipeMaps.assemblerRecipes);

        // Half Briquette
        GTValues.RA.stdBuilder()
            .itemInputs(BRIQUETTE.get(1))
            .fluidInputs(Materials.Water.getFluid(1000))
            .itemOutputs(HALF_BRIQUETTE.get(2))
            .eut(RECIPE_LV)
            .duration(60)
            .addTo(RecipeMaps.cutterRecipes);

        // MethaneClathrate
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Ice.getDust(24))
            .fluidInputs(ThTMaterial.alkaneWaterMixture.getFluidOrGas(2000))
            .itemOutputs(ThTMaterial.methaneClathrate.get(OrePrefixes.gem, 10))
            .eut(RECIPE_MV)
            .duration(20 * 25)
            .addTo(RecipeMaps.autoclaveRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.methaneClathrate.get(OrePrefixes.dust))
            .fluidInputs(GTModHandler.getDistilledWater(200))
            .itemOutputs(ThTMaterial.methaneClathrate.get(OrePrefixes.gem))
            .eut(24)
            .duration(20 * 75)
            .addTo(RecipeMaps.autoclaveRecipes);

        // SuperOreo
        GTValues.RA.stdBuilder()
            .itemInputs(HALF_BRIQUETTE.get(2))
            .fluidInputs(Materials.Milk.getFluid(1000))
            .itemOutputs(SUPEROREO.get(4))
            .eut(RECIPE_MV)
            .duration(20)
            .addTo(RecipeMaps.assemblerRecipes);

        // implosion Generator
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Electric_Motor_HV.get(4),
                ItemList.Electric_Piston_HV.get(8),
                ItemList.Hull_HV.get(1),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.StainlessSteel, 1),
                GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.StainlessSteel, 16))
            .fluidInputs(Materials.SolderingAlloy.getMolten(2304))
            .itemOutputs(ExplosiveGenerator.get(1))
            .eut(RECIPE_HV)
            .duration(20 * 16)
            .addTo(RecipeMaps.assemblerRecipes);

        //结晶基底
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 8),
                GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.StainlessSteel, 64),
                GTModHandler.getIC2Item("carbonFiber", 8L))
            .fluidInputs(Materials.SiliconSG.getMolten(1296))
            .itemOutputs(CRYSTALLINESUBSTRATE.get(1))
            .eut(RECIPE_EV)
            .duration(20 * 16)
            .addTo(RecipeMaps.assemblerRecipes);

        //单晶炉 CSCF
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Electric_Motor_HV.get(8),
                ItemList.Electric_Pump_HV.get(8),
                ItemList.Electric_Piston_HV.get(8),
                ItemList.Robot_Arm_HV.get(1),
                ItemList.Machine_Multi_BlastFurnace.get(1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.StainlessSteel, 8))
            .fluidInputs(Materials.StainlessSteel.getMolten(1152))
            .itemOutputs(CzochralskiSingleCrystalFurnace.get(1))
            .eut(RECIPE_HV)
            .duration(20 * 20)
            .addTo(RecipeMaps.assemblerRecipes);

        //chipTier1
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.EV, 8),
                GTUtility.getIntegratedCircuit(24),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 2),
            ItemList.Tool_DataStick.get(2))
            .itemOutputs(CHIPTIER1.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(9216))
            .eut(RECIPE_EV)
            .duration(20 * 15)
            .addTo(RecipeMaps.assemblerRecipes);

        //chipTier2
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 8),
                GTUtility.getIntegratedCircuit(24),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 2),
                ItemList.Tool_DataStick.get(8))
            .itemOutputs(CHIPTIER2.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(9216))
            .eut(RECIPE_IV)
            .duration(20 * 20)
            .addTo(RecipeMaps.assemblerRecipes);

        //chipTier3
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.LuV, 8),
                GTUtility.getIntegratedCircuit(24),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 2),
                ItemList.Tool_DataStick.get(16))
            .itemOutputs(CHIPTIER3.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(9216))
            .eut(RECIPE_LuV)
            .duration(20 * 20)
            .addTo(RecipeMaps.assemblerRecipes);

        //chipTier4
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.circuit, Materials.ZPM, 8),
                GTUtility.getIntegratedCircuit(24),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 2),
                ItemList.Tool_DataStick.get(32))
            .itemOutputs(CHIPTIER4.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(9216))
            .eut(RECIPE_ZPM)
            .duration(20 *20)
            .addTo(RecipeMaps.assemblerRecipes);

        //铁触媒催化剂
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Magnetite.getDust(64),
                Materials.Aluminiumoxide.getDust(10),
                Materials.Quicklime.getDust(6),
                Materials.Magnesia.getDust(5),
                Materials.CobaltOxide.getDust(3))
            .itemOutputs(IRON_CATALYST.get(1))
            .eut(RECIPE_HV)
            .duration(20 * 10)
            .addTo(RecipeMaps.multiblockChemicalReactorRecipes);

        //通用化工厂
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Tool_DataStick.get(4),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.HV, 8),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Polytetrafluoroethylene, 6),
                ItemList.Hull_EV.get(1),
                ItemList.Electric_Piston_HV.get(2))
            .itemOutputs(GeneralFactory.get(1))
            .fluidInputs(Materials.Polytetrafluoroethylene.getMolten(2304))
            .eut(RECIPE_EV)
            .duration(20 * 15)
            .addTo(RecipeMaps.assemblerRecipes);

        //稀有气体富集装置
        GTValues.RA.stdBuilder()
            .itemInputs(GTUtility.getIntegratedCircuit(2),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.TungstenSteel, 32),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 8),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.TungstenSteel, 8),
                GTOreDictUnificator.get(OrePrefixes.gear, Materials.TungstenSteel, 4),
                ItemList.Hull_IV.get(1),
                ItemList.Electric_Piston_EV.get(16),
                ItemList.Electric_Piston_EV.get(16))
            .fluidInputs()
            .itemOutputs(NobleGasEnrichmentSystem.get(1))
            .eut(RECIPE_IV)
            .duration(20 * 114)
            .addTo(RecipeMaps.assemblerRecipes);

        //控制中心T1
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Block_Plascrete.get(1),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 24),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.AnnealedCopper, 48),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.StainlessSteel, 16),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.StainlessSteel, 16),
                ItemList.Tool_DataStick.get(16),
                ItemList.Cover_Screen.get(4)
                )
            .itemOutputs(controllerTier1.get(1))
            .eut(RECIPE_IV)
            .duration(20 * 32)
            .addTo(RecipeMaps.assemblerRecipes);

        //控制中心T2
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Block_Plascrete.get(1),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.LuV, 24),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.AnnealedCopper, 64),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.EnergeticAlloy, 16),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.EnergeticAlloy, 16),
                ItemList.Tool_DataOrb.get(32),
                ItemList.Cover_Screen.get(4)
            )
            .fluidInputs(Materials.PulsatingIron.getMolten(1152))
            .itemOutputs(controllerTier2.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 32)
            .addTo(RecipeMaps.assemblerRecipes);

        //控制中心T3
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Block_Plascrete.get(1),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.ZPM, 24),
                GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.AnnealedCopper, 64),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.EnergeticAlloy, 16),
                GTOreDictUnificator.get(OrePrefixes.bolt, Materials.Sunnarium, 8),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.Sunnarium, 8),
                ItemList.Tool_DataOrb.get(48),
                ItemList.Cover_Screen.get(4)
            )
            .itemOutputs(controllerTier3.get(1))
            .fluidInputs(Materials.Sunnarium.getMolten(144))
            .eut(RECIPE_ZPM)
            .duration(20 * 32)
            .addTo(RecipeMaps.assemblerRecipes);

        //凝固灭菌蛋白块
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Salt.getDust(64),Materials.MeatRaw.getDust(64))
            .itemOutputs(PROTEIN_BLOCK.get(16))
            .fluidInputs(GTModHandler.getDistilledWater(16000))//蒸馏水
            .eut(RECIPE_EV)
            .duration(20 *25)
            .addTo(RecipeMaps.autoclaveRecipes);

        //坩埚
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_Firebricks.get(16),
                ItemList.Hull_LV.get(1),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.Steel, 4),
                ItemList.Electric_Piston_LV.get(4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.Steel, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Steel, 1))
            .fluidInputs(Materials.TinAlloy.getMolten(1152))
            .itemOutputs(ThTList.SteelCrucible.get(1))
            .eut(RECIPE_LV).circuit(14)
            .duration(20 * 20)
            .addTo(RecipeMaps.assemblerRecipes);

        //燃料输入仓
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Hatch_Input_Bus_LV.get(1),
                ItemList.Casing_Firebricks.get(4))
            .fluidInputs(Materials.Steel.getMolten(576))
            .itemOutputs(ThTList.FuelInputBus.get(1))
            .eut(RECIPE_LV)
            .duration(20 * 10)
            .addTo(RecipeMaps.assemblerRecipes);

        //殷钢坩埚（MV级）
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_Firebricks.get(16),
                ItemList.Hull_MV.get(1),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.Invar, 4),
                ItemList.Electric_Piston_MV.get(4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.Invar, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Invar, 1))
            .fluidInputs(Materials.Invar.getMolten(576))
            .itemOutputs(ThTList.InvarCrucible.get(1))
            .eut(RECIPE_MV).duration(20 * 20).circuit(14)
            .addTo(RecipeMaps.assemblerRecipes);

        //不锈钢坩埚（HV级）
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_Firebricks.get(16),
                ItemList.Hull_HV.get(1),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.StainlessSteel, 4),
                ItemList.Electric_Piston_HV.get(4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.StainlessSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.StainlessSteel, 1))
            .fluidInputs(Materials.StainlessSteel.getMolten(576))
            .itemOutputs(ThTList.StainlessCrucible.get(1))
            .eut(RECIPE_HV).duration(20 * 20).circuit(14)
            .addTo(RecipeMaps.assemblerRecipes);

        //钛坩埚（EV级）
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_Firebricks.get(16),
                ItemList.Hull_EV.get(1),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.Titanium, 4),
                ItemList.Electric_Piston_EV.get(4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.Titanium, 1))
            .fluidInputs(Materials.Titanium.getMolten(576))
            .itemOutputs(ThTList.TitaniumCrucible.get(1))
            .eut(RECIPE_EV).duration(20 * 20).circuit(14)
            .addTo(RecipeMaps.assemblerRecipes);

        //钨钢坩埚（IV级）
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Casing_Firebricks.get(16),
                ItemList.Hull_IV.get(1),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.TungstenSteel, 4),
                ItemList.Electric_Piston_IV.get(4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.TungstenSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TungstenSteel, 1))
            .fluidInputs(Materials.TungstenSteel.getMolten(576))
            .itemOutputs(ThTList.TungstenSteelCrucible.get(1))
            .eut(RECIPE_IV).duration(20 * 20).circuit(14)
            .addTo(RecipeMaps.assemblerRecipes);

        //钻井平台
        GTValues.RA.stdBuilder()
            .itemInputs(
                        GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.VibrantAlloy, 16),
                        GTOreDictUnificator.get(OrePrefixes.circuit, Materials.HV, 8),
                        ItemList.Casing_HV.get(4),
                        ItemList.Electric_Pump_HV.get(16),
                        GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.StainlessSteel, 8),
                        ItemList.Electric_Motor_HV.get(8),
                        ItemList.Electric_Piston_HV.get(16),
                        GTOreDictUnificator.get(OrePrefixes.gearGtSmall, Materials.StainlessSteel, 16),
                        GTModHandler.getIC2Item("miningPipe", 64))
            .fluidInputs(Materials.StainlessSteel.getMolten(9216))
            .itemOutputs(ThTList.DrillingRig.get(1))
            .eut(RECIPE_HV)
            .duration(20 * 60 * 5)
            .addTo(RecipeMaps.assemblerRecipes);

        // 钨钢防爆玻璃（EV级）
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.ReinforcedGlass.get(2),
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TungstenSteel, 1),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.TungstenSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.TungstenSteel, 4))
            .fluidInputs(Materials.Polytetrafluoroethylene.getMolten(288))
            .itemOutputs(ThTList.tungstenSteelReinforcedGlass.get(2))
            .circuit(6)
            .eut(RECIPE_EV)
            .duration(20 * 10)
            .addTo(RecipeMaps.assemblerRecipes);

        // 钨钢气缸方块（EV级）
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Casing_RobustTungstenSteel.get(1),
                ItemList.Electric_Piston_EV.get(2),
                GTOreDictUnificator.get(OrePrefixes.pipeMedium, Materials.TungstenSteel, 2),
                GTOreDictUnificator.get(OrePrefixes.ring, Materials.TungstenSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.gearGtSmall, Materials.TungstenSteel, 2),
                GTOreDictUnificator.get(OrePrefixes.screw, Materials.TungstenSteel, 8))
            .fluidInputs(Materials.Lubricant.getFluid(500))
            .itemOutputs(ThTList.tungstenSteelCylinder.get(1))
            .circuit(6)
            .eut(RECIPE_EV)
            .duration(20 * 15)
            .addTo(RecipeMaps.assemblerRecipes);

        // 瓦兰皙50DF主机（IV级）
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_IV.get(1),
                ThTList.tungstenSteelCylinder.get(4),
                ItemList.Electric_Piston_IV.get(4),
                ItemList.Electric_Motor_IV.get(4),
                ItemList.Electric_Pump_IV.get(4),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 4),
                GTOreDictUnificator.get(OrePrefixes.gearGt, Materials.TungstenSteel, 4),
                GTOreDictUnificator.get(OrePrefixes.plateDouble, Materials.TungstenSteel, 8))
            .fluidInputs(Materials.SolderingAlloy.getMolten(1152))
            .itemOutputs(ThTList.ThT50DF.get(1))
            .circuit(14)
            .eut(RECIPE_IV)
            .duration(20 * 30)
            .addTo(RecipeMaps.assemblerRecipes);
    }
}
//GTValues.RA.stdBuilder()
//            .noOptimize()
//            .eut(RECIPE_)
//            .duration()
//            .addTo(RecipeMaps.);

