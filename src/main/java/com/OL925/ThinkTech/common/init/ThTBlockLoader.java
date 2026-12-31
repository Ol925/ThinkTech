package com.OL925.ThinkTech.common.init;

import com.OL925.ThinkTech.common.block.CoaterComponent;
import com.OL925.ThinkTech.common.block.ThTCoaterCasings;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.common.block.ThTGlassCasings0;
import com.OL925.ThinkTech.common.block.HeatExchangerTier;
import com.OL925.ThinkTech.common.block.ThTHeatExchangerCasings;
import com.OL925.ThinkTech.common.block.LiquidDistributorTier;
import com.OL925.ThinkTech.common.block.ThTLiquidDistributorCasings;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class ThTBlockLoader {

    public static Block thtCasings0 = new ThTCasings0();
    public static Block thtGlassCasings0 = new ThTGlassCasings0();
    public static final Block tubeBundle = new ThTHeatExchangerCasings();
    public static final Block liquidDistributor = new ThTLiquidDistributorCasings();
    public static final Block coaterCasings = new ThTCoaterCasings();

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
