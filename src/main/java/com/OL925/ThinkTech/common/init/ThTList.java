package com.OL925.ThinkTech.common.init;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import gregtech.api.util.GTUtility;

public enum ThTList {

    // Item
    BRIQUETTE,
    HALF_BRIQUETTE,
    METHANE_CLATHRATE,
    SUPEROREO,
    CRYSTALLINESUBSTRATE,
    IRON_CATALYST,
    PROTEIN_BLOCK,
    PWAFER,
    CORRUGATED_TITANIUM_TUBE,
    TITANIUM_SPRAY_NOZZLE,
    PRECISION_MICROPORE_PLATE,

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
