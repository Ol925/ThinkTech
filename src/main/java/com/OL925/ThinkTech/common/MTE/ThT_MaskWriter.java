package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.PUMP;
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

import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.client.MaskWriterRenderer;
import com.OL925.ThinkTech.common.block.CoaterComponent;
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
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.client.GTSoundLoop;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;

public class ThT_MaskWriter extends MTEExtendedPowerMultiBlockBase<ThT_MaskWriter>
    implements ISurvivalConstructable, IMTERenderer {

    private static final String MAIN = "main";
    private static final int OFFSET_X = 3, OFFSET_Y = 4, OFFSET_Z = 1;
    // BlockReinforced registers Plascrete on page 1, slot 80 + meta 2 (also used by MTECleanroom).
    private static final int PLASCRETE_TEXTURE = 210;
    private int columnTier;
    private int displayState;
    private static final ITexture CASING = TextureFactory.of(Textures.BlockIcons.BLOCK_PLASCRETE);
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING, TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_mask_writer")).extFacing().build() };
    private static final ITexture[] ACTIVE = { CASING, FRONT[1], TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_mask_writer_active")).extFacing().glow().build() };

    public ThT_MaskWriter(int id, String name, String regional) {
        super(id, name, regional);
    }

    private ThT_MaskWriter(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_MaskWriter(mName);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
            && rotation == Rotation.NORMAL && flip == Flip.NONE;
    }

    private static final class Definition {
        private static IStructureElement<ThT_MaskWriter> port(IHatchElement<? super ThT_MaskWriter> type, int dot) {
            return buildHatchAdder(ThT_MaskWriter.class).atLeast(type)
                .casingIndex(PLASCRETE_TEXTURE).hint(dot).build();
        }

        private static IStructureElement<ThT_MaskWriter> column() {
            return withChannel("column", ofBlocksTiered((block, meta) -> {
                if (block != thtCasings0) return null;
                if (meta == ThTCasings0.BASIC_COLUMN) return 1;
                if (meta == ThTCasings0.PRECISION_COLUMN) return 2;
                return null;
            }, Arrays.asList(Pair.of(thtCasings0, ThTCasings0.BASIC_COLUMN),
                Pair.of(thtCasings0, ThTCasings0.PRECISION_COLUMN)), 0,
                (machine, tier) -> machine.columnTier = tier, machine -> machine.columnTier));
        }

        // Top to bottom, front to back: service cabinet | pump line | writing chamber | loading station.
        // '-' also keeps the recessed column, pump pipe and both loading trays clear.
        static final IStructureDefinition<ThT_MaskWriter> INSTANCE = StructureDefinition.<ThT_MaskWriter>builder()
            .addShape(MAIN, transpose(new String[][] {
                { "           ", "   WWWWW   ", "   WWWWW   ", "   WCFCW   ", "   WWWWW   ", "   WWWWW   " },
                { "           ", "   WW-WW   ", "WW WWUWW   ", "WW WC-CW   ", "WW WCCCW   ", "   WWWWW   " },
                { "           ", "   WW-WW   ", "VV WCGCW   ", "WW WC-CW   ", "WWCWCCCW   ", "   WWWWW   " },
                { "        WWW", "   WGGGWWWW", "WW C---CWWW", "WW C---CWWW", "WWCC---G   ", "   WGGGW   " },
                { "        ---", "   ~GGGWCWC", "WW C---CCCW", "WW-P---HWWW", "WWCC---G   ", "   WCJCW   " },
                { "        IiO", "   WRRRWWWW", "WW ZTTTSWCW", "WW ZTTTSWWW", "EMCZTTTS   ", "   WXXXW   " },
                { "        CCC", "   ACCCACCC", "CCCCCCCCCCC", "CCCCCCCCCCC", "CCCCCCCC   ", "   ACCCA   " }
            }))
            .addElement('W', ofBlock(GregTechAPI.sBlockReinforced, 2))
            .addElement('V', Casings.GrateMachineCasing.asElement())
            .addElement('C', ofBlock(thtCasings0, VACUUM_CASING))
            .addElement('G', ofChain(ofBlock(GregTechAPI.sBlockTintedGlass, 10), ofBlock(thtGlassCasings0, 0)))
            .addElement('A', ofBlock(thtCasings0, ThTCasings0.VIBRATION_ISOLATION_MOUNT))
            .addElement('T', ofBlock(thtCasings0, ThTCasings0.PRECISION_STAGE_BASE))
            .addElement('F', ofBlock(thtCasings0, ThTCasings0.ELECTRON_GUN))
            .addElement('U', column())
            .addElement('P', CoaterComponent.component(PUMP, (machine, pump) -> {}, machine -> null))
            .addElement('X', new StageElement<>(StageComponent.BASIC_DRIVE, true))
            .addElement('Z', new StageElement<>(StageComponent.BASIC_DRIVE, false))
            .addElement('R', new StageElement<>(StageComponent.GUIDE_RAIL, true))
            .addElement('S', new StageElement<>(StageComponent.GUIDE_RAIL, false))
            .addElement('H', new StageElement<>(StageComponent.INTERFEROMETER, true))
            .addElement('J', new StageElement<>(StageComponent.INTERFEROMETER, false))
            .addElement('I', port(InputBus, 1))
            .addElement('i', buildHatchAdder(ThT_MaskWriter.class).atLeast(InputBus)
                .casingIndex(PLASCRETE_TEXTURE).hint(1).buildAndChain(GregTechAPI.sBlockReinforced, 2))
            .addElement('O', port(OutputBus, 2))
            .addElement('E', port(Energy.or(ExoticEnergy), 3))
            .addElement('M', port(Maintenance, 4))
            .build();
    }

    @Override
    public IStructureDefinition<ThT_MaskWriter> getStructureDefinition() {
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
        columnTier = 0;
        if (checkPiece(MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) {
            checkHasInputBus(errors);
            checkHasOutputBus(errors);
            checkOneMaintenanceHatch(errors);
            checkExoticAndNormalEnergyHatches(errors);
        }
        if (!errors.isEmpty()) columnTier = 0;
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.MaskWriter;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                if (columnTier < recipe.mSpecialValue) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(recipe.mSpecialValue);
                }
                return super.validateRecipe(recipe);
            }
        }.setMaxTierSkips(0).setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType(translateToLocal("mte.MaskWriter"))
            .addInfo(translateToLocal("mte.MaskWriter.process"))
            .addInfo(translateToLocal("mte.MaskWriter.density"))
            .addInfo(translateToLocal("mte.MaskWriter.column"))
            .addInfo(translateToLocal("mte.common.tooltips4"))
            .addInfo(translateToLocal("mte.common.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginStructureBlock(11, 7, 6, false)
            .addController(translateToLocal("mte.MaskWriter.controller"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.shell"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.glass"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.clearance"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.stage"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.sensors"))
            .addStructureInfo(translateToLocal("mte.MaskWriter.beam"))
            .addInputBus(translateToLocal("mte.MaskWriter.input"), 1)
            .addOutputBus(translateToLocal("mte.MaskWriter.output"), 2)
            .addEnergyHatch(translateToLocal("mte.MaskWriter.energy"), 3)
            .addMaintenanceHatch(translateToLocal("mte.MaskWriter.maintenance"), 4)
            .toolTipFinisher();
    }

    @Override
    public boolean supportsVoidProtection() { return true; }

    @Override
    public boolean supportsBatchMode() { return true; }

    @Override
    public boolean supportsInputSeparation() { return true; }

    private int renderState() {
        return mMachine && columnTier > 0 ? columnTier | (mMaxProgresstime > 0 ? 4 : 0) : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected SoundResource getActivitySoundLoop() {
        // GT requires a non-null enum to start the custom loop below.
        return SoundResource.GT_MACHINES_NANOCHIP;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        ForgeDirection front = tile.getFrontFacing();
        ForgeDirection left = front.getRotation(ForgeDirection.UP);
        return new GTSoundLoop(new ResourceLocation(Tags.MODID, "mask_writer"), tile, false, true,
            tile.getXCoord() + .5f - 2 * (left.offsetX + front.offsetX), tile.getYCoord() + .6f,
            tile.getZCoord() + .5f - 2 * (left.offsetZ + front.offsetZ));
    }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base.isServerSide() && displayState != renderState()) {
            displayState = renderState();
            base.issueTileUpdate();
        }
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        buffer.writeByte(renderState());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        displayState = buffer.readUnsignedByte();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float partialTick) {
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        if (displayState == 0 || tile == null) return;
        MaskWriterRenderer.render(tile.getFrontFacing(), displayState, x, y, z,
            tile.getWorld().getTotalWorldTime() % 160 + partialTick);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        ForgeDirection front = getBaseMetaTileEntity().getFrontFacing();
        ForgeDirection left = front.getRotation(ForgeDirection.UP);
        // The loading station projects one block beyond the controller face.
        double cx = x + 0.5 - 2 * left.offsetX - 1.5 * front.offsetX;
        double cz = z + 0.5 - 2 * left.offsetZ - 1.5 * front.offsetZ;
        double halfX = front.offsetX == 0 ? 5.5 : 3;
        double halfZ = front.offsetZ == 0 ? 5.5 : 3;
        return AxisAlignedBB.getBoundingBox(cx - halfX, y - 2, cz - halfZ, cx + halfX, y + 5, cz + halfZ);
    }
}
