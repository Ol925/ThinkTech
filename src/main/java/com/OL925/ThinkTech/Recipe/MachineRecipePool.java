package com.OL925.ThinkTech.Recipe;

import bartworks.system.material.Werkstoff;
import bartworks.system.material.WerkstoffLoader;
import com.OL925.ThinkTech.common.Material.ThTMaterial;
import com.OL925.ThinkTech.common.init.ThTList;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTUtility;
import gtPlusPlus.core.fluids.GTPPFluids;
import gtPlusPlus.core.material.Material;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtnhlanth.common.register.WerkstoffMaterialPool;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static goodgenerator.items.GGMaterial.naquadahine;
import static gregtech.api.enums.Mods.*;
import static gregtech.api.enums.TierEU.*;
import static gregtech.api.util.GTRecipeConstants.COIL_HEAT;
import static gregtech.api.util.GTRecipeConstants.UniversalChemical;
import static net.minecraftforge.fluids.FluidRegistry.getFluidStack;

public class MachineRecipePool {
    private static void registerBrineConcentration(Werkstoff brine, Werkstoff concentrate) {
        GTValues.RA.stdBuilder()
            .fluidInputs(brine.getFluidOrGas(16_000))
            .fluidOutputs(GTModHandler.getDistilledWater(12_000), concentrate.getFluidOrGas(4_000))
            .itemOutputs(Materials.Salt.getDust(32))
            .duration(480)
            .specialValue(48_000)
            .eut(0)
            .addTo(ThTRecipeMap.MultiEffectEvaporator);
    }

    private static void registerBrineCrystallization(Werkstoff concentrate, Werkstoff bittern, ItemStack... salts) {
        GTValues.RA.stdBuilder()
            .fluidInputs(concentrate.getFluidOrGas(4_000))
            .fluidOutputs(GTModHandler.getDistilledWater(3_000), bittern.getFluidOrGas(1_000))
            .itemOutputs(salts)
            .duration(240)
            .specialValue(12_000)
            .eut(0)
            .addTo(ThTRecipeMap.MultiEffectEvaporator);
    }

    private static void registerBromineExtraction(Werkstoff bittern, Werkstoff debrominated, int bromineLiters) {
        GTValues.RA.stdBuilder()
            .fluidInputs(bittern.getFluidOrGas(10_000), Materials.Chlorine.getGas(bromineLiters),
                Materials.Steam.getGas(16_000))
            .fluidOutputs(debrominated.getFluidOrGas(10_000), MaterialsElements.getInstance().BROMINE.getFluidStack(bromineLiters))
            .duration(20 * 8)
            .eut(RECIPE_EV)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);
    }

    // 提溴是可选工序，同类卤水在提溴前后使用相同的提硼配比。
    private static void registerBoraxExtraction(int soda, int kerosene, int borax, int concentrate, Werkstoff... bitterns) {
        for (Werkstoff bittern : bitterns) {
            GTValues.RA.stdBuilder()
                .itemInputs(Materials.SodiumCarbonate.getDust(soda))
                .fluidInputs(bittern.getFluidOrGas(2_500), new FluidStack(GTPPFluids.Kerosene, kerosene))
                .itemOutputs(GTUtility.copyAmountUnsafe(borax, Materials.Borax.getDust(1)))
                .fluidOutputs(ThTMaterial.rareAlkaliMetalConcentrate.getFluidOrGas(concentrate))
                .duration(20 * 4)
                .eut(RECIPE_EV)
                .addTo(ThTRecipeMap.GeneralChemicalFactory);
        }
    }

    private static void registerBoronCeramics() {
        // 184 份硼砂制得 16 份兰系 B₂O₃，两条高炉配方各用一半。
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Borax.getDust(64), Materials.Borax.getDust(64), Materials.Borax.getDust(56))
            .fluidInputs(Materials.SulfuricAcid.getFluid(8_000))
            .itemOutputs(WerkstoffLoader.Sodiumsulfate.get(OrePrefixes.dust, 56))
            .fluidOutputs(new FluidStack(GTPPFluids.BoricAcid, 32_000), Materials.Water.getFluid(40_000))
            .duration(20 * 20)
            .eut(RECIPE_EV)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        GTValues.RA.stdBuilder()
            .fluidInputs(new FluidStack(GTPPFluids.BoricAcid, 32_000))
            .itemOutputs(WerkstoffMaterialPool.BoronTrioxide.get(OrePrefixes.dust, 16))
            .fluidOutputs(Materials.Water.getFluid(48_000))
            .duration(20 * 30)
            .eut(RECIPE_EV)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        GTValues.RA.stdBuilder()
            .itemInputs(WerkstoffMaterialPool.BoronTrioxide.get(OrePrefixes.dust, 8))
            .fluidInputs(Materials.Ammonia.getGas(16_000))
            .itemOutputs(ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 32))
            .fluidOutputs(Materials.Water.getFluid(24_000))
            .metadata(COIL_HEAT, 1_800)
            .duration(20 * 30)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.blastFurnaceRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(WerkstoffMaterialPool.BoronTrioxide.get(OrePrefixes.dust, 8),
                Materials.Titanium.getDust(8), Materials.Carbon.getDust(24))
            .itemOutputs(ThTMaterial.titaniumDiboride.get(OrePrefixes.dust, 24))
            .fluidOutputs(Materials.CarbonMonoxide.getGas(24_000))
            .metadata(COIL_HEAT, 2_700)
            .duration(20 * 45)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.blastFurnaceRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 32),
                ThTMaterial.titaniumDiboride.get(OrePrefixes.dust, 24))
            .itemOutputs(ThTMaterial.compositeCeramic.get(OrePrefixes.dust, 56))
            .duration(20 * 10)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.mixerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.compositeCeramic.get(OrePrefixes.dust, 56))
            .fluidInputs(Materials.Argon.getGas(1_000))
            .itemOutputs(COMPOSITE_CERAMIC_BLANK.get(8))
            .metadata(COIL_HEAT, 2_700)
            .duration(20 * 60)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.vacuumFurnaceRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(COMPOSITE_CERAMIC_BLANK.get(1))
            .fluidInputs(Materials.Lubricant.getFluid(250))
            .itemOutputs(CERAMIC_EVAPORATION_BOAT.get(1))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.cutterRecipes);
    }

    private static void registerPolypropyleneFilm() {
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Magnesiumchloride.getDust(6), Materials.Aluminium.getDust(1))
            .fluidInputs(Materials.Titaniumtetrachloride.getFluid(1_000))
            .itemOutputs(TITANIUM_POLYMERIZATION_CATALYST.get(1))
            .duration(20 * 10)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.multiblockChemicalReactorRecipes);

        // 普通输入总线中的催化剂不消耗；一批熔体可流延两卷 CPP。
        GTValues.RA.stdBuilder()
            .itemInputs(TITANIUM_POLYMERIZATION_CATALYST.get(0))
            .fluidInputs(Materials.Propene.getGas(8_000))
            .fluidOutputs(ThTMaterial.polypropylene.getMolten(1_152))
            .duration(20 * 20)
            .eut(RECIPE_HV)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Shape_Mold_Plate.get(0))
            .fluidInputs(ThTMaterial.polypropylene.getMolten(576))
            .itemOutputs(CPP_FILM_ROLL.get(1))
            .duration(20 * 8)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.fluidSolidifierRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(CPP_FILM_ROLL.get(1))
            .circuit(4)
            .itemOutputs(BOPP_FILM_ROLL.get(4))
            .duration(20 * 10)
            .eut(RECIPE_EV)
            .addTo(RecipeMaps.benderRecipes);
    }

    private static void registerCoating(int vacuumTier, long eut, ThTList film, ItemStack metal, int boats,
        ThTList coatedFilm) {
        GTValues.RA.stdBuilder()
            .itemInputs(film.get(32), metal, CERAMIC_EVAPORATION_BOAT.get(boats))
            .itemOutputs(coatedFilm.get(32))
            .specialValue(vacuumTier)
            .duration(20 * 32)
            .eut(eut)
            .addTo(ThTRecipeMap.RollToRollVacuumCoater);
    }

    private static void registerWinding(ThTList coatedFilm, ItemStack strips, long eut) {
        GTValues.RA.stdBuilder()
            .itemInputs(coatedFilm.get(2))
            .circuit(2)
            .itemOutputs(strips)
            .duration(20 * 8)
            .eut(eut)
            .addTo(RecipeMaps.benderRecipes);
    }

    // 每批封装将 16 条芯条分切成 64 个电容芯，各级产量差异来自卷绕工序。
    private static void registerCapacitorAssembly(ItemList capacitor, long eut, FluidStack encapsulant,
        ItemStack... inputs) {
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .fluidInputs(encapsulant)
            .itemOutputs(capacitor.get(64))
            .duration(20 * 6)
            .eut(eut)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void registerFilmCapacitors() {
        registerCoating(1, RECIPE_IV, BOPP_FILM_ROLL, GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.Aluminium, 4),
            1, ALUMINIZED_BOPP_FILM_ROLL);
        registerWinding(ALUMINIZED_BOPP_FILM_ROLL, FILM_CAPACITOR_CORE.get(64), RECIPE_HV);

        registerCapacitorAssembly(ItemList.Circuit_Parts_Capacitor, RECIPE_HV, Materials.Polyethylene.getMolten(108),
            FILM_CAPACITOR_CORE.get(16), GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Copper, 4));
        registerCapacitorAssembly(ItemList.Circuit_Parts_CapacitorSMD, RECIPE_EV, Materials.Epoxid.getMolten(108),
            FILM_CAPACITOR_CORE.get(16), GTOreDictUnificator.get(OrePrefixes.foil, Materials.Tin, 1));
    }

    private static void registerAdvancedFilmCapacitors() {
        // 直接压延 PBI 箔，避免与板模固化 PBI 板的配方冲突。
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.foil, Materials.Polybenzimidazole, 16))
            .circuit(4)
            .itemOutputs(PBI_FILM_ROLL.get(8))
            .duration(20 * 8)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.benderRecipes);

        registerCoating(2, RECIPE_LuV, PBI_FILM_ROLL, GTOreDictUnificator.get(OrePrefixes.foil, Materials.HSSS, 8),
            1, METALLIZED_PBI_FILM_ROLL);
        registerWinding(METALLIZED_PBI_FILM_ROLL, ADVANCED_CAPACITOR_CORE.get(32), RECIPE_EV);
        registerCapacitorAssembly(ItemList.Circuit_Parts_CapacitorASMD, RECIPE_EV, Materials.Polybenzimidazole.getMolten(144),
            ADVANCED_CAPACITOR_CORE.get(16), GTOreDictUnificator.get(OrePrefixes.bolt, Materials.TungstenSteel, 1));
    }

    private static void registerOpticalFilmCapacitors() {
        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 4))
            .fluidInputs(Materials.Polybenzimidazole.getMolten(288))
            .itemOutputs(BORON_NITRIDE_FILM_ROLL.get(8))
            .duration(20 * 8)
            .eut(RECIPE_IV)
            .addTo(RecipeMaps.mixerRecipes);

        registerCoating(3, RECIPE_ZPM, BORON_NITRIDE_FILM_ROLL,
            GTOreDictUnificator.get(OrePrefixes.foil, Materials.Draconium, 16), 2, DRACONIUM_FILM_ROLL);
        registerWinding(DRACONIUM_FILM_ROLL, OPTICAL_CAPACITOR_CORE.get(16), RECIPE_IV);
        registerCapacitorAssembly(ItemList.Circuit_Parts_CapacitorXSMD, RECIPE_ZPM, Materials.Xenoxene.getFluid(108),
            OPTICAL_CAPACITOR_CORE.get(16), MaterialsAlloy.CINOBITE.getFoil(1),
            GTOreDictUnificator.get(OrePrefixes.foil, Materials.SuperconductorZPMBase, 1),
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorLuV, 1));
    }

    private static void registerSorbent(Materials metal, Werkstoff sorbent) {
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Zeolite.getDust(4), Materials.Carbon.getDust(2), metal.getDust(2))
            .fluidInputs(GTModHandler.getDistilledWater(1_000))
            .itemOutputs(sorbent.get(OrePrefixes.dust))
            .duration(400)
            .eut(RECIPE_HV)
            .addTo(RecipeMaps.mixerRecipes);
    }

    // 每 1000 L 富集液结晶出 2 份氯化物，电解后得到 1 份金属和 1000 L 氯气。
    private static void registerAlkaliCrystallization(Werkstoff solution, Werkstoff chloride) {
        GTValues.RA.stdBuilder()
            .fluidInputs(solution.getFluidOrGas(1_000))
            .fluidOutputs(GTModHandler.getDistilledWater(1_000))
            .itemOutputs(chloride.get(OrePrefixes.dust, 2))
            .duration(80)
            .specialValue(4_000)
            .eut(0)
            .addTo(ThTRecipeMap.MultiEffectEvaporator);
    }

    private static void registerDrilling(int circuit, int pipeTier, FluidStack output, long eut, int ticks) {
        // 未安装提供不明液体或末影粘浆的模组时，不能空耗钻井液。
        if (output == null) return;
        GTValues.RA.stdBuilder()
            .circuit(circuit)
            .fluidInputs(ThTMaterial.caesiumFormateDrillingFluid.getFluidOrGas(10))
            .fluidOutputs(output)
            .eut(eut)
            .duration(ticks)
            .specialValue(pipeTier)
            .addTo(ThTRecipeMap.DrillingRig);
    }

    public void loadRecipes(){
        registerBrineConcentration(ThTMaterial.chlorideBrine, ThTMaterial.concentratedChlorideBrine);
        registerBrineConcentration(ThTMaterial.sulfateBrine, ThTMaterial.concentratedSulfateBrine);
        registerBrineConcentration(ThTMaterial.carbonateBrine, ThTMaterial.concentratedCarbonateBrine);

        registerBrineCrystallization(ThTMaterial.concentratedChlorideBrine, ThTMaterial.chlorideBittern,
            Materials.RockSalt.getDust(16), Materials.Magnesiumchloride.getDust(48));
        registerBrineCrystallization(ThTMaterial.concentratedSulfateBrine, ThTMaterial.sulfateBittern,
            WerkstoffLoader.Sodiumsulfate.get(OrePrefixes.dust, 56),
            GGMaterial.magnesiumSulphate.get(OrePrefixes.dust, 48),
            ThTMaterial.potassiumSulfate.get(OrePrefixes.dust, 21));
        registerBrineCrystallization(ThTMaterial.concentratedCarbonateBrine, ThTMaterial.carbonateBittern,
            Materials.SodiumCarbonate.getDust(64), Materials.SodiumCarbonate.getDust(8),
            GregtechItemList.LithiumCarbonateDust.get(24));

        registerBromineExtraction(ThTMaterial.chlorideBittern, ThTMaterial.debrominatedChlorideBittern, 1_000);
        registerBromineExtraction(ThTMaterial.sulfateBittern, ThTMaterial.debrominatedSulfateBittern, 200);

        registerBoraxExtraction(12, 100, 256, 250, ThTMaterial.chlorideBittern, ThTMaterial.debrominatedChlorideBittern);
        registerBoraxExtraction(48, 400, 1_024, 500, ThTMaterial.sulfateBittern, ThTMaterial.debrominatedSulfateBittern);

        // 碳酸盐型卤水直接蒸发结晶，不需额外的碳酸钠或煤油。
        GTValues.RA.stdBuilder()
            .fluidInputs(ThTMaterial.carbonateBittern.getFluidOrGas(2_500))
            .fluidOutputs(GTModHandler.getDistilledWater(1_500), ThTMaterial.rareAlkaliMetalConcentrate.getFluidOrGas(1_000))
            .itemOutputs(GTUtility.copyAmountUnsafe(2_048, Materials.Borax.getDust(1)))
            .duration(20 * 12)
            .specialValue(6_000)
            .eut(0)
            .addTo(ThTRecipeMap.MultiEffectEvaporator);

        registerBoronCeramics();
        registerPolypropyleneFilm();
        registerFilmCapacitors();
        registerAdvancedFilmCapacitors();
        registerOpticalFilmCapacitors();

        registerSorbent(Materials.Iron, ThTMaterial.caesiumSorbent);
        registerSorbent(Materials.Nickel, ThTMaterial.rubidiumSorbent);

        // 普通输入总线中的吸附剂不消耗；提铯后的母液直接供下一段提铷。
        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.caesiumSorbent.getPart(OrePrefixes.dust, 0))
            .fluidInputs(ThTMaterial.rareAlkaliMetalConcentrate.getFluidOrGas(4_000), Materials.HydrochloricAcid.getFluid(1_000))
            .fluidOutputs(ThTMaterial.enrichedCaesiumSolution.getFluidOrGas(1_000), ThTMaterial.rubidiumMotherLiquor.getFluidOrGas(4_000))
            .duration(240)
            .eut(RECIPE_HV)
            .addTo(ThTRecipeMap.FixedBedAdsorptionTower);

        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.rubidiumSorbent.getPart(OrePrefixes.dust, 0))
            .fluidInputs(ThTMaterial.rubidiumMotherLiquor.getFluidOrGas(4_000), Materials.HydrochloricAcid.getFluid(4_000))
            .fluidOutputs(ThTMaterial.enrichedRubidiumSolution.getFluidOrGas(4_000))
            .duration(240)
            .eut(RECIPE_HV)
            .addTo(ThTRecipeMap.FixedBedAdsorptionTower);

        registerAlkaliCrystallization(ThTMaterial.enrichedCaesiumSolution, ThTMaterial.caesiumChloride);
        registerAlkaliCrystallization(ThTMaterial.enrichedRubidiumSolution, ThTMaterial.rubidiumChloride);

        // 碳酸锂 -> 氯化锂 -> 熔盐电解制通用锂粉
        GTValues.RA.stdBuilder()
            // 单方块化反只有一个流体输出；UniversalChemical 在大型化反中自动将单元转为流体。
            .itemInputs(GregtechItemList.LithiumCarbonateDust.get(6), ItemList.Cell_Empty.get(1))
            .fluidInputs(Materials.HydrochloricAcid.getFluid(2_000))
            .itemOutputs(GGMaterial.lithiumChloride.get(OrePrefixes.dust, 4), Materials.CarbonDioxide.getCells(1))
            .fluidOutputs(Materials.Water.getFluid(1_000))
            .duration(20 * 4)
            .eut(RECIPE_HV)
            .addTo(UniversalChemical);

        GTValues.RA.stdBuilder()
            .fluidInputs(GGMaterial.lithiumChloride.getMolten(288))
            .itemOutputs(Materials.Lithium.getDust(1))
            .fluidOutputs(Materials.Chlorine.getGas(1_000))
            .duration(20 * 5)
            .eut(RECIPE_MV)
            .addTo(RecipeMaps.electrolyzerRecipes);

        // 与 GT 搅拌机和蒸馏室一致：每 1000 L 盐水对应 2 份盐粉。
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.SaltWater.getFluid(12_000))
            .fluidOutputs(GTModHandler.getDistilledWater(12_000))
            .itemOutputs(Materials.Salt.getDust(24))
            .duration(480)
            .specialValue(48_000)
            .eut(0)
            .addTo(ThTRecipeMap.MultiEffectEvaporator);

        //单晶硅
        GTValues.RA.stdBuilder()
            .itemInputs(GTOreDictUnificator.get(OrePrefixes.dust, Materials.SiliconSG, 0,false))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot.get(16))
            .fluidInputs(Materials.SiliconTetrachloride.getFluid(32000),
                Materials.Hydrogen.getGas(64000),
                Materials.GalliumArsenide.getMolten(2304))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(64000))
            .eut(RECIPE_HV)
            .duration(20 *450)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);
        //磷掺杂单晶硅
        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.CRYSTALLINESUBSTRATE.get(0))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot2.get(16))
            .fluidInputs(Materials.SiliconTetrachloride.getFluid(64000),
                Materials.Hydrogen.getGas(128000),
                Materials.GalliumArsenide.getMolten(4608),
                ThTMaterial.pentachloride.getMolten(8000))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(64000))
            .eut(RECIPE_EV)
            .duration(20 *250)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);
        //硅岩掺杂
        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.CRYSTALLINESUBSTRATE.get(0))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot3.get(16))
            .fluidInputs(Materials.Naquadah.getMolten(2304),
                Materials.GalliumArsenide.getMolten(4608),
                Materials.SiliconTetrachloride.getFluid(128000),
                Materials.Hydrogen.getGas(256000))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(128000))
            .eut(RECIPE_IV)
            .duration(20*400)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);

        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.CRYSTALLINESUBSTRATE.get(0),naquadahine.get(OrePrefixes.dust, 48))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot3.get(16))
            .fluidInputs(Materials.GalliumArsenide.getMolten(4608),
                Materials.SiliconTetrachloride.getFluid(128000),
                Materials.Hydrogen.getGas(256000))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(128000))
            .eut(RECIPE_IV)
            .duration(20*125)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);
        //铕掺杂
        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.CRYSTALLINESUBSTRATE.get(0),
                GTOreDictUnificator.get(OrePrefixes.dust, Materials.Europium, 0,false))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot4.get(16))
            .fluidInputs(Materials.Europium.getMolten(4608),
                Materials.GalliumArsenide.getMolten(9216),
                Materials.SiliconTetrachloride.getFluid(128000),
                Materials.Hydrogen.getGas(256000))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(128000))
            .eut(RECIPE_IV)
            .duration(20*690)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);
        //镅掺杂
        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.CRYSTALLINESUBSTRATE.get(0),
                GTOreDictUnificator.get(OrePrefixes.dust, Materials.Americium, 0,false))
            .itemOutputs(ItemList.Circuit_Silicon_Ingot5.get(16))
            .fluidInputs(Materials.Americium.getMolten(9216),
                Materials.GalliumArsenide.getMolten(18432),
                Materials.SiliconTetrachloride.getFluid(256000),
                Materials.Hydrogen.getGas(512000))
            .fluidOutputs(Materials.HydrochloricAcid.getFluid(256000))
            .eut(RECIPE_LuV)
            .duration(20*1000)
            .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);

        //立方氧化锆
        GTValues.RA.stdBuilder()
                .itemInputs(WerkstoffMaterialPool.Zirconia.get(OrePrefixes.dust, 10))
                .fluidInputs(Materials.Oxygen.getGas(1000 * 20))
                .itemOutputs(WerkstoffLoader.CubicZirconia.get(OrePrefixes.gem, 30))
                .eut(RECIPE_HV)
                .duration(20 * 40)
                .addTo(ThTRecipeMap.CzochralskiSingleCrystalFurnace);

        //合成氨
        GTValues.RA.stdBuilder()
            .itemInputs(ThTList.IRON_CATALYST.get(0))
            .fluidInputs(Materials.Hydrogen.getGas(240000),Materials.Nitrogen.getGas(80000))
            .fluidOutputs(Materials.Ammonia.getGas(80000))
            .eut(RECIPE_EV)
            .duration(20 * 120)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //叠氮化钠
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Sodium.getDust(64),Materials.Sodium.getDust(64))
            .itemOutputs(GTUtility.copyAmountUnsafe(64 * 2,ThTMaterial.sodiumAzide.get(OrePrefixes.dust)))
            .fluidInputs(Materials.Ammonia.getGas(32000 * 4),Materials.Nitrogen.getGas(16000 *4))
            .fluidOutputs(Materials.Hydrogen.getGas(48000 * 4))
            .eut(RECIPE_EV)
            .duration(20 * 8)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //耐火砖 一块砖要6个耐火砖2个石膏粉,即3砖粉3粘土粉2石膏粉
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Gypsum.getDust(64),
                Materials.Brick.getDust(64),
                Materials.Brick.getDust(32),
                Materials.Clay.getDust(32))
            .itemOutputs(ItemList.Casing_Firebricks.get(32))
            .eut(0)
            .duration(20 * 44)
            .addTo(ThTRecipeMap.Kiln);

        //红砖 Lignite
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Clay.getDust(64),Materials.Clay.getDust(64),Materials.Coal.getGems(64))
            .itemOutputs(Materials.Brick.getIngots(64),Materials.Brick.getIngots(64))
            .eut(0)
            .duration(20 * 48)
            .addTo(ThTRecipeMap.Kiln);


        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Clay.getDust(64),Materials.Clay.getDust(64),Materials.Coal.getDust(64))
            .itemOutputs(Materials.Brick.getIngots(64),Materials.Brick.getIngots(64))
            .eut(0)
            .duration(20 * 30)
            .addTo(ThTRecipeMap.Kiln);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Clay.getDust(64),Materials.Clay.getDust(64),Materials.Charcoal.getGems(64))
            .itemOutputs(Materials.Brick.getIngots(64),Materials.Brick.getIngots(64))
            .eut(0)
            .duration(20 * 48)
            .addTo(ThTRecipeMap.Kiln);


        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Clay.getDust(64),Materials.Clay.getDust(64),Materials.Lignite.getGems(64))
            .itemOutputs(Materials.Brick.getIngots(64),Materials.Brick.getIngots(64))
            .eut(0)
            .duration(20 * 60)
            .addTo(ThTRecipeMap.Kiln);

        //焦炉砖
        GTValues.RA.stdBuilder()
                .itemInputs(
                        Materials.Clay.getDust(16),
                        GTModHandler.getModItem("minecraft", "sand", 32, 1) // Red Sand meta=1
                )
                .itemOutputs(ItemList.CokeOvenCasing.get(64)) // Coke Oven Brick
                .eut(0)
                .duration(20 * 20)
                .addTo(ThTRecipeMap.Kiln);

        //焦炉砖
        GTValues.RA.stdBuilder()
                .itemInputs(
                        Materials.Clay.getDust(16),
                        GTModHandler.getModItem("minecraft", "sand", 32, 0) // Sand meta=0
                )
                .itemOutputs(ItemList.CokeOvenCasing.get(64)) // Coke Oven Brick
                .eut(0)
                .duration(20 * 20)
                .addTo(ThTRecipeMap.Kiln);

        // 焦黑砖
        GTValues.RA.stdBuilder()
                .itemInputs(
                        GTModHandler.getModItem("minecraft", "sand", 16, 0),
                        GTModHandler.getModItem("minecraft", "gravel", 16, 0)
                )
                .itemOutputs(GTModHandler.getModItem("TConstruct", "Smeltery", 16, 2))
                .eut(0)
                .duration(20 * 16)
                .addTo(ThTRecipeMap.Kiln);

        // 焦黑砖（红沙版本）
        GTValues.RA.stdBuilder()
                .itemInputs(
                        GTModHandler.getModItem("minecraft", "sand", 16, 1),
                        GTModHandler.getModItem("minecraft", "gravel", 16, 0)
                )
                .itemOutputs(GTModHandler.getModItem("TConstruct", "Smeltery", 16, 2))
                .eut(0)
                .duration(20 * 16)
                .addTo(ThTRecipeMap.Kiln);

        //被动稀有气体富集 EV
//        GTValues.RA.stdBuilder()
//            .itemInputs(GTUtility.getIntegratedCircuit(1))
//            .fluidOutputs(
//                Materials.Argon.getGas(8000),
//                WerkstoffLoader.Neon.getFluidOrGas(4000),
//                Materials.Helium.getGas(2000),
//                WerkstoffLoader.Krypton.getFluidOrGas(1000),
//                WerkstoffLoader.Xenon.getFluidOrGas(500))
//            .noOptimize()
//            .eut(0)
//            .duration(20 * 160)
//            .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //一阶富集 IV
        GTValues.RA.stdBuilder()
            .itemInputs(CHIPTIER1.get(0))
            .fluidOutputs(
                Materials.Argon.getGas(8000*4),
                WerkstoffLoader.Neon.getFluidOrGas(4000*4),
                Materials.Helium.getGas(2000*4),
                WerkstoffLoader.Krypton.getFluidOrGas(1000*4),
                WerkstoffLoader.Xenon.getFluidOrGas(500*4))
            .eut(RECIPE_EV)
            .duration(20 * 90)
            .circuit(1)
            .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //二阶富集 ZPM
        GTValues.RA.stdBuilder()
            .itemInputs(CHIPTIER2.get(0))
            .fluidOutputs(
                Materials.Argon.getGas(8000*8),
                WerkstoffLoader.Neon.getFluidOrGas(4000*8),
                Materials.Helium.getGas(2000*8),
                WerkstoffLoader.Krypton.getFluidOrGas(1000*8),
                WerkstoffLoader.Xenon.getFluidOrGas(500*32))
            .eut(RECIPE_LuV)
            .duration(20 * 90)
            .circuit(2)
            .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //三阶富集 UHV
        GTValues.RA.stdBuilder()
            .itemInputs(CHIPTIER3.get(0))
            .fluidOutputs(
                Materials.Argon.getGas(8000*32),
                WerkstoffLoader.Neon.getFluidOrGas(4000*32),
                Materials.Helium.getGas(2000*32),
                WerkstoffLoader.Krypton.getFluidOrGas(1000*32),
                WerkstoffLoader.Xenon.getFluidOrGas(500*128))
            .eut(RECIPE_ZPM)
            .duration(20 * 90)
            .circuit(3)
            .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //三阶富集 下届空气
        GTValues.RA.stdBuilder()
                .itemInputs(CHIPTIER3.get(0), Materials.Netherrack.getDust(16))
                .fluidInputs(Materials.Ice.getSolid(1000L))
                .fluidOutputs(Materials.NetherSemiFluid.getFluid(160000))
                .eut(RECIPE_ZPM)
                .duration(20 * 5)
                .circuit(4)
                .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //三阶富集 Og
        GTValues.RA.stdBuilder()
                .itemInputs(GregtechItemList.Compressed_Fusion_Reactor.get(0), CHIPTIER3.get(0))
                .fluidOutputs(WerkstoffLoader.Oganesson.getFluidOrGas(64000))
                .eut(RECIPE_ZPM)
                .duration(20 * 150)
                .circuit(4)
                .addTo(ThTRecipeMap.NobleGasEnrichmentSystem);

        //预培养维生细菌液
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Calcium.getDust(12),
                PROTEIN_BLOCK.get(8),
                GTModHandler.getModItem(NewHorizonsCoreMod.ID, "GTNHBioItems", 8, 2),
                Materials.Sugar.getDust(64))
            .fluidInputs(Materials.Glycerol.getFluid(32000),
                Materials.Ethanol.getFluid(16000))
            .fluidOutputs(ThTMaterial.PreculturedBacterialSolution.getFluidOrGas(1000))
            .eut(RECIPE_EV)
            .duration(20 *40)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //预培养维生冷藏细菌液处理
        GTValues.RA.stdBuilder()
            .itemInputs(GTModHandler.getModItem(GalaxySpace.ID, "item.UnknowCrystal", 4),
                Materials.Osmiridium.getDust(1),
                PROTEIN_BLOCK.get(16))
            .itemOutputs(GTUtility.copyAmountUnsafe(320,ItemList.Circuit_Chip_Stemcell.get(64)))
            .fluidInputs(ThTMaterial.FreezedPreculturedBacterialSolution.getFluidOrGas(100),
                Materials.GrowthMediumSterilized.getFluid(800))
            .fluidOutputs(ThTMaterial.RawBioSludge.getFluidOrGas(1000))
            .eut(RECIPE_LuV)
            .duration(20 * 115)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //待处理浓缩菌泥
        GTValues.RA.stdBuilder()
            .itemOutputs(Materials.Calcium.getDust(1),
                Materials.Salt.getDust(1),
                GTModHandler.getModItem(NewHorizonsCoreMod.ID, "GTNHBioItems", 8, 0),
                GTModHandler.getModItem(GalaxySpace.ID, "item.UnknowCrystal", 4))
            .outputChances(10000,10000,10000,890)
            .fluidInputs(ThTMaterial.RawBioSludge.getFluidOrGas(1000),
                Materials.Glyceryl.getFluid(150),
                Materials.Ethanol.getFluid(850))
            .fluidOutputs(getFluidStack("bacterialsludge", 4500))
            .eut(RECIPE_HV)
            .duration(20 * 35)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //黄铁矿富集出硒
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Carbon.getDust(4),
                Materials.Pyrite.getDust(128))
            .itemOutputs(MaterialsElements.getInstance().SELENIUM.getDust(42))//硒粉
            .fluidInputs(GTModHandler.getDistilledWater(24000),
                Materials.HydricSulfide.getGas(12000))
            .fluidOutputs(Materials.Water.getFluid(24000))
            .eut(RECIPE_EV)
            .duration(20 * 24)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //硼砂处理
        GTValues.RA.stdBuilder()
                .itemInputs(Materials.SodiumHydroxide.getDust(64),Materials.SodiumHydroxide.getDust(64),Materials.SodiumHydroxide.getDust(64),
                        Materials.SodiumCarbonate.getDust(64),Materials.SodiumCarbonate.getDust(32))
                .itemOutputs(GTUtility.copyAmountUnsafe(24,Materials.Salt.getDust(1)),
                        GTUtility.copyAmountUnsafe(736,Materials.Borax.getDust(1)))
                .fluidInputs(Materials.SaltWater.getFluid(128000), new FluidStack(GTPPFluids.Kerosene, 6000))
                .eut(RECIPE_IV)
                .duration(20 * 64)
                .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //光刻胶
        GTValues.RA.stdBuilder()
            .itemInputs(MaterialsElements.getInstance().IODINE.getDust(1))
            .fluidInputs(Materials.Oxygen.getGas(2000),
                Materials.Chlorine.getGas(1000),
                Materials.Ethylene.getGas(1000),
                Materials.Benzene.getFluid(1000))
            .fluidOutputs(ThTMaterial.Photoresist.getFluidOrGas(1000))
            .eut(RECIPE_IV)
            .duration(20 * 40)
            .addTo(ThTRecipeMap.GeneralChemicalFactory);

        //光刻胶预处理五种晶圆
        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Silicon_Wafer.get(1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PWAFER.get(1))
            .eut(RECIPE_LV)
            .duration(20 * 25)
            .addTo(RecipeMaps.laserEngraverRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Silicon_Wafer2.get(1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PWAFER.get(1))
            .eut(RECIPE_MV)
            .duration(20 * 25)
            .addTo(RecipeMaps.laserEngraverRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Silicon_Wafer3.get(1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PWAFER.get(1))
            .eut(RECIPE_EV)
            .duration(20 * 25)
            .addTo(RecipeMaps.laserEngraverRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Silicon_Wafer4.get(1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PWAFER.get(1))
            .eut(RECIPE_IV)
            .duration(20 * 25)
            .addTo(RecipeMaps.laserEngraverRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Circuit_Silicon_Wafer5.get(1))
            .fluidInputs(ThTMaterial.Photoresist.getFluidOrGas(200))
            .itemOutputs(PWAFER.get(1))
            .eut(RECIPE_LuV)
            .duration(20 * 25)
            .addTo(RecipeMaps.laserEngraverRecipes);

        // CsOH + HCOOH → HCOOCs + H₂O。铯可由铯榴石取得，首次制液不依赖钻井平台。
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.CaesiumHydroxide.getDust(3))
            .fluidInputs(WerkstoffLoader.FormicAcid.getFluidOrGas(1_000))
            .fluidOutputs(ThTMaterial.caesiumFormateDrillingFluid.getFluidOrGas(1_000))
            .duration(20 * 5)
            .eut(RECIPE_MV)
            .addTo(UniversalChemical);

        // 钻井：电路、最低管道等级、产物、功率、耗时（刻）
        registerDrilling(1, 1, Materials.Lava.getFluid(24_000), RECIPE_MV, 20 * 5);
        registerDrilling(2, 1, Materials.NaturalGas.getGas(18_000), RECIPE_MV, 70);
        registerDrilling(3, 1, Materials.OilMedium.getFluid(18_000), RECIPE_HV, 20 * 5);
        registerDrilling(4, 1, Materials.OilLight.getFluid(22_000), RECIPE_HV, 20 * 3);
        registerDrilling(5, 1, Materials.OilHeavy.getFluid(14_000), RECIPE_HV, 20 * 7);
        registerDrilling(6, 1, Materials.OilExtraHeavy.getFluid(24_000), RECIPE_IV, 20 * 8);
        registerDrilling(7, 2, Materials.SaltWater.getFluid(16_000), RECIPE_EV, 20 * 4);
        registerDrilling(8, 2, GTModHandler.getDistilledWater(24_000), RECIPE_HV, 20 * 4);
        registerDrilling(9, 3, Materials.Chlorobenzene.getFluid(20_000), RECIPE_EV, 20 * 8);
        registerDrilling(10, 3, Materials.SulfuricAcid.getFluid(18_000), RECIPE_EV, 20 * 10);
        registerDrilling(11, 5, FluidRegistry.getFluidStack("unknowwater", 12_000), RECIPE_LuV, 20 * 10);
        registerDrilling(12, 4, Materials.Iron.getMolten(12_000), RECIPE_LuV, 20 * 16);
        registerDrilling(13, 4, Materials.Lead.getMolten(12_000), RECIPE_LuV, 20 * 16);
        registerDrilling(14, 3, FluidRegistry.getFluidStack("endergoo", 12_000), RECIPE_EV, 20 * 8);
        registerDrilling(15, 2, ThTMaterial.chlorideBrine.getFluidOrGas(16_000), RECIPE_EV, 20 * 8);
        registerDrilling(16, 2, ThTMaterial.sulfateBrine.getFluidOrGas(12_000), RECIPE_EV, 20 * 8);
        registerDrilling(17, 3, ThTMaterial.carbonateBrine.getFluidOrGas(8_000), RECIPE_IV, 20 * 8);

        // ==================== 坩埚配方 ====================

        // 朱砂 → 液态汞
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Cinnabar.getDust(1))
            .fluidOutputs(Materials.Mercury.getFluid(1000))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 熔融铁/铁粉 + 氧气 → 液态钢
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Iron.getMolten(144), Materials.Oxygen.getGas(1000))
            .fluidOutputs(Materials.Steel.getMolten(144))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Iron.getDust(1))
            .fluidInputs(Materials.Oxygen.getGas(1000))
            .fluidOutputs(Materials.Steel.getMolten(144))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 铁矿石
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Magnetite.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.BandedIron.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.BrownLimonite.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.YellowLimonite.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Pyrite.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 孔雀石
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Malachite.getDust(1))
            .fluidOutputs(Materials.Copper.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 黄铜矿
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Chalcopyrite.getDust(2))
            .fluidOutputs(Materials.Copper.getMolten(144), Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 熔融铁/铁粉
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Iron.getMolten(144))
            .itemInputs(Materials.Coal.getDust(1))
            .fluidOutputs(Materials.CastIron.getMolten(144))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Iron.getDust(1), Materials.Coal.getDust(1))
            .fluidOutputs(Materials.CastIron.getMolten(144))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
                .fluidInputs(Materials.Iron.getMolten(144))
                .itemInputs(Materials.Carbon.getDust(1))
                .fluidOutputs(Materials.CastIron.getMolten(144))
                .eut(30).duration(50).circuit(2)
                .specialValue(1)
                .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
                .itemInputs(Materials.Iron.getDust(1), Materials.Carbon.getDust(1))
                .fluidOutputs(Materials.CastIron.getMolten(144))
                .eut(30).duration(100).circuit(2)
                .specialValue(1)
                .addTo(ThTRecipeMap.Crucible);

        // 闪锌矿
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Sphalerite.getDust(1))
            .itemOutputs(Materials.Gallium.getDust(1))
            .outputChances(800)
            .fluidOutputs(Materials.Zinc.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 黝铜矿
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tetrahedrite.getDust(8))
            .fluidOutputs(Materials.Copper.getMolten(432), Materials.Iron.getMolten(144),
                Materials.Antimony.getMolten(144))
            .eut(30).duration(150).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 辉锑矿
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Stibnite.getDust(1))
            .fluidOutputs(Materials.Antimony.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 锡石矿/锡石矿砂
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Cassiterite.getDust(1))
            .fluidOutputs(Materials.Tin.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.CassiteriteSand.getDust(1))
            .fluidOutputs(Materials.Tin.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 锡粉/金粉
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tin.getDust(1))
            .fluidOutputs(Materials.Tin.getMolten(144))
            .eut(16).duration(50).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Gold.getDust(1))
            .fluidOutputs(Materials.Gold.getMolten(144))
            .eut(16).duration(50).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 镍黄铁矿
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Pentlandite.getDust(17))
            .fluidOutputs(Materials.Nickel.getMolten(1296))
            .eut(30).duration(200).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 花岗岩矿砂/玄武岩矿砂
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.GraniticMineralSand.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .itemInputs(Materials.BasalticMineralSand.getDust(1))
            .fluidOutputs(Materials.Iron.getMolten(144))
            .eut(30).duration(100).circuit(1)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // ==================== 合金配方 ====================

        // 红色合金 RedAlloy
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(1), Materials.Redstone.getDust(4))
            .fluidOutputs(Materials.RedAlloy.getMolten(144))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Copper.getMolten(144))
            .itemInputs(Materials.Redstone.getDust(4))
            .fluidOutputs(Materials.RedAlloy.getMolten(144))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 红石合金 RedstoneAlloy
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Silicon.getDust(1),Materials.Carbon.getDust(1),Materials.Redstone.getDust(1))
            .fluidOutputs(Materials.RedstoneAlloy.getMolten(432))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 青铜 Bronze
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tin.getDust(1), Materials.Copper.getDust(3))
            .fluidOutputs(Materials.Bronze.getMolten(576))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Tin.getMolten(144), Materials.Copper.getMolten(432))
            .fluidOutputs(Materials.Bronze.getMolten(576))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 白铜
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(1), Materials.Nickel.getDust(1))
            .fluidOutputs(Materials.Cupronickel.getMolten(288))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Copper.getMolten(144), Materials.Nickel.getMolten(144))
            .fluidOutputs(Materials.Cupronickel.getMolten(288))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 殷钢
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Iron.getDust(2), Materials.Nickel.getDust(1))
            .fluidOutputs(Materials.Invar.getMolten(432))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Iron.getMolten(288), Materials.Nickel.getMolten(144))
            .fluidOutputs(Materials.Invar.getMolten(432))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 琥珀金
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Silver.getDust(1), Materials.Gold.getDust(1))
            .fluidOutputs(Materials.Electrum.getMolten(288))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Silver.getMolten(144), Materials.Gold.getMolten(144))
            .fluidOutputs(Materials.Electrum.getMolten(288))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 焊锡
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tin.getDust(9), Materials.Antimony.getDust(1))
            .fluidOutputs(Materials.SolderingAlloy.getMolten(1440))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Tin.getMolten(1296), Materials.Antimony.getMolten(144))
            .fluidOutputs(Materials.SolderingAlloy.getMolten(1440))
            .eut(30).duration(50).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 钴黄铜 CobaltBrass: 7黄铜 + 1钴 + 1锡 → 9×144 = 1296L
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Brass.getDust(7), Materials.Cobalt.getDust(1), Materials.Tin.getDust(1))
            .fluidOutputs(Materials.CobaltBrass.getMolten(1296))
            .eut(30).duration(100).circuit(3)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 镁铝合金 Magnalium: 1镁 + 2铝 → 3×144 = 432L
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Magnesium.getDust(1), Materials.Aluminium.getDust(2))
            .fluidOutputs(Materials.Magnalium.getMolten(432))
            .eut(30).duration(100).circuit(2)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 退火铜 AnnealedCopper: 1铜 + 1000L 氧气
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(1))
            .fluidInputs(Materials.Oxygen.getGas(1000))
            .fluidOutputs(Materials.AnnealedCopper.getMolten(144))
            .eut(30).duration(100).circuit(11)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // Potin: 2铅 + 1锡 + 2青铜 → 5×144 = 720L
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Lead.getDust(2), Materials.Tin.getDust(1), Materials.Bronze.getDust(2))
            .fluidOutputs(MaterialsAlloy.POTIN.getFluidStack(720))
            .eut(30).duration(100).circuit(13)
            .specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 玄钢
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Steel.getMolten(144))
            .itemInputs(Materials.Coal.getDust(4), Materials.Silicon.getDust(1), Materials.Obsidian.getDust(3))
            .fluidOutputs(Materials.DarkSteel.getMolten(1296))
            .eut(60).duration(200).circuit(14)
            .specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 魂金
        GTValues.RA.stdBuilder()
            .itemInputs(GTModHandler.getModItem("minecraft", "soul_sand", 1, 0),
                Materials.Gold.getDust(1), Materials.Ash.getDust(1))
            .fluidOutputs(Materials.Soularium.getMolten(432))
            .eut(60).duration(200).circuit(2)
            .specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 熔融铝
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Aluminiumoxide.getDust(10), Materials.Cryolite.getDust(5))
            .fluidOutputs(Materials.Aluminium.getMolten(576))
            .eut(60).duration(200)
            .specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // ==================== 高级配方 v7 (specialValue 2-5) ====================

        // ---- specialValue(2) ----

        // 导电铁+黑钢+金 → 充能合金
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.ConductiveIron.getDust(1), Materials.BlackSteel.getDust(1),
                Materials.Gold.getDust(1))
            .fluidOutputs(Materials.EnergeticAlloy.getMolten(432))
            .eut(30).duration(300).circuit(3).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 末影之眼+铬+充能合金 → 充能银合金
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.EnderEye.getDust(1), Materials.Chrome.getDust(1),
                Materials.EnergeticAlloy.getDust(1))
            .fluidOutputs(Materials.VibrantAlloy.getMolten(432))
            .eut(30).duration(300).circuit(3).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 钽铁矿 → 锰 + 钽
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tantalite.getDust(9))
            .fluidOutputs(Materials.Manganese.getMolten(144), Materials.Tantalum.getMolten(288))
            .eut(30).duration(300).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 钽粉 → 熔融钽
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tantalum.getDust(1))
            .fluidOutputs(Materials.Tantalum.getMolten(144))
            .eut(30).duration(300).specialValue(2).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 红石合金+铁+银 → 导电铁
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.RedstoneAlloy.getDust(1), Materials.Iron.getDust(1),
                Materials.Silver.getDust(1))
            .fluidOutputs(Materials.ConductiveIron.getMolten(432))
            .eut(30).duration(300).circuit(3).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 铜+琥珀金 → 黑铜
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(3), Materials.Electrum.getDust(2))
            .fluidOutputs(Materials.BlackBronze.getMolten(720))
            .eut(30).duration(300).circuit(2).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 黑铜+镍+钢 → 黑钢
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.BlackBronze.getDust(1), Materials.Nickel.getDust(1),
                Materials.Steel.getDust(3))
            .fluidOutputs(Materials.BlackSteel.getMolten(720))
            .eut(30).duration(300).circuit(3).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // ---- specialValue(3) ----

        // 铝粉 → 熔融铝
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Aluminium.getDust(1))
            .fluidOutputs(Materials.Aluminium.getMolten(144))
            .eut(30).duration(400).specialValue(3).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 熔融铁+铝+铬 → 坎塔尔合金
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Iron.getMolten(144), Materials.Aluminium.getMolten(144),
                Materials.Chrome.getMolten(144))
            .fluidOutputs(Materials.Kanthal.getMolten(432))
            .eut(30).duration(400).circuit(3).specialValue(3)
            .addTo(ThTRecipeMap.Crucible);

        // 铬粉 → 熔融铬
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Chrome.getDust(1))
            .fluidOutputs(Materials.Chrome.getMolten(144))
            .eut(30).duration(400).specialValue(3).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 铂金属粉 → 熔融铂
        GTValues.RA.stdBuilder()
            .itemInputs(WerkstoffLoader.PTMetallicPowder.get(OrePrefixes.dust, 9))
            .fluidOutputs(Materials.Platinum.getMolten(144))
            .eut(30).duration(400).specialValue(3).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 银+蓝石 → 蓝色合金
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Silver.getDust(1), Materials.Electrotine.getDust(4))
            .fluidOutputs(Materials.BlueAlloy.getMolten(144))
            .eut(30).duration(400).circuit(2).specialValue(3)
            .addTo(ThTRecipeMap.Crucible);

        // ---- specialValue(4) ----

        // 熔融镍+铬 → 镍铬合金
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Nickel.getMolten(576), Materials.Chrome.getMolten(144))
            .fluidOutputs(Materials.Nichrome.getMolten(720))
            .eut(30).duration(500).circuit(2).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // 铁+镍+锰+铬 → 不锈钢
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Iron.getDust(6), Materials.Nickel.getDust(1),
                Materials.Manganese.getDust(1), Materials.Chrome.getDust(1))
            .fluidOutputs(Materials.StainlessSteel.getMolten(1296))
            .eut(30).duration(500).circuit(6).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // ---- specialValue(5) ----

        // 钛粉 → 熔融钛
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Titanium.getDust(1))
            .fluidOutputs(Materials.Titanium.getMolten(144))
            .eut(30).duration(600).specialValue(5).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 金红石+碳 → 钛
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Rutile.getDust(2), Materials.Carbon.getDust(2))
            .fluidOutputs(Materials.Titanium.getMolten(144))
            .eut(30).duration(600).circuit(2).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 钨粉 → 熔融钨
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tungsten.getDust(1))
            .fluidOutputs(Materials.Tungsten.getMolten(144))
            .eut(30).duration(600).specialValue(5).circuit(1)
            .addTo(ThTRecipeMap.Crucible);

        // 钨+钢 → 钨钢
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Tungsten.getDust(1), Materials.Steel.getDust(1))
            .fluidOutputs(Materials.TungstenSteel.getMolten(288))
            .eut(30).duration(600).circuit(2).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // ==================== v8 高级合金配方 ====================

        // ---- specialValue(2) 新增 ----

        // 红钢（100秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(4), Materials.Silver.getDust(4),
                Materials.Bismuth.getDust(1), Materials.Zinc.getDust(1),
                Materials.BlackSteel.getDust(20), Materials.Steel.getDust(10))
            .fluidOutputs(Materials.RedSteel.getMolten(5760))
            .eut(30).duration(2000).circuit(15).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 蓝钢（100秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(19), Materials.Gold.getDust(16),
                Materials.Zinc.getDust(5), Materials.BlackSteel.getDust(64),
                Materials.Steel.getDust(40), Materials.BlackSteel.getDust(16))
            .fluidOutputs(Materials.BlueSteel.getMolten(23040))
            .eut(30).duration(2000).circuit(16).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // 钒钢（15秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Vanadium.getDust(1), Materials.Chrome.getDust(1),
                Materials.Steel.getDust(7))
            .fluidOutputs(Materials.VanadiumSteel.getMolten(1296))
            .eut(30).duration(300).circuit(3).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // ---- specialValue(4) 新增 ----

        // 高速钢-G（50秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.TungstenSteel.getDust(5), Materials.Chrome.getDust(1),
                Materials.Molybdenum.getDust(2), Materials.Vanadium.getDust(1))
            .fluidOutputs(Materials.HSSG.getMolten(1296))
            .eut(30).duration(1000).circuit(4).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // 高速钢-E（60秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.HSSG.getDust(6), Materials.Cobalt.getDust(1),
                Materials.Manganese.getDust(1), Materials.Silicon.getDust(1))
            .fluidOutputs(Materials.HSSE.getMolten(1296))
            .eut(30).duration(1200).circuit(4).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // 高速钢-S（60秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.HSSG.getDust(6), Materials.Iridium.getDust(2),
                Materials.Osmium.getDust(1))
            .fluidOutputs(Materials.HSSS.getMolten(1296))
            .eut(30).duration(1200).circuit(3).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // 黄铜（10秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(3), Materials.Zinc.getDust(1))
            .fluidOutputs(Materials.Brass.getMolten(576))
            .eut(30).duration(200).circuit(2).specialValue(1)
            .addTo(ThTRecipeMap.Crucible);

        // 玫瑰金（10秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Copper.getDust(1), Materials.Gold.getDust(4))
            .fluidOutputs(Materials.RoseGold.getMolten(720))
            .eut(30).duration(200).circuit(2).specialValue(2)
            .addTo(ThTRecipeMap.Crucible);

        // TPV合金（10秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Titanium.getDust(3), Materials.Platinum.getDust(3),
                Materials.Vanadium.getDust(1))
            .fluidOutputs(Materials.TPV.getMolten(1008))
            .eut(30).duration(200).circuit(3).specialValue(4)
            .addTo(ThTRecipeMap.Crucible);

        // ---- specialValue(5) 新增 ----

        // PGM 熔化（6个配方，20秒）
        // 铂粉 → 熔融铂
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Platinum.getDust(1))
            .fluidOutputs(Materials.Platinum.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 铑粉 → 熔融铑
        GTValues.RA.stdBuilder()
            .itemInputs(WerkstoffLoader.Rhodium.get(OrePrefixes.dust, 1))
            .fluidOutputs(WerkstoffLoader.Rhodium.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 钯粉 → 熔融钯
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Palladium.getDust(1))
            .fluidOutputs(Materials.Palladium.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 钌粉 → 熔融钌
        GTValues.RA.stdBuilder()
            .itemInputs(WerkstoffLoader.Ruthenium.get(OrePrefixes.dust, 1))
            .fluidOutputs(WerkstoffLoader.Ruthenium.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 锇粉 → 熔融锇
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Osmium.getDust(1))
            .fluidOutputs(Materials.Osmium.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 铱粉 → 熔融铱
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Iridium.getDust(1))
            .fluidOutputs(Materials.Iridium.getMolten(144))
            .eut(30).duration(400).circuit(1).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 镀铑钯（40秒）
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Palladium.getMolten(432), WerkstoffLoader.Rhodium.getMolten(144))
            .fluidOutputs(WerkstoffLoader.RhodiumPlatedPalladium.getMolten(576))
            .eut(30).duration(800).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 铱锇合金（40秒）
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Iridium.getMolten(432), Materials.Osmium.getMolten(144))
            .fluidOutputs(Materials.Osmiridium.getMolten(576))
            .eut(30).duration(800).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);

        // 铌钛合金（40秒）
        GTValues.RA.stdBuilder()
            .itemInputs(Materials.Niobium.getDust(1), Materials.Titanium.getDust(1))
            .fluidOutputs(Materials.NiobiumTitanium.getMolten(288))
            .eut(30).duration(800).circuit(2).specialValue(5)
            .addTo(ThTRecipeMap.Crucible);
    }
}
