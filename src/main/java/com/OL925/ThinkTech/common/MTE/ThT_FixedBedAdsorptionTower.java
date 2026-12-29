package com.OL925.ThinkTech.common.MTE;

import static gregtech.api.enums.Textures.BlockIcons.*;
import static net.minecraft.util.StatCollector.translateToLocal;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.common.init.ThTBlockLoader;
import com.gtnewhorizons.modularui.common.widget.DynamicPositionedColumn;
import com.gtnewhorizons.modularui.common.widget.FakeSyncWidget;
import com.gtnewhorizons.modularui.common.widget.SlotWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.MultiblockTooltipBuilder;

public class ThT_FixedBedAdsorptionTower extends AdsorptionTowerStructure {
    private static final int PARALLELS_PER_BED = 128;
    private static final int DISCOUNT_PER_EXTRA_BED = 5;
    private static final ITexture CASING = TextureFactory.of(ThTBlockLoader.thtCasings0, ThTCasings0.CHEMICAL_CASING);
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING,
        TextureFactory.builder().addIcon(OVERLAY_FRONT_LARGE_CHEMICAL_REACTOR).extFacing().build(),
        TextureFactory.builder().addIcon(OVERLAY_FRONT_LARGE_CHEMICAL_REACTOR_GLOW).extFacing().glow().build() };
    private static final ITexture[] ACTIVE = { CASING,
        TextureFactory.builder().addIcon(OVERLAY_FRONT_LARGE_CHEMICAL_REACTOR_ACTIVE).extFacing().build(),
        TextureFactory.builder().addIcon(OVERLAY_FRONT_LARGE_CHEMICAL_REACTOR_ACTIVE_GLOW).extFacing().glow().build() };

    private int displayedBeds;

    public ThT_FixedBedAdsorptionTower(int id, String name, String regional) {
        super(id, name, regional);
    }

    public ThT_FixedBedAdsorptionTower(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_FixedBedAdsorptionTower(mName);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.FixedBedAdsorptionTower;
    }

    @Override
    public int getMaxParallelRecipes() {
        return distributorTier == null ? 0 : PARALLELS_PER_BED * bedCount * distributorTier.parallelMultiplier;
    }

    private static int powerPercent(int beds) {
        return 100 - (beds - 1) * DISCOUNT_PER_EXTRA_BED;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic().setOverclock(4, 4)
            .setMaxParallelSupplier(this::getTrueParallel)
            .setSpeedBonusSupplier(() -> 1.0 / distributorTier.speedMultiplier)
            .setEuModifierSupplier(() -> powerPercent(bedCount) / 100.0);
    }

    @Override
    protected void drawTexts(DynamicPositionedColumn column, SlotWidget slot) {
        super.drawTexts(column, slot);
        column.widget(new FakeSyncWidget.IntegerSyncer(() -> mMachine ? bedCount : 0, v -> displayedBeds = v))
            .widget(TextWidget.dynamicString(() -> translateToLocalFormatted("mte.FBAT.status", displayedBeds,
                powerPercent(displayedBeds))).setEnabled(w -> displayedBeds > 0));
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final String ends = translateToLocal("mte.FBAT.ends");
        return new MultiblockTooltipBuilder().addMachineType(translateToLocal("mte.FBAT"))
            .addInfo(translateToLocal("mte.FBAT.tooltips1"))
            .addInfo(translateToLocal("mte.FBAT.tooltips2"))
            .addInfo(translateToLocalFormatted("mte.FBAT.tooltips3", PARALLELS_PER_BED, DISCOUNT_PER_EXTRA_BED))
            .addInfo(translateToLocal("mte.FBAT.tooltips4"))
            .addInfo(translateToLocal("mte.FBAT.tooltips5"))
            .addInfo(translateToLocal("mte.common.tooltips5"))
            .addInfo(translateToLocal("mte.common.tooltips4"))
            .addInfo(translateToLocal("mte.FBAT.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginVariableStructureBlock(7, 7, 10, 38, 7, 7, false)
            .addController(translateToLocal("mte.FBAT.controller"))
            .addStructureInfo(translateToLocal("mte.FBAT.build"))
            .addStructureInfo(translateToLocal("mte.FBAT.casing"))
            .addStructureInfo(translateToLocal("mte.FBAT.bed"))
            .addInputBus("1+ " + ends)
            .addInputHatch("2+ " + ends)
            .addOutputBus(translateToLocal("mte.FBAT.optional") + " " + ends)
            .addOutputHatch("2+ " + ends)
            .addEnergyHatch("1+ " + ends)
            .addMaintenanceHatch("1 " + ends)
            .toolTipFinisher();
    }

    @Override
    public boolean supportsVoidProtection() { return true; }

    @Override
    public boolean supportsBatchMode() { return true; }

    @Override
    public boolean supportsInputSeparation() { return true; }

    @Override
    public boolean isCorrectMachinePart(ItemStack stack) { return true; }

    @Override
    public int getMaxEfficiency(ItemStack stack) { return 10000; }

    @Override
    public int getDamageToComponent(ItemStack stack) { return 0; }
}
