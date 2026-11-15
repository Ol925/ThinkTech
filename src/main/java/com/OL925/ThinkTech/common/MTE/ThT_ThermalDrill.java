package com.OL925.ThinkTech.common.MTE;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.*;
import static gregtech.api.enums.Textures.BlockIcons.*;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static gregtech.api.util.GTUtility.validMTEList;
import static net.minecraft.util.StatCollector.translateToLocal;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkPosition;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.gui.ThT_ThermalDrillGui;
import com.google.common.collect.ImmutableList;
import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.util.Vec3Impl;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Materials;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEEnhancedMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.metatileentity.implementations.MTEHatchOutputBus;
import gregtech.api.objects.XSTR;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTItemTransfer;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;
import gregtech.api.util.IGTHatchAdder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.client.GTSoundLoop;
import gregtech.common.misc.DrillingLogicDelegate;
import gregtech.common.ores.OreManager;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.MTEHatchSteamBusInput;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.MTEHatchSteamBusOutput;
import mods.railcraft.common.blocks.hidden.TileHidden;

/**
 * Coal-powered GT multiblock ore miner.
 * <p>
 * The controller sits at a corner of a 3x2x3 bronze structure. The drill shaft is the center A
 * position (A=1, C=1) and descends IC2 mining pipes below the structure, mirroring the vanilla LV
 * {@code MTEMiner} cycle (17x17 area, 160 ticks per descent/mining operation). The only power
 * source is coal in the controller's dedicated fuel slot; every work tick consumes one burn tick.
 * Outputs are inserted atomically into the attached steam output bus so a blocked output pauses
 * mining instead of voiding drops.
 */
public class ThT_ThermalDrill extends MTEEnhancedMultiBlockBase<ThT_ThermalDrill>
        implements ISurvivalConstructable {

    private static final int CYCLE_TICKS = 160;
    private static final int MINING_RADIUS = 8;
    /** Vanilla LV miner fortune/tier used for OreManager drops. */
    private static final int MACHINE_TIER = 1;

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final int BRONZE_CASING_META = 10;

    private static final ITexture BRONZE_CASING = Textures.BlockIcons
        .getCasingTextureForId(GTUtility.getCasingTextureIndex(GregTechAPI.sBlockCasings1, BRONZE_CASING_META));
    private static final int BRONZE_CASING_INDEX = Textures.BlockIcons.getTextureIndex(BRONZE_CASING);

    // StructureLib normal scan: 3x2x3, controller offset (0, 0, 0).
    // The B frame directly below the controller is the drill guide; it may be replaced by a
    // mining pipe / pipe tip once the drill descends through it.
    private static final String[][] Shape = new String[][] {
        { "~CA", "B B" },
        { "AAA", "   " },
        { "A A", "B B" } };

    private static IStructureDefinition<ThT_ThermalDrill> STRUCTURE_DEFINITION = null;

    private final ArrayList<ChunkPosition> oreBlockPositions = new ArrayList<>();
    private final XSTR rng = new XSTR();

    /** Center shaft (A=1, C=1) in world coordinates, relative to the controller facing. */
    private int mShaftX;
    private int mShaftZ;
    /** Drill tip depth relative to the controller Y coordinate. Zero means no pipe placed yet. */
    private int mTipDepth = 0;
    private int mBurnTime = 0;
    /** Drops that did not fit into the output bus on the last attempt, used to pause precisely. */
    private List<ItemStack> mPendingDrops = null;
    private boolean mBlocked = false;
    private long mBlockedUntil = 0L;

    public ThT_ThermalDrill(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
    }

    public ThT_ThermalDrill(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new ThT_ThermalDrill(mName);
    }

    // ==================== Structure ====================

    @Override
    public IStructureDefinition<ThT_ThermalDrill> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<ThT_ThermalDrill>builder()
                .addShape(STRUCTURE_PIECE_MAIN, Shape)
                .addElement(
                    'A',
                    buildHatchAdder(ThT_ThermalDrill.class)
                        .atLeast(DrillHatch.STEAM_INPUT_BUS, DrillHatch.STEAM_OUTPUT_BUS)
                        .casingIndex(BRONZE_CASING_INDEX)
                        .hint(1)
                        .buildAndChain(Casings.BronzePlatedBricks.asElement()))
                .addElement('B', ofFrame(Materials.Bronze))
                // C is a Railcraft hidden tracking tile. BlockHidden is air-like, has no item and
                // can expire, so air is accepted too; otherwise the machine could not be built or
                // would break when the hidden tile disappears.
                .addElement(
                    'C',
                    ofChain(
                        ofSpecificTileAdder(
                            (drill, hidden) -> true,
                            TileHidden.class,
                            StructureLibAPI.getBlockHint(),
                            0),
                        ofBlock(Blocks.air, 0)))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        if (!checkPiece(STRUCTURE_PIECE_MAIN, 0, 0, 0, errors)) {
            // Keep mTipDepth/shaft position so a disabled machine can still retract its pipe.
            oreBlockPositions.clear();
            mPendingDrops = null;
            mBlocked = false;
            return;
        }
        // A structure change can happen while the machine is running; always resynchronize with the
        // actual pipe column instead of trusting a stale depth.
        updateShaftPosition(aBaseMetaTileEntity);
        mTipDepth = scanTipDepth(aBaseMetaTileEntity);
        fillOreList(aBaseMetaTileEntity);
        mPendingDrops = null;
        mBlocked = false;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, 0, 0, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(STRUCTURE_PIECE_MAIN, stackSize, 0, 0, 0, elementBudget, env, false, true);
    }

    // ==================== Steam bus hatch elements ====================

    private enum DrillHatch implements IHatchElement<ThT_ThermalDrill> {

        STEAM_INPUT_BUS(ImmutableList.of(MTEHatchSteamBusInput.class), "mte.ThermalDrill.hatch.steam_input_bus") {

            @Override
            public long count(ThT_ThermalDrill drill) {
                return drill.mInputBusses.size();
            }

            @Override
            public IGTHatchAdder<? super ThT_ThermalDrill> adder() {
                return ThT_ThermalDrill::addSteamInputBus;
            }
        },
        STEAM_OUTPUT_BUS(ImmutableList.of(MTEHatchSteamBusOutput.class), "mte.ThermalDrill.hatch.steam_output_bus") {

            @Override
            public long count(ThT_ThermalDrill drill) {
                return drill.mOutputBusses.size();
            }

            @Override
            public IGTHatchAdder<? super ThT_ThermalDrill> adder() {
                return ThT_ThermalDrill::addSteamOutputBus;
            }
        };

        private final List<Class<? extends IMetaTileEntity>> mteClasses;
        private final String langKey;

        DrillHatch(List<Class<? extends IMetaTileEntity>> mteClasses, String langKey) {
            this.mteClasses = mteClasses;
            this.langKey = langKey;
        }

        @Override
        public List<? extends Class<? extends IMetaTileEntity>> mteClasses() {
            return mteClasses;
        }

        @Override
        public String getDescriptionLangKey() {
            return langKey;
        }

        @Override
        public String getDisplayName() {
            return translateToLocal(langKey);
        }
    }

    private boolean addSteamInputBus(IGregTechTileEntity aTileEntity, Short aCasingIndex) {
        if (aTileEntity == null) return false;
        IMetaTileEntity metaTileEntity = aTileEntity.getMetaTileEntity();
        if (!(metaTileEntity instanceof MTEHatchSteamBusInput bus)) return false;
        int casingIndex = aCasingIndex == null ? BRONZE_CASING_INDEX : aCasingIndex;
        bus.updateTexture(casingIndex);
        bus.updateCraftingIcon(getMachineCraftingIcon(), getBaseMetaTileEntity());
        addIfSmartInput(metaTileEntity);
        return mInputBusses.add(bus);
    }

    private boolean addSteamOutputBus(IGregTechTileEntity aTileEntity, Short aCasingIndex) {
        if (aTileEntity == null) return false;
        IMetaTileEntity metaTileEntity = aTileEntity.getMetaTileEntity();
        if (!(metaTileEntity instanceof MTEHatchSteamBusOutput bus)) return false;
        int casingIndex = aCasingIndex == null ? BRONZE_CASING_INDEX : aCasingIndex;
        bus.updateTexture(casingIndex);
        bus.updateCraftingIcon(getMachineCraftingIcon(), getBaseMetaTileEntity());
        addIfSmartInput(metaTileEntity);
        return mOutputBusses.add(bus);
    }

    // ==================== Drilling cycle ====================

    @Nonnull
    @Override
    public CheckRecipeResult checkProcessing() {
        // A pending output transaction must fit before a new cycle starts; otherwise the machine
        // would burn fuel and immediately stall on the final tick.
        if (mPendingDrops != null && !storeItems(mPendingDrops, true, false)) {
            return SimpleCheckRecipeResult.ofFailure("thermal_drill_output_full");
        }
        mPendingDrops = null;

        if (mBlocked) {
            if (mTotalRunTime < mBlockedUntil) {
                return SimpleCheckRecipeResult.ofFailure("thermal_drill_blocked");
            }
            mBlocked = false;
        }

        if (!hasFuel()) return SimpleCheckRecipeResult.ofFailure("thermal_drill_no_coal");
        if (!hasAnyOutputRoom()) return SimpleCheckRecipeResult.ofFailure("thermal_drill_output_full");
        if (needsDescent() && !pullInputs(DrillingLogicDelegate.MINING_PIPE_STACK.getItem(), 1, true)) {
            return SimpleCheckRecipeResult.ofFailure("thermal_drill_no_pipe");
        }

        if (mProgresstime >= CYCLE_TICKS) mProgresstime = 0;
        mEUt = 0;
        mMaxProgresstime = CYCLE_TICKS;
        mOutputItems = null;
        mOutputFluids = null;
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    public boolean onRunningTick(ItemStack aStack) {
        // Shutdown, structure loss and player disable all stop the sound loop and the fuel burn.
        if (!getBaseMetaTileEntity().isAllowedToWork()) {
            mMaxProgresstime = 0;
            return false;
        }

        if (!hasFuel()) {
            mMaxProgresstime = 0;
            return false;
        }

        boolean finalTick = mProgresstime >= mMaxProgresstime - 1;
        if (finalTick && !performCycleWork()) {
            mMaxProgresstime = 0;
            return false;
        }

        if (!consumeBurnTick()) {
            mMaxProgresstime = 0;
            return false;
        }
        return true;
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        super.onPostTick(aBaseMetaTileEntity, aTick);
        if (!aBaseMetaTileEntity.isServerSide()) return;

        if (!aBaseMetaTileEntity.isAllowedToWork()) {
            retractPipe(aBaseMetaTileEntity, aTick);
        } else if (aBaseMetaTileEntity.hasWorkJustBeenEnabled()) {
            updateShaftPosition(aBaseMetaTileEntity);
            mTipDepth = scanTipDepth(aBaseMetaTileEntity);
            fillOreList(aBaseMetaTileEntity);
        }

        if (mBlocked && mTotalRunTime >= mBlockedUntil) {
            mBlocked = false;
            recipeCheckImmediately = true;
        }

        // Auto-resume when coal, pipes or output space appear without a nearby inventory event.
        if (mMachine && mMaxProgresstime == 0 && aTick % 20 == 0) {
            recipeCheckImmediately = true;
        }

        // While paused on a full output, periodically re-test the pending transaction. This also
        // covers output buses whose contents were changed by an item pipe rather than our eject.
        if (mPendingDrops != null && aTick % 20 == 0 && storeItems(mPendingDrops, true, false)) {
            recipeCheckImmediately = true;
        }

        // MTEHatchSteamBusOutput disables GT's own auto-eject, so push its contents manually.
        if (aTick % 8 == 0) {
            boolean freedSpace = false;
            for (MTEHatchOutputBus bus : validMTEList(mOutputBusses)) {
                if (!(bus instanceof MTEHatchSteamBusOutput)) continue;
                IGregTechTileEntity busBase = bus.getBaseMetaTileEntity();
                if (busBase == null) continue;
                GTItemTransfer transfer = new GTItemTransfer();
                transfer.push(busBase, busBase.getFrontFacing());
                transfer.setStacksToTransfer(bus.getSizeInventory());
                transfer.setMaxItemsPerTransfer(64);
                if (transfer.transfer() > 0) {
                    GTUtility.cleanInventory(bus);
                    freedSpace = true;
                }
            }
            if (freedSpace && mPendingDrops != null) recipeCheckImmediately = true;
        }
    }

    private boolean performCycleWork() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        if (mTipDepth == 0 || oreBlockPositions.isEmpty()) {
            return descendAndMine(base);
        }
        return mineCachedOre(base);
    }

    /** Mines one cached ore in the current layer. The ore position is kept when output is blocked. */
    private boolean mineCachedOre(IGregTechTileEntity base) {
        while (!oreBlockPositions.isEmpty()) {
            ChunkPosition oreBlockPos = oreBlockPositions.remove(0);
            int x = mShaftX + oreBlockPos.chunkPosX;
            int y = base.getYCoord() + oreBlockPos.chunkPosY;
            int z = mShaftZ + oreBlockPos.chunkPosZ;
            Block block = base.getWorld()
                .getBlock(x, y, z);
            int meta = base.getWorld()
                .getBlockMetadata(x, y, z);
            if (!GTUtility.isOre(block, meta)) continue;
            if (!tryMineBlock(base, x, y, z)) {
                oreBlockPositions.add(0, oreBlockPos);
                return false;
            }
            return true;
        }
        return false;
    }

    /** Descends the pipe one block and mines whatever is directly below the old tip. */
    private boolean descendAndMine(IGregTechTileEntity base) {
        int x = mShaftX;
        int z = mShaftZ;
        int y = base.getYCoord();
        int targetY = y + mTipDepth - 1;

        if (targetY < 0 || GTUtility.getBlockHardnessAt(base.getWorld(), x, targetY, z) < 0
            || !canFakePlayerInteract(base, x, targetY, z)) {
            // Bottom of the world, bedrock or a protected block: shut down and retract the pipe.
            base.disableWorking();
            mMaxProgresstime = 0;
            return false;
        }

        Block target = base.getWorld().getBlock(x, targetY, z);
        List<ItemStack> drops = Collections.emptyList();
        long seed = rng.getSeed();
        if (!target.isAir(base.getWorld(), x, targetY, z)) {
            if (!GTUtility.eraseBlockByFakePlayer(GTUtility.getFakePlayer(base), x, targetY, z, true)) {
                mBlocked = true;
                mBlockedUntil = mTotalRunTime + 100;
                return false;
            }
            drops = OreManager
                .mineBlock(rng, base.getWorld(), x, targetY, z, false, MACHINE_TIER, true, true);
            if (!storeItems(drops, true, false)) {
                mPendingDrops = copyStacks(drops);
                return false;
            }
        }

        if (!pullInputs(DrillingLogicDelegate.MINING_PIPE_STACK.getItem(), 1, true)) {
            return false;
        }

        // All checks passed; mutate the world and inventories.
        if (base.getWorld().getBlock(x, y + mTipDepth, z) == DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK) {
            base.getWorld()
                .setBlock(x, y + mTipDepth, z, DrillingLogicDelegate.MINING_PIPE_BLOCK);
        }
        pullInputs(DrillingLogicDelegate.MINING_PIPE_STACK.getItem(), 1, false);

        if (!drops.isEmpty()) {
            storeItems(drops, false, false);
            rng.setSeed(seed);
            OreManager.mineBlock(rng, base.getWorld(), x, targetY, z, false, MACHINE_TIER, false, true);
        }

        base.getWorld()
            .setBlock(x, targetY, z, DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK);
        mTipDepth--;
        mPendingDrops = null;
        fillOreList(base);
        return true;
    }

    private boolean tryMineBlock(IGregTechTileEntity base, int x, int y, int z) {
        if (!GTUtility.eraseBlockByFakePlayer(GTUtility.getFakePlayer(base), x, y, z, true)) {
            mBlocked = true;
            mBlockedUntil = mTotalRunTime + 100;
            return false;
        }
        long seed = rng.getSeed();
        List<ItemStack> drops = OreManager.mineBlock(rng, base.getWorld(), x, y, z, false, MACHINE_TIER, true, true);
        rng.setSeed(seed);

        if (!storeItems(drops, true, false)) {
            mPendingDrops = copyStacks(drops);
            return false;
        }
        storeItems(drops, false, false);
        OreManager.mineBlock(rng, base.getWorld(), x, y, z, false, MACHINE_TIER, false, true);
        mPendingDrops = null;
        return true;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        List<ItemStack> copy = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) copy.add(GTUtility.copy(stack));
        return copy;
    }

    private void fillOreList(IGregTechTileEntity base) {
        oreBlockPositions.clear();
        if (mTipDepth == 0) return;
        int y = base.getYCoord() + mTipDepth;
        for (int z = -MINING_RADIUS; z <= MINING_RADIUS; z++) {
            for (int x = -MINING_RADIUS; x <= MINING_RADIUS; x++) {
                Block block = base.getWorld().getBlock(mShaftX + x, y, mShaftZ + z);
                int meta = base.getWorld().getBlockMetadata(mShaftX + x, y, mShaftZ + z);
                if (GTUtility.isOre(block, meta)) {
                    oreBlockPositions.add(new ChunkPosition(x, mTipDepth, z));
                }
            }
        }
    }

    private int scanTipDepth(IGregTechTileEntity base) {
        int depth = 0;
        int y = base.getYCoord();
        while (true) {
            Block block = base.getWorld().getBlock(mShaftX, y + depth - 1, mShaftZ);
            if (block != DrillingLogicDelegate.MINING_PIPE_BLOCK
                && block != DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK) {
                return depth;
            }
            depth--;
        }
    }

    /** The drill shaft is the center A position: A=1, C=1 relative to the controller. */
    private void updateShaftPosition(IGregTechTileEntity base) {
        Vec3Impl offset = getExtendedFacing().getWorldOffset(new Vec3Impl(1, 0, 1));
        mShaftX = base.getXCoord() + offset.get0();
        mShaftZ = base.getZCoord() + offset.get2();
    }

    private boolean canFakePlayerInteract(IGregTechTileEntity base, int x, int y, int z) {
        return GTUtility.setBlockByFakePlayer(
            GTUtility.getFakePlayer(base),
            x,
            y,
            z,
            DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK,
            0,
            true);
    }

    /**
     * Retracts the center shaft one pipe block at a time while the machine is disabled. The GT
     * delegate cannot be reused here because it is hard-wired to the controller's own X/Z.
     */
    private void retractPipe(IGregTechTileEntity base, long tick) {
        if (mTipDepth >= 0) return;
        if (tick % (CYCLE_TICKS / 5) != 0) return;

        ItemStack pipeStack = DrillingLogicDelegate.MINING_PIPE_STACK;
        if (!pushOutputs(pipeStack, 1, true, true)) return;

        int x = mShaftX;
        int z = mShaftZ;
        int y = base.getYCoord();
        int tipY = y + mTipDepth;
        Block block = base.getWorld().getBlock(x, tipY, z);
        if (block != DrillingLogicDelegate.MINING_PIPE_BLOCK
            && block != DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK) {
            return;
        }

        Block above = base.getWorld().getBlock(x, tipY + 1, z);
        if (above == DrillingLogicDelegate.MINING_PIPE_BLOCK
            || above == DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK
            || mTipDepth == -1) {
            pushOutputs(pipeStack, 1, false, true);
        }

        if (tipY < y - 1) {
            base.getWorld().setBlock(x, tipY + 1, z, DrillingLogicDelegate.MINING_PIPE_TIP_BLOCK);
        }
        base.getWorld().setBlock(x, tipY, z, Blocks.air, 0, 2);
        mTipDepth++;
    }

    private boolean needsDescent() {
        return mTipDepth == 0 || oreBlockPositions.isEmpty();
    }

    // ==================== Fuel ====================

    private static int getFuelBurnTime(ItemStack stack) {
        return stack == null ? 0 : GTModHandler.getFuelValue(stack);
    }

    public int getBurnTime() {
        return mBurnTime;
    }

    public void setBurnTime(int burnTime) {
        mBurnTime = Math.max(0, burnTime);
    }

    private boolean hasFuel() {
        return mBurnTime > 0 || hasFuelInInputBus();
    }

    private boolean hasFuelInInputBus() {
        for (MTEHatchInputBus bus : validMTEList(mInputBusses)) {
            int circuitSlot = bus.getCircuitSlot();
            for (int i = 0; i < bus.getSizeInventory(); i++) {
                if (i == circuitSlot) continue;
                if (getFuelBurnTime(bus.getStackInSlot(i)) > 0) return true;
            }
        }
        return false;
    }

    private boolean consumeFuelFromInputBus() {
        for (MTEHatchInputBus bus : validMTEList(mInputBusses)) {
            int circuitSlot = bus.getCircuitSlot();
            for (int i = 0; i < bus.getSizeInventory(); i++) {
                if (i == circuitSlot) continue;
                ItemStack fuel = bus.getStackInSlot(i);
                int burnTime = getFuelBurnTime(fuel);
                if (burnTime <= 0) continue;

                ItemStack container = GTUtility.getContainerItem(fuel, true);
                bus.decrStackSize(i, 1);
                bus.updateSlots();
                mBurnTime = burnTime;
                if (container != null && !pushOutputs(container, 1, false, true)) {
                    IGregTechTileEntity base = getBaseMetaTileEntity();
                    GTUtility.dropItem(
                        base.getWorld(),
                        base.getXCoord() + 0.5,
                        base.getYCoord() + 0.5,
                        base.getZCoord() + 0.5,
                        container);
                }
                return true;
            }
        }
        return false;
    }

    /** Consumes one work tick of burn time, igniting a fresh furnace fuel item when empty. */
    private boolean consumeBurnTick() {
        if (mBurnTime <= 0) {
            if (!consumeFuelFromInputBus()) return false;
        }
        mBurnTime--;
        return true;
    }

    // ==================== Bus item transactions ====================

    private boolean pullInputs(Item item, int count, boolean simulate) {
        for (MTEHatchInputBus bus : validMTEList(mInputBusses)) {
            int circuitSlot = bus.getCircuitSlot();
            for (int i = 0; i < bus.getSizeInventory(); i++) {
                if (i == circuitSlot) continue;
                ItemStack stack = bus.getStackInSlot(i);
                if (stack != null && stack.getItem() == item && stack.stackSize >= count) {
                    if (!simulate) {
                        bus.decrStackSize(i, count);
                        bus.updateSlots();
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private boolean pushOutputs(ItemStack stack, int count, boolean simulate, boolean allowInputSlots) {
        return storeItems(Collections.singletonList(GTUtility.copyAmount(count, stack)), simulate, allowInputSlots);
    }

    /**
     * Atomically stores all given stacks. The whole list is simulated first, so a failed call never
     * inserts a partial drop list. This is what guarantees blocks and products are neither lost nor
     * duplicated when the output bus is full.
     */
    private boolean storeItems(List<ItemStack> stacks, boolean simulate, boolean includeInputBusses) {
        List<SlotState> slots = snapshotSlots(includeInputBusses);
        for (ItemStack stack : stacks) {
            if (stack == null || stack.stackSize <= 0) continue;
            int remaining = stack.stackSize;
            // Fill partially used matching slots first so stacks stay compact.
            for (SlotState slot : slots) {
                if (remaining <= 0) break;
                if (slot.stack == null || !GTUtility.areStacksEqual(slot.stack, stack)) continue;
                int limit = Math.min(slot.inventory.getInventoryStackLimit(), slot.stack.getMaxStackSize());
                int fit = Math.min(remaining, limit - slot.stack.stackSize);
                if (fit <= 0) continue;
                slot.stack.stackSize += fit;
                slot.changed = true;
                remaining -= fit;
            }
            for (SlotState slot : slots) {
                if (remaining <= 0) break;
                if (slot.stack != null) continue;
                int limit = Math.min(slot.inventory.getInventoryStackLimit(), stack.getMaxStackSize());
                int fit = Math.min(remaining, limit);
                if (fit <= 0) continue;
                slot.stack = GTUtility.copyAmount(fit, stack);
                slot.changed = true;
                remaining -= fit;
            }
            if (remaining > 0) return false;
        }

        if (!simulate) {
            for (SlotState slot : slots) {
                if (slot.changed) {
                    slot.inventory.setInventorySlotContents(slot.index, slot.stack);
                }
            }
            updateBusSlots(includeInputBusses);
        }
        return true;
    }

    private List<SlotState> snapshotSlots(boolean includeInputBusses) {
        List<SlotState> slots = new ArrayList<>();
        if (includeInputBusses) addSlots(mInputBusses, slots);
        addSlots(mOutputBusses, slots);
        return slots;
    }

    private static void addSlots(List<? extends MTEHatch> hatches, List<SlotState> slots) {
        for (MTEHatch hatch : validMTEList(hatches)) {
            int circuitSlot = hatch instanceof MTEHatchInputBus inputBus ? inputBus.getCircuitSlot() : -1;
            for (int i = 0; i < hatch.getSizeInventory(); i++) {
                if (i == circuitSlot) continue;
                slots.add(new SlotState(hatch, i, GTUtility.copy(hatch.getStackInSlot(i))));
            }
        }
    }

    private void updateBusSlots(boolean includeInputBusses) {
        if (includeInputBusses) {
            for (MTEHatchInputBus bus : validMTEList(mInputBusses)) bus.updateSlots();
        }
        for (MTEHatchOutputBus bus : validMTEList(mOutputBusses)) bus.markDirty();
    }

    private boolean hasAnyOutputRoom() {
        for (MTEHatchOutputBus bus : validMTEList(mOutputBusses)) {
            for (int i = 0; i < bus.getSizeInventory(); i++) {
                ItemStack stack = bus.getStackInSlot(i);
                if (stack == null || stack.stackSize < Math.min(bus.getInventoryStackLimit(), stack.getMaxStackSize())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final class SlotState {

        private final MTEHatch inventory;
        private final int index;
        private ItemStack stack;
        private boolean changed;

        private SlotState(MTEHatch inventory, int index, ItemStack stack) {
            this.inventory = inventory;
            this.index = index;
            this.stack = stack;
        }
    }

    // ==================== Lifecycle / persistence ====================

    @Override
    public void onFirstTick(IGregTechTileEntity aBaseMetaTileEntity) {
        super.onFirstTick(aBaseMetaTileEntity);
        if (!aBaseMetaTileEntity.isServerSide()) return;
        updateShaftPosition(aBaseMetaTileEntity);
        mTipDepth = scanTipDepth(aBaseMetaTileEntity);
        fillOreList(aBaseMetaTileEntity);
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setInteger("mBurnTime", mBurnTime);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        mBurnTime = Math.max(0, aNBT.getInteger("mBurnTime"));
        mPendingDrops = null;
        mBlocked = false;
    }

    // ==================== Textures / GUI / sound ====================

    @Override
    public ITexture[] getTexture(IGregTechTileEntity aBaseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        if (side == facing) {
            if (active) {
                return new ITexture[] { BRONZE_CASING,
                    TextureFactory.builder()
                        .addIcon(OVERLAY_FRONT_ORE_DRILL_ACTIVE)
                        .extFacing()
                        .build(),
                    TextureFactory.builder()
                        .addIcon(OVERLAY_FRONT_ORE_DRILL_ACTIVE_GLOW)
                        .extFacing()
                        .glow()
                        .build() };
            }
            return new ITexture[] { BRONZE_CASING,
                TextureFactory.builder()
                    .addIcon(OVERLAY_FRONT_ORE_DRILL)
                    .extFacing()
                    .build(),
                TextureFactory.builder()
                    .addIcon(OVERLAY_FRONT_ORE_DRILL_GLOW)
                    .extFacing()
                    .glow()
                    .build() };
        }
        return new ITexture[] { BRONZE_CASING };
    }

    @Override
    protected @NotNull ThT_ThermalDrillGui getGui() {
        return new ThT_ThermalDrillGui(this);
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected SoundResource getActivitySoundLoop() {
        // Non-null gate for doActivitySound; the actual sound resource is supplied by createSoundLoop.
        return SoundResource.GT_MACHINES_OIL_DRILL_LOOP;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        return new GTSoundLoop(
            new ResourceLocation(Tags.MODID, "steamboat_engine"),
            getBaseMetaTileEntity(),
            false,
            true);
    }

    // ==================== Tooltip ====================

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(translateToLocalFormatted("mte.ThermalDrill"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips1"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips2"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips3"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips4"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips5"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips6"))
            .addInfo(translateToLocalFormatted("mte.ThermalDrill.tooltips7"))
            .addInfo(translateToLocalFormatted("mte.common.tooltips2"))
            .beginStructureBlock(3, 2, 3, false)
            .addController("Front top")
            .addCasingInfoExactly("Bronze Plated Bricks", 6, false)
            .addCasingInfoExactly("Bronze Frame", 4, false)
            .addOtherStructurePart("Railcraft Hidden Block (optional)", "Front top, next to the controller")
            .addInputBus("Any bronze machine casing", 1)
            .addOutputBus("Any bronze machine casing", 1)
            .toolTipFinisher();
        return tt;
    }

    // ==================== Misc ====================

    @Override
    public boolean showRecipeTextInGUI() {
        return false;
    }

    @Override
    public boolean isCorrectMachinePart(ItemStack aStack) {
        return true;
    }

    @Override
    public int getMaxEfficiency(ItemStack aStack) {
        return 10000;
    }

    @Override
    public int getDamageToComponent(ItemStack aStack) {
        return 0;
    }

    @Override
    public void checkMaintenance() {}

    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    @Override
    public boolean shouldCheckMaintenance() {
        return false;
    }
}
