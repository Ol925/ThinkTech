package com.OL925.ThinkTech.common.init;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import gregtech.api.util.GTUtility;

public enum ThTList {

    // Item
    BRIQUETTE,
    HALF_BRIQUETTE,
    SUPEROREO,
    CRYSTALLINESUBSTRATE,
    IRON_CATALYST,
    PROTEIN_BLOCK,
    PWAFER,
    CORRUGATED_TITANIUM_TUBE,
    TITANIUM_SPRAY_NOZZLE,
    PRECISION_MICROPORE_PLATE,
    COMPOSITE_CERAMIC_BLANK,
    CERAMIC_EVAPORATION_BOAT,
    TITANIUM_POLYMERIZATION_CATALYST,
    CPP_FILM_ROLL,
    BOPP_FILM_ROLL,
    ALUMINIZED_BOPP_FILM_ROLL,
    FILM_CAPACITOR_CORE,
    PBI_FILM_ROLL,
    METALLIZED_PBI_FILM_ROLL,
    ADVANCED_CAPACITOR_CORE,
    BORON_NITRIDE_FILM_ROLL,
    DRACONIUM_FILM_ROLL,
    OPTICAL_CAPACITOR_CORE,
    FESIB_RIBBON,
    FESIBCUNB_RIBBON,
    COFESIB_RIBBON,
    AMORPHOUS_CORE_BLANK,
    NANOCRYSTALLINE_CORE_BLANK,
    AMORPHOUS_CORE,
    NANOCRYSTALLINE_CORE,
    MAGNETIC_SHIELD,
    MASK_BLANK,
    TRANSISTOR_LAYOUT,
    DIODE_LAYOUT,
    MIXED_LAYOUT,
    TRANSISTOR_MASK_D1,
    TRANSISTOR_MASK_D2,
    TRANSISTOR_MASK_D3,
    DIODE_MASK_D1,
    DIODE_MASK_D2,
    DIODE_MASK_D3,
    MIXED_MASK_D1,
    MIXED_MASK_D2,
    MIXED_MASK_D3,
    TRANSISTOR_WAFER_D1,
    TRANSISTOR_WAFER_D2,
    TRANSISTOR_WAFER_D3,
    DIODE_WAFER_D1,
    DIODE_WAFER_D2,
    DIODE_WAFER_D3,
    MIXED_WAFER_D1,
    MIXED_WAFER_D2,
    MIXED_WAFER_D3,
    TRANSISTOR_DIE_STRIP,
    DIODE_DIE_STRIP,
    TRANSISTOR_DIE_REEL,
    DIODE_DIE_REEL,

    CHIPTIER1,
    CHIPTIER2,
    CHIPTIER3,
    CHIPTIER4,

    //Block
    controllerTier1,
    controllerTier2,
    controllerTier3,
    tungstenSteelCylinder,
    chemicalEquipmentCasing,
    tungstenSteelReinforcedGlass,
    bronzeTubeBundle,
    cupronickelTubeBundle,
    stainlessSteelTubeBundle,
    titaniumTubeBundle,
    steelSieveDistributor,
    stainlessSteelTroughDistributor,
    titaniumSprayDistributor,
    precisionMicroporeDistributor,
    vacuumEquipmentCasing,
    webRoller,
    copperCoolingRoller,
    resistiveEvaporationSource,
    diffusionPumpAssembly,
    turbomolecularPumpAssembly,
    inductionEvaporationSource,
    silverCoolingRoller,
    cryogenicPumpAssembly,
    electronBeamEvaporationSource,
    diamondCoolingRoller,
    ionGetterPumpAssembly,
    multiBeamEvaporationSource,
    microchannelCoolingRoller,
    slitNozzle,
    linearDrive,
    ironlessLinearDrive,
    liquidCooledLinearDrive,
    precisionGuideRail,
    laserInterferometer,
    precisionLaserInterferometer,
    vibrationIsolationMount,
    precisionStageBase,
    electronGun,
    basicColumn,
    precisionColumn,
    mercuryLamp,
    enhancedMercuryLamp,
    highFluxMercuryLamp,
    projectionObjective,
    precisionObjective,
    wideFieldObjective,
    reticleStage,
    illuminationIntegrator,

    // Machine
    ExplosiveGenerator,
    CzochralskiSingleCrystalFurnace,
    GeneralFactory,
    Kiln,
    NobleGasEnrichmentSystem,
    DrillingRig,
    SteelCrucible,
    FuelInputBus,
    InvarCrucible,
    StainlessCrucible,
    TitaniumCrucible,
    TungstenSteelCrucible,
    ThermalDrill,
    ThT50DF,
    MultiEffectEvaporator,
    FixedBedAdsorptionTower,
    RollToRollVacuumCoater,
    MeltSpinner,
    MaskWriter,
    ProjectionStepper,

    TestItem;

    private boolean mHasNotBeenSet;

    private ItemStack sStack;

    ThTList() {
        mHasNotBeenSet = true;
    }

    public ThTList set(Item aItem) {
        if (aItem == null) return this;
        ItemStack aStack = new ItemStack(aItem, 1, 0);
        sStack = GTUtility.copyAmountUnsafe(1, aStack);
        return this;
    }

    public ThTList set(ItemStack aStack) {
        if (aStack != null) {
            sStack = GTUtility.copyAmountUnsafe(1, aStack);
        }
        return this;
    }

    public Item getItem() {
        if (GTUtility.isStackInvalid(sStack)) return null;
        return sStack.getItem();
    }

    public ItemStack get(int aAmount, Object... temp) {
        // if invalid, return a replacements
        if (GTUtility.isStackInvalid(sStack)) {
            return GTUtility.copyAmountUnsafe(aAmount, new ItemStack(net.minecraft.init.Items.stick, 1, 0));  // ✅ 返回一个默认物品
        }
        return GTUtility.copyAmountUnsafe(aAmount, sStack);
    }

    public boolean hasBeenSet() {
        return !mHasNotBeenSet;
    }
}
