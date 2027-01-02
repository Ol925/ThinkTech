package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.casing.Casings.RobustTungstenSteelMachineCasing;
import static gregtech.api.casing.Casings.TitaniumPipeCasing;
import static gregtech.api.enums.HatchElement.*;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static net.minecraft.util.StatCollector.translateToLocal;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.client.MachineSounds;
import com.OL925.ThinkTech.client.MeltSpinnerRenderer;
import com.OL925.ThinkTech.common.block.CoaterComponent;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.gui.ThT_MeltSpinnerGui;
import com.google.common.collect.ImmutableMap;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.Flip;
import com.gtnewhorizon.structurelib.alignment.enumerable.Rotation;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import bartworks.API.BorosilicateGlass;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.casing.Casings;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.structure.error.TranslatableText;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.client.GTSoundLoop;
import gregtech.client.volumetric.LinearSound;
import gregtech.common.blocks.ItemMachines;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.render.IMTERenderer;
import gregtech.common.tileentities.machines.IDualInputHatch;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.MTEHatchSolidifier;
import io.netty.buffer.ByteBuf;

public class ThT_MeltSpinner extends MTEExtendedPowerMultiBlockBase<ThT_MeltSpinner>
    implements ISurvivalConstructable, IMTERenderer {

    private static final String MAIN = "main";
    private static final int MAX_HATCHES = 153 / 2; // Half of the tungstensteel casing positions, rounded down.
    private static final int MAX_PARALLELS = 8;
    private static final int COOLANT_PER_PARALLEL = 125;
    public static final double COOLING_SPEED_MULTIPLIER = 1.25;
    private static final ITexture CASING = RobustTungstenSteelMachineCasing.getCasingTexture();
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING, TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_spinner")).extFacing().build() };
    private static final ITexture[] ACTIVE = { CASING, FRONT[1], TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_spinner_active")).extFacing().glow().build() };

    private byte glassTier;
    private CoaterComponent roller;
    private int activeParallels;
    private int displayState;
    @SideOnly(Side.CLIENT)
    private MeltSpinnerRenderer renderer;

    public ThT_MeltSpinner(int id, String name, String regional) {
        super(id, name, regional);
    }

    private ThT_MeltSpinner(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_MeltSpinner(mName);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
            && rotation == Rotation.NORMAL && flip == Flip.NONE;
    }

    private static final class Definition {
        // Top to bottom, front to back. '-' is mandatory air, spaces are outside the machine.
        static final IStructureDefinition<ThT_MeltSpinner> INSTANCE = StructureDefinition.<ThT_MeltSpinner>builder()
            .addShape(MAIN, transpose(new String[][] {
                { "           ", "    VVV    ", "    VVV    ", "           ", "           " },
                { "           ", "    VVV    ", "    VVV    ", "           ", "           " },
                { " CCCCCCCCC ", " CCCBBCCCC ", " CCCBBCCCC ", " CCCCCCCCC ", " CCCCCCCCC " },
                { " CGGGGGGGC ", "PC-------CP", "PC--N----CP", "PC-------CP", " CCCCCCCCC " },
                { " CGGGGGGGC ", "-C-------C-", "-C-------C-", "PC-KKK---CP", " CCCCCCCCC " },
                { " CGGGGGGGC ", "-C-------C-", "-C-------C-", "PC-KKKRR-CP", " CCCCCCCCC " },
                { " CGGGGGGGC ", "PC-------CP", "PC-------CP", "PC-KKKRR-CD", " CCCCCCCCC " },
                { " CCCC~CCCC ", " CCCCCCCCC ", " CCCCCCCCC ", " CCCCCCCCC ", " CCCCCCCCC " }
            }))
            // These counts guide auto-placement only. A zero permits a manual hatch without requesting one.
            .addElement('C', buildHatchAdder(ThT_MeltSpinner.class)
                .atLeast(ImmutableMap.of(InputHatch, 1, OutputHatch, 0, OutputBus, 1, Maintenance, 1,
                    Energy.or(ExoticEnergy), 1))
                .hatchItemFilterAnd(m -> stack -> !(ItemMachines.getMetaTileEntity(stack) instanceof IDualInputHatch))
                .casingIndex(RobustTungstenSteelMachineCasing.getTextureId()).hint(1)
                .buildAndChain(RobustTungstenSteelMachineCasing.asElement()))
            .addElement('P', TitaniumPipeCasing.asElement())
            .addElement('V', Casings.TungstensteelFireboxCasing.asElement())
            .addElement('B', Casings.NichromeCoilBlock.asElement())
            .addElement('N', ofBlock(thtCasings0, ThTCasings0.SLIT_NOZZLE))
            .addElement('R', ofBlock(thtCasings0, ThTCasings0.WEB_ROLLER))
            .addElement('K', CoaterComponent.component(CoaterComponent.Kind.COOLING, (m, r) -> m.roller = r, m -> m.roller))
            .addElement('G', withChannel("glass", BorosilicateGlass.ofBoroGlass((byte) 0, (byte) 4, (byte) 13,
                (m, tier) -> m.glassTier = tier, m -> m.glassTier)))
            // Keep the legacy normal energy hatch position in the right pipe gallery.
            .addElement('D', buildHatchAdder(ThT_MeltSpinner.class).atLeast(ImmutableMap.of(Energy, 0))
                .casingIndex(TitaniumPipeCasing.getTextureId()).hint(2).buildAndChain(TitaniumPipeCasing.asElement()))
            .build();
    }

    @Override
    public IStructureDefinition<ThT_MeltSpinner> getStructureDefinition() {
        return Definition.INSTANCE;
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        buildPiece(MAIN, trigger, hintsOnly, 5, 7, 0);
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(MAIN, trigger, 5, 7, 0, budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        glassTier = 0;
        roller = null;
        if (checkPiece(MAIN, 5, 7, 0, errors)) {
            // The energy list also includes the optional pipe gallery hatch.
            int hatches = mInputHatches.size() + mOutputHatches.size() + mOutputBusses.size()
                + mMaintenanceHatches.size() + mEnergyHatches.size() + mExoticEnergyHatches.size();
            if (hatches > MAX_HATCHES) {
                errors.add(StructureErrors.of("mte.MS.tooManyHatches", TranslatableText.literal(hatches),
                    TranslatableText.literal(MAX_HATCHES)));
            }
        }
        if (!errors.isEmpty()) roller = null;
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.MeltSpinner;
    }

    @Override
    public int getMaxParallelRecipes() {
        return roller == null ? 0 : MAX_PARALLELS;
    }

    @Override
    public boolean supportsSingleRecipeLocking() { return true; }

    @Override
    public boolean supportsBatchMode() { return true; }

    @Override
    public boolean supportsVoidProtection() { return true; }

    // GT collects all tanks in each input hatch and deduplicates ME fluids.
    @Override
    public boolean addInputHatchToMachineList(IGregTechTileEntity tile, int texture) {
        return tile != null && tile.getMetaTileEntity() instanceof MTEHatchInput hatch
            && !(hatch instanceof MTEHatchSolidifier) && super.addInputHatchToMachineList(tile, texture);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            @Override
            protected CheckRecipeResult applyRecipe(GTRecipe recipe, ParallelHelper helper,
                OverclockCalculator calculator, CheckRecipeResult result) {
                CheckRecipeResult applied = super.applyRecipe(recipe, helper, calculator, result);
                if (applied.wasSuccessful()) {
                    // Batch mode adds sequential work. Only simultaneous parallels drive the jets and power draw.
                    activeParallels = calculator.getCurrentParallel();
                    if (!mOutputHatches.isEmpty()) applyOptionalCooling();
                }
                return applied;
            }

            // GT has already selected one melt and calculated the batch. Cooling must never limit its parallels.
            private void applyOptionalCooling() {
                int required = COOLANT_PER_PARALLEL * getCurrentParallels();
                FluidStack coolant = FluidRegistry.getFluidStack("ic2coolant", required);
                if (coolant == null) return;

                long available = 0;
                for (FluidStack stack : inputFluids) {
                    if (coolant.isFluidEqual(stack)) available += stack.amount;
                }
                if (available < required) return;
                FluidStack hot = GTModHandler.getHotCoolant(required);
                if (hot == null || !canOutputAll(new FluidStack[] { hot })) return;

                // Drain only the stacks in GT's matched input group, after checking both sides of the loop.
                for (FluidStack stack : inputFluids) {
                    if (!coolant.isFluidEqual(stack)) continue;
                    int drained = Math.min(required, stack.amount);
                    stack.amount -= drained;
                    required -= drained;
                    if (required == 0) break;
                }
                overwriteOutputFluids(hot);
                overwriteCalculatedDuration((int) Math.ceil(getDuration() / COOLING_SPEED_MULTIPLIER));
            }

            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                if (roller == null || roller.tier < recipe.mSpecialValue) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(recipe.mSpecialValue);
                }
                return super.validateRecipe(recipe);
            }

            @Override
            protected OverclockCalculator createOverclockCalculator(GTRecipe recipe) {
                return super.createOverclockCalculator(recipe).setNoOverclock(true)
                    .setDurationModifier(CoaterComponent.coolingSpeed(recipe.mSpecialValue) / roller.rating);
            }
        }.setMaxTierSkips(0).setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new ThT_MeltSpinnerGui(this);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        return new MultiblockTooltipBuilder().addMachineType(translateToLocal("mte.MS"))
            .addInfo(translateToLocal("mte.MS.process"))
            .addInfo(translateToLocal("mte.MS.parallel"))
            .addInfo(translateToLocal("mte.MS.speed"))
            .addInfo(translateToLocal("mte.MS.cooling"))
            .addInfo(translateToLocal("mte.common.tooltips4"))
            .addInfo(translateToLocal("mte.common.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginStructureBlock(11, 8, 5, false)
            .addController(translateToLocal("mte.MS.controller"))
            .addStructureInfo(translateToLocal("mte.MS.shell"))
            .addStructureInfo(translateToLocal("mte.MS.tower"))
            .addStructureInfo(translateToLocal("mte.MS.rollers"))
            .addStructureInfo(translateToLocal("mte.MS.pipes"))
            .addStructureInfo(translateToLocalFormatted("mte.MS.ports", MAX_HATCHES))
            .addInputHatch(translateToLocal("mte.MS.inputs"))
            .addOutputHatch(translateToLocal("mte.MS.hot"))
            .addMaintenanceHatch(translateToLocal("mte.MS.maintenance"))
            .addOutputBus(translateToLocal("mte.MS.bus"))
            .addEnergyHatch(translateToLocal("mte.MS.energy"))
            .toolTipFinisher();
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("spinnerParallels", activeParallels);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        // Before batch mode was supported, GT's saved recipe count was also the number of active jets.
        activeParallels = tag.getInteger(tag.hasKey("spinnerParallels") ? "spinnerParallels" : "lastParallel");
    }

    // Low 3 bits: roller tier (0 = unformed), next 4: active jets, high bit: coolant loop.
    public int getDisplayState() {
        if (!mMachine || roller == null) return 0;
        if (mMaxProgresstime <= 0) return roller.tier;
        boolean enhanced = mOutputFluids != null && mOutputFluids.length > 0;
        return roller.tier | (Math.min(MAX_PARALLELS, activeParallels) << 3) | (enhanced ? 128 : 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected SoundResource getActivitySoundLoop() {
        return MachineSounds.CUSTOM_LOOP;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        // Use the renderer's synchronized state, even when the rollers are outside the camera view.
        return new GTSoundLoop(new ResourceLocation(Tags.MODID, "melt_spinner"), getBaseMetaTileEntity(), false, true) {
            @Override
            public float getPitch() {
                int tier = displayState & 7;
                float cooling = (displayState & 128) != 0 ? .05f : 0f;
                // Follow GT's fade for spin-up and coast-down, keeping the 8x roller speed in a comfortable range.
                return .70f + super.getVolume() * (.12f + .08f * tier + cooling);
            }

            @Override
            public float getVolume() {
                int jets = (displayState >> 3) & 15;
                return super.getVolume() * (.76f + .03f * jets);
            }
        }.setPosition(new LinearSound(this, -1, 2, 2, 2, 2, 2, 24));
    }

    @Override
    public boolean needsClientTick() { return true; }

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (base.isServerSide()) {
            int state = getDisplayState();
            if (state != displayState) {
                displayState = state;
                base.issueTileUpdate();
            }
        } else {
            tickRenderer();
        }
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        buffer.writeByte(getDisplayState());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        displayState = buffer.readUnsignedByte();
    }

    @SideOnly(Side.CLIENT)
    private void tickRenderer() {
        if (displayState == 0) renderer = null;
        else if (renderer != null) renderer.tick(displayState);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float partialTick) {
        if (displayState == 0 || getBaseMetaTileEntity() == null) return;
        if (renderer == null) renderer = new MeltSpinnerRenderer();
        renderer.render(getBaseMetaTileEntity().getFrontFacing(), displayState, x, y, z, partialTick);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        ForgeDirection front = getBaseMetaTileEntity().getFrontFacing();
        double cx = x + 0.5 - 2 * front.offsetX, cz = z + 0.5 - 2 * front.offsetZ;
        double rx = front.offsetX == 0 ? 5.5 : 2.5, rz = front.offsetZ == 0 ? 5.5 : 2.5;
        return AxisAlignedBB.getBoundingBox(cx - rx, y, cz - rz, cx + rx, y + 8.1, cz + rz);
    }
}
