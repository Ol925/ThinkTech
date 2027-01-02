package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.init.ThTBlockLoader.projectionCasings;
import static com.OL925.ThinkTech.common.block.ThTCasings0.VACUUM_CASING;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtGlassCasings0;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static net.minecraft.util.StatCollector.translateToLocal;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.client.ProjectionStepperRenderer;
import com.OL925.ThinkTech.common.block.ThTProjectionCasings.Part;
import com.OL925.ThinkTech.common.block.StageComponent;
import com.OL925.ThinkTech.common.block.StageElement;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.Flip;
import com.gtnewhorizon.structurelib.alignment.enumerable.Rotation;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.client.GTSoundLoop;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;

public class ThT_ProjectionStepper extends MTEExtendedPowerMultiBlockBase<ThT_ProjectionStepper>
    implements ISurvivalConstructable, IMTERenderer {

    private static final String MAIN = "main";
    private static final int OFFSET_X = 0, OFFSET_Y = 5, OFFSET_Z = 1;
    // BlockReinforced registers Plascrete on page 1, slot 80 + meta 2.
    private static final int PLASCRETE_TEXTURE = 210;
    private int objective, lamp, drive, sensor;
    private ExposureCycle cycle;
    private Item previousWafer;
    private int displayState, clientTick;
    private static final ITexture CASING = TextureFactory.of(Textures.BlockIcons.BLOCK_PLASCRETE);
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING, TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_stepper")).extFacing().build() };
    private static final ITexture[] ACTIVE = { CASING, FRONT[1], TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_stepper_active")).extFacing().glow().build() };

    public ThT_ProjectionStepper(int id, String name, String regional) {
        super(id, name, regional);
    }

    private ThT_ProjectionStepper(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_ProjectionStepper(mName);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
            && rotation == Rotation.NORMAL && flip == Flip.NONE;
    }

    private static final class Definition {
        private static IStructureElement<ThT_ProjectionStepper> port(IHatchElement<? super ThT_ProjectionStepper> type, int dot) {
            return buildHatchAdder(ThT_ProjectionStepper.class).atLeast(type)
                .casingIndex(PLASCRETE_TEXTURE).hint(dot).build();
        }

        private static IStructureElement<ThT_ProjectionStepper> optics(boolean lens) {
            Part base = lens ? Part.OBJECTIVE : Part.LAMP;
            return withChannel(lens ? "objective" : "lamp", ofBlocksTiered((block, meta) -> {
                int tier = meta - base.meta + 1;
                return block == projectionCasings && tier >= 1 && tier <= 3 ? tier : null;
            }, Arrays.asList(Pair.of(projectionCasings, base.meta), Pair.of(projectionCasings, base.meta + 1),
                Pair.of(projectionCasings, base.meta + 2)), 0, (machine, tier) -> {
                    if (lens) machine.objective = tier;
                    else machine.lamp = tier;
                }, machine -> lens ? machine.objective : machine.lamp));
        }

        private static IStructureElement<ThT_ProjectionStepper> stage(StageComponent part, boolean across) {
            return new StageElement<>(part, across, ThT_ProjectionStepper::acceptStagePart);
        }

        // The right-hand cassette bay projects one block past the window. The lamp is accessible
        // from the left, while the rear opening leads straight to the objective.
        static final IStructureDefinition<ThT_ProjectionStepper> INSTANCE = StructureDefinition
            .<ThT_ProjectionStepper>builder()
            .addShape(MAIN, transpose(new String[][] {
                { "          ", "WWWWWWW   ", "WWWWWWW   ", "WWWWWWW   ", "BGGUCCW   ", "WWWWWWW   ", "WWWWWWW   ", "WWWWWWW   " },
                { "       WWW", "WWWWWWWWWW", "W-----WWWW", "W-----WWWW", "V--K--W   ", "W-----W   ", "W-----W   ", "WWWWWWW   " },
                { "       VVV", "WWGGGWWWWW", "W-----WWWW", "W-----WWWW", "V--L--W   ", "W-----W   ", "W-----W   ", "WWW-WWW   " },
                { "       WWW", "WWWWWWWWWW", "WCCCCCWWWW", "WCCCCCWWWW", "WCC-CCW   ", "WCCCCCW   ", "WCCCCCW   ", "WWWWWWW   " },
                { "       ---", "WGGGGGWCWC", "W-----WCCW", "G-----WWWW", "G-----G   ", "G-----G   ", "W-----W   ", "WWGGGWW   " },
                { "       ---", "~GGGGGWCWC", "W-----WCCW", "G-----WWWW", "G-----H   ", "G-----G   ", "W-----W   ", "WWCJCWW   " },
                { "       IiO", "WRRRRRWWWW", "ZTTTTTSWCW", "ZTTTTTSWWW", "ZTTTTTS   ", "ZTTTTTS   ", "ZTTTTTS   ", "EXXXXXM   " },
                { "       CCC", "ACCCCCACCC", "CCCCCCCCCC", "CCCCCCCCCC", "CCCCCCC   ", "CCCCCCC   ", "CCCCCCC   ", "ACCCCCA   " }
            }))
            .addElement('W', ofBlock(GregTechAPI.sBlockReinforced, 2))
            .addElement('V', Casings.GrateMachineCasing.asElement())
            .addElement('C', ofBlock(thtCasings0, VACUUM_CASING))
            .addElement('G', ofChain(ofBlock(GregTechAPI.sBlockTintedGlass, 10), ofBlock(thtGlassCasings0, 0)))
            .addElement('A', ofBlock(thtCasings0, ThTCasings0.VIBRATION_ISOLATION_MOUNT))
            .addElement('T', ofBlock(thtCasings0, ThTCasings0.PRECISION_STAGE_BASE))
            .addElement('B', optics(false))
            .addElement('U', ofBlock(projectionCasings, Part.INTEGRATOR.meta))
            .addElement('K', ofBlock(projectionCasings, Part.RETICLE_STAGE.meta))
            .addElement('L', optics(true))
            .addElement('X', stage(StageComponent.BASIC_DRIVE, true))
            .addElement('Z', stage(StageComponent.BASIC_DRIVE, false))
            .addElement('R', stage(StageComponent.GUIDE_RAIL, true))
            .addElement('S', stage(StageComponent.GUIDE_RAIL, false))
            .addElement('H', stage(StageComponent.INTERFEROMETER, true))
            .addElement('J', stage(StageComponent.INTERFEROMETER, false))
            .addElement('I', port(InputBus, 1))
            .addElement('i', buildHatchAdder(ThT_ProjectionStepper.class).atLeast(InputBus)
                .casingIndex(PLASCRETE_TEXTURE).hint(1).buildAndChain(GregTechAPI.sBlockReinforced, 2))
            .addElement('O', port(OutputBus, 2))
            .addElement('E', port(Energy.or(ExoticEnergy), 3))
            .addElement('M', port(Maintenance, 4))
            .build();
    }

    private boolean acceptStagePart(StageComponent part) {
        switch (part.kind) {
            case DRIVE:
                if (drive == 0) drive = part.tier;
                return drive == part.tier;
            case INTERFEROMETER:
                if (sensor == 0) sensor = part.tier;
                return sensor == part.tier;
            default:
                return true;
        }
    }

    @Override
    public IStructureDefinition<ThT_ProjectionStepper> getStructureDefinition() {
        return Definition.INSTANCE;
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        buildPiece(MAIN, trigger, hintsOnly, OFFSET_X, OFFSET_Y, OFFSET_Z);
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(MAIN, trigger, OFFSET_X, OFFSET_Y, OFFSET_Z, budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        objective = lamp = drive = sensor = 0;
        if (checkPiece(MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) {
            checkHasInputBus(errors);
            checkHasOutputBus(errors);
            checkOneMaintenanceHatch(errors);
            checkExoticAndNormalEnergyHatches(errors);
        }
        if (!errors.isEmpty()) objective = lamp = drive = sensor = 0;
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.ProjectionStepper;
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        // A multi-amp hatch cannot substitute for a higher voltage lamp supply.
        logic.setAvailableVoltage(getAverageInputVoltage()).setAvailableAmperage(1).setAmperageOC(false);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                if (objective < recipe.mSpecialValue) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(recipe.mSpecialValue);
                }
                return super.validateRecipe(recipe);
            }

            @Override
            protected OverclockCalculator createOverclockCalculator(GTRecipe recipe) {
                return super.createOverclockCalculator(recipe).setNoOverclock(true);
            }

            @Override
            protected double calculateDuration(GTRecipe recipe, ParallelHelper helper, OverclockCalculator calculator) {
                boolean sameMask = previousWafer == recipe.mOutputs[0].getItem();
                cycle = ExposureCycle.plan(objective, drive, sensor, lamp, availableVoltage, sameMask);
                return cycle.duration;
            }
        }.setMaxTierSkips(0).setMaxParallel(1);
    }

    @Override
    protected void runMachine(IGregTechTileEntity tile, long tick) {
        // GT tries the next recipe in the same tick as output. Each product/density has a unique wafer item.
        // Only that immediate restart can reuse alignment. Never reserve a second wafer while one is in flight.
        if (mMaxProgresstime > 0 && mProgresstime + 1 >= mMaxProgresstime && mOutputItems != null
            && mOutputItems.length > 0 && mOutputItems[0] != null) {
            previousWafer = mOutputItems[0].getItem();
        }
        try {
            super.runMachine(tile, tick);
        } finally {
            previousWafer = null;
        }
    }

    @Override
    public boolean onRunningTick(ItemStack stack) {
        if (cycle != null) lEUt = -cycle.powerAt(mProgresstime);
        return super.onRunningTick(stack);
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        if (cycle != null && mMaxProgresstime > 0) tag.setInteger("exposureCycle", cycle.code);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        cycle = tag.hasKey("exposureCycle") ? new ExposureCycle(tag.getInteger("exposureCycle")) : null;
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType(translateToLocal("mte.Stepper"))
            .addInfo(translateToLocal("mte.Stepper.process"))
            .addInfo(translateToLocal("mte.Stepper.density"))
            .addInfo(translateToLocal("mte.Stepper.speed"))
            .addInfo(translateToLocal("mte.Stepper.power"))
            .addInfo(translateToLocal("mte.Stepper.reuse"))
            .addInfo(translateToLocal("mte.common.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginStructureBlock(10, 8, 8, false)
            .addController(translateToLocal("mte.Stepper.controller"))
            .addStructureInfo(translateToLocal("mte.Stepper.shell"))
            .addStructureInfo(translateToLocal("mte.Stepper.glass"))
            .addStructureInfo(translateToLocal("mte.Stepper.clearance"))
            .addStructureInfo(translateToLocal("mte.Stepper.stage"))
            .addStructureInfo(translateToLocal("mte.Stepper.sensors"))
            .addStructureInfo(translateToLocal("mte.Stepper.beam"))
            .addStructureInfo(translateToLocal("mte.Stepper.channels"))
            .addInputBus(translateToLocal("mte.Stepper.input"), 1)
            .addOutputBus(translateToLocal("mte.Stepper.output"), 2)
            .addEnergyHatch(translateToLocal("mte.Stepper.energy"), 3)
            .addMaintenanceHatch(translateToLocal("mte.Stepper.maintenance"), 4)
            .toolTipFinisher();
    }

    @Override
    public boolean supportsVoidProtection() { return true; }

    @Override
    public boolean supportsBatchMode() { return true; }

    @Override
    public boolean supportsInputSeparation() { return true; }

    private int renderState() {
        if (!mMachine) return 0;
        return mMaxProgresstime > 0 && cycle != null ? cycle.code : -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected SoundResource getActivitySoundLoop() {
        // GT requires a non-null enum to start the custom loop below.
        return SoundResource.GT_MACHINES_MULTI_PRECISE_LOOP;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        ForgeDirection front = tile.getFrontFacing();
        ForgeDirection left = front.getRotation(ForgeDirection.UP);
        return new GTSoundLoop(new ResourceLocation(Tags.MODID, "projection_stepper"), tile, false, true,
            tile.getXCoord() + .5f - 3 * (front.offsetX + left.offsetX), tile.getYCoord() + .7f,
            tile.getZCoord() + .5f - 3 * (front.offsetZ + left.offsetZ));
    }

    @SideOnly(Side.CLIENT)
    private void playStageSound(IGregTechTileEntity tile) {
        if (clientTick < cycle.start || clientTick >= cycle.end || activitySoundLoop == null) return;
        boolean flash = cycle.exposing(clientTick);
        if (flash == cycle.exposing(clientTick - 1) || !tile.isActive() || tile.isMuffled()) return;

        float x = activitySoundLoop.getXPosF(), y = activitySoundLoop.getYPosF(), z = activitySoundLoop.getZPosF();
        Entity listener = Minecraft.getMinecraft().renderViewEntity;
        if (listener == null || listener.getDistanceSq(x, y, z) > 16 * 16) return;
        // The slide sample spans six ticks at normal pitch. Match the installed drive's travel time.
        tile.getWorld().playSound(x, y, z, Tags.MODID + (flash ? ":stepper_shutter" : ":stepper_slide"),
            flash ? .35f : .45f, flash ? 1f : 6f / cycle.stepTicks, false);
    }

    @Override
    public boolean needsClientTick() { return true; }

    @Override
    public void onPostTick(IGregTechTileEntity tile, long tick) {
        super.onPostTick(tile, tick);
        if (tile.isServerSide()) {
            int state = renderState();
            if (state != displayState || (state > 0 && mProgresstime == 0)) {
                displayState = state;
                tile.issueTileUpdate();
            }
        } else if (cycle != null && clientTick < cycle.duration) {
            clientTick++;
            playStageSound(tile);
        }
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        buffer.writeShort(renderState());
        buffer.writeShort(mProgresstime);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        displayState = buffer.readShort();
        clientTick = buffer.readUnsignedShort();
        cycle = displayState > 0 ? new ExposureCycle(displayState) : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float partialTick) {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        if (displayState == 0 || tile == null) return;
        ProjectionStepperRenderer.render(tile.getFrontFacing(), cycle, x, y, z, clientTick + partialTick);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        ForgeDirection front = getBaseMetaTileEntity().getFrontFacing();
        ForgeDirection left = front.getRotation(ForgeDirection.UP);
        double cx = x + .5 - 4.5 * left.offsetX - 2.5 * front.offsetX;
        double cz = z + .5 - 4.5 * left.offsetZ - 2.5 * front.offsetZ;
        double halfX = front.offsetX == 0 ? 5 : 4;
        double halfZ = front.offsetZ == 0 ? 5 : 4;
        return AxisAlignedBB.getBoundingBox(cx - halfX, y - 2, cz - halfZ, cx + halfX, y + 6, cz + halfZ);
    }
}
