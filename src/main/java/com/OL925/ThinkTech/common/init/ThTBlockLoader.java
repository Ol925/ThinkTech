package com.OL925.ThinkTech.common.init;

import com.OL925.ThinkTech.common.block.CoaterComponent;
import com.OL925.ThinkTech.common.block.ThTCoaterCasings;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.common.block.ThTGlassCasings0;
import com.OL925.ThinkTech.common.block.HeatExchangerTier;
import com.OL925.ThinkTech.common.block.ThTHeatExchangerCasings;
import com.OL925.ThinkTech.common.block.LiquidDistributorTier;
import com.OL925.ThinkTech.common.block.ThTLiquidDistributorCasings;
import com.OL925.ThinkTech.common.block.StageComponent;
import com.OL925.ThinkTech.common.block.ThTStageComponents;
import com.OL925.ThinkTech.common.block.ThTProjectionCasings;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class ThTBlockLoader {

    public static Block thtCasings0 = new ThTCasings0();
    public static Block thtGlassCasings0 = new ThTGlassCasings0();
    public static final Block tubeBundle = new ThTHeatExchangerCasings();
    public static final Block liquidDistributor = new ThTLiquidDistributorCasings();
    public static final Block coaterCasings = new ThTCoaterCasings();
    public static final Block stageComponents = new ThTStageComponents();
    public static final Block projectionCasings = new ThTProjectionCasings();

    public static void init()
    {
        // 继续复用你原本的 ThTList 三个枚举项，但改成 ItemStack 指向不同 meta
        ThTList.controllerTier1.set(new ItemStack(thtCasings0, 1, 0));
        ThTList.controllerTier2.set(new ItemStack(thtCasings0, 1, 1));
        ThTList.controllerTier3.set(new ItemStack(thtCasings0, 1, 2));
        ThTList.tungstenSteelCylinder.set(new ItemStack(thtCasings0, 1, 3));
        ThTList.chemicalEquipmentCasing.set(new ItemStack(thtCasings0, 1, ThTCasings0.CHEMICAL_CASING));
        ThTList.vacuumEquipmentCasing.set(new ItemStack(thtCasings0, 1, ThTCasings0.VACUUM_CASING));
        ThTList.webRoller.set(new ItemStack(thtCasings0, 1, ThTCasings0.WEB_ROLLER));
        ThTList.slitNozzle.set(new ItemStack(thtCasings0, 1, ThTCasings0.SLIT_NOZZLE));
        ThTList.vibrationIsolationMount.set(new ItemStack(thtCasings0, 1, ThTCasings0.VIBRATION_ISOLATION_MOUNT));
        ThTList.precisionStageBase.set(new ItemStack(thtCasings0, 1, ThTCasings0.PRECISION_STAGE_BASE));
        ThTList.electronGun.set(new ItemStack(thtCasings0, 1, ThTCasings0.ELECTRON_GUN));
        ThTList.basicColumn.set(new ItemStack(thtCasings0, 1, ThTCasings0.BASIC_COLUMN));
        ThTList.precisionColumn.set(new ItemStack(thtCasings0, 1, ThTCasings0.PRECISION_COLUMN));
        for (ThTProjectionCasings.Part part : ThTProjectionCasings.Part.values()) {
            part.casing.set(new ItemStack(projectionCasings, 1, part.meta));
        }
        for (StageComponent part : StageComponent.values()) {
            part.casing.set(new ItemStack(stageComponents, 1, part.meta));
        }
        for (CoaterComponent part : CoaterComponent.values()) {
            part.casing.set(new ItemStack(part.tier == 1 ? thtCasings0 : coaterCasings, 1, part.meta));
        }
        ThTList.tungstenSteelReinforcedGlass.set(new ItemStack(thtGlassCasings0, 1, 0));
        for (HeatExchangerTier tier : HeatExchangerTier.values()) {
            tier.casing.set(new ItemStack(tubeBundle, 1, tier.meta));
        }
        for (LiquidDistributorTier tier : LiquidDistributorTier.values()) {
            tier.casing.set(new ItemStack(liquidDistributor, 1, tier.meta));
        }

    }
}
