package com.OL925.ThinkTech.common.MTE;

import static gregtech.api.enums.Textures.BlockIcons.*;
import static net.minecraft.util.StatCollector.translateToLocal;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.client.MachineSounds;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.common.init.ThTBlockLoader;
import com.OL925.ThinkTech.gui.ThT_MultiEffectEvaporatorGui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Materials;
import gregtech.api.enums.SoundResource;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.client.GTSoundLoop;
import gregtech.client.volumetric.LinearSound;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_MultiEffectEvaporator extends EvaporatorStructure {
    private static final int[] STEAM_PERCENT = { 0, 100, 52, 35, 27, 22 };
    private static final int INTERVAL = 5;
    private static final CheckRecipeResult NO_STEAM = SimpleCheckRecipeResult.ofFailure("mee_no_steam");
    private static final ITexture CASING = TextureFactory.of(ThTBlockLoader.thtCasings0, ThTCasings0.CHEMICAL_CASING);
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING,
        TextureFactory.builder().addIcon(OVERLAY_FRONT_DISTILLATION_TOWER).extFacing().build(),
        TextureFactory.builder().addIcon(OVERLAY_FRONT_DISTILLATION_TOWER_GLOW).extFacing().glow().build() };
    private static final ITexture[] ACTIVE = { CASING,
        TextureFactory.builder().addIcon(OVERLAY_FRONT_DISTILLATION_TOWER_ACTIVE).extFacing().build(),
        TextureFactory.builder().addIcon(OVERLAY_FRONT_DISTILLATION_TOWER_ACTIVE_GLOW).extFacing().glow().build() };

    // GT persists progress and pending outputs. Keep the original batch cost across reloads and structure checks.
    private long batchSteam;
    private boolean waitingForSteam;

    public ThT_MultiEffectEvaporator(int id, String name, String regional) {
        super(id, name, regional);
    }

    public ThT_MultiEffectEvaporator(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_MultiEffectEvaporator(mName);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.MultiEffectEvaporator;
    }

    @Override
    public int getMaxParallelRecipes() {
        return tubeTier == null ? 0 : (64 * effectCount) << tubeTier.meta;
    }

    private static long availableSteam(List<FluidStack> fluids) {
        long total = 0;
        for (FluidStack fluid : fluids) {
            if (fluid != null && fluid.getFluid() == Materials.Steam.mGas) total += fluid.amount;
        }
        return total;
    }

    // Called only after checking the entire interval, inside GT's input-hatch transaction.
    private static void consumeSteam(List<FluidStack> fluids, long amount) {
        for (FluidStack fluid : fluids) {
            if (fluid == null || fluid.getFluid() != Materials.Steam.mGas) continue;
            int used = (int) Math.min(amount, fluid.amount);
            fluid.amount -= used;
            amount -= used;
            if (amount == 0) break;
        }
    }

    private long steamCost(GTRecipe recipe, int parallel) {
        return ((long) recipe.mSpecialValue * STEAM_PERCENT[effectCount] * parallel + 99) / 100;
    }

    private static long intervalCost(long total, int ticks, int progress) {
        int end = Math.min(progress + INTERVAL, ticks);
        return total * end / ticks - total * progress / ticks;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            private int ticks;

            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                ticks = Math.max(1, (int) Math.ceil(recipe.mDuration / tubeTier.speedMultiplier));
                long steam = availableSteam(getStoredFluids());
                int low = 0;
                int high = getTrueParallel();
                // Match the exact rounded batch and first interval, not a rounded per-parallel rate.
                while (low < high) {
                    int mid = (low + high + 1) / 2;
                    if (intervalCost(steamCost(recipe, mid), ticks, 0) <= steam) low = mid;
                    else high = mid - 1;
                }
                if (low == 0) return NO_STEAM;
                setMaxParallel(low);
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @Override
            protected OverclockCalculator createOverclockCalculator(GTRecipe recipe) {
                return OverclockCalculator.ofNoOverclock(0, ticks);
            }

            @Override
            protected CheckRecipeResult onRecipeStart(GTRecipe recipe) {
                batchSteam = steamCost(recipe, getCurrentParallels());
                consumeSteam(getStoredFluids(), intervalCost(batchSteam, ticks, 0));
                waitingForSteam = false;
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        };
    }

    @Override
    public boolean onRunningTick(ItemStack stack) {
        // The first interval was paid for when GT consumed the raw materials.
        if (mProgresstime == 0 || mProgresstime % INTERVAL != 0) return true;
        if (waitingForSteam && getBaseMetaTileEntity().getTimer() % INTERVAL != 0) return false;
        long cost = intervalCost(batchSteam, mMaxProgresstime, mProgresstime);
        startRecipeProcessing();
        try {
            List<FluidStack> fluids = getStoredFluids();
            waitingForSteam = availableSteam(fluids) < cost;
            if (waitingForSteam) return false;
            consumeSteam(fluids, cost);
            updateSlots();
            return true;
        } finally {
            endRecipeProcessing();
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setLong("meeBatchSteam", batchSteam);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        batchSteam = tag.getLong("meeBatchSteam");
    }

    public int getEffectCount() {
        return mMachine ? effectCount : 0;
    }

    public static int getSteamPercent(int effects) {
        return effects >= 0 && effects < STEAM_PERCENT.length ? STEAM_PERCENT[effects] : 0;
    }

    public int getAverageSteamRate() {
        return mMaxProgresstime > 0 ? (int) ((batchSteam + mMaxProgresstime - 1) / mMaxProgresstime) : 0;
    }

    public boolean isWaitingForSteam() {
        return mMachine && waitingForSteam && mMaxProgresstime > 0;
    }

    @SideOnly(Side.CLIENT)
    private LinearSound boilingSound;

    @Override
    public byte getUpdateData() {
        // GT keeps the recipe active while steam is unavailable. Zero silences all effects.
        return (byte) (isWaitingForSteam() ? 0 : getEffectCount());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onValueUpdate(byte effects) {
        int end = END_DEPTH + effects * EFFECT_DEPTH - 1;
        boilingSound = effects == 0 ? null : new LinearSound(this, 0, 1, END_DEPTH, 0, 1, end, 56);
        if (activitySoundLoop != null && boilingSound != null) activitySoundLoop.setPosition(boilingSound);
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected SoundResource getActivitySoundLoop() {
        return boilingSound == null ? null : MachineSounds.CUSTOM_LOOP;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        return MachineSounds.loop(getBaseMetaTileEntity(), "multi_effect_evaporator", boilingSound);
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new ThT_MultiEffectEvaporatorGui(this);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final String ends = translateToLocal("mte.MEE.ends");
        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(translateToLocal("mte.MEE"))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips1"))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips2", INTERVAL))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips4"))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips5"))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips6"))
            .addInfo(translateToLocalFormatted("mte.MEE.tooltips7"))
            .addInfo(translateToLocal("mte.common.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginVariableStructureBlock(7, 7, 9, 9, 13, 41, false)
            .addController(translateToLocal("mte.MEE.controller"))
            .addStructureInfo(translateToLocal("mte.MEE.build"))
            .addStructureInfo(translateToLocal("mte.MEE.casing"))
            .addStructureInfo(translateToLocal("mte.MEE.tubes"))
            .addInputHatch("2+ " + ends)
            .addInputBus(translateToLocal("mte.MEE.optional") + " " + ends)
            .addOutputHatch("2+ " + ends)
            .addOutputBus("1+ " + ends)
            .addMaintenanceHatch("1 " + ends)
            .toolTipFinisher();
        return tt;
    }

    @Override
    public boolean supportsVoidProtection() { return true; }

    @Override
    public boolean isCorrectMachinePart(ItemStack stack) { return true; }

    @Override
    public int getMaxEfficiency(ItemStack stack) { return 10000; }

    @Override
    public int getDamageToComponent(ItemStack stack) { return 0; }
}
