package com.OL925.ThinkTech.common.MTE;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static gregtech.api.enums.HatchElement.Dynamo;
import static gregtech.api.enums.HatchElement.ExoticDynamo;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.LaserSource;
import static gregtech.api.enums.HatchElement.Muffler;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofFrame;
import static gregtech.api.util.GTStructureUtility.ofSheetMetal;
import static gregtech.api.util.GTUtility.validMTEList;
import static net.minecraft.util.StatCollector.translateToLocal;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.client.MachineSounds;
import com.OL925.ThinkTech.common.init.ThTBlockLoader;
import com.OL925.ThinkTech.gui.ThT_50DFGui;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.Flip;
import com.gtnewhorizon.structurelib.alignment.enumerable.Rotation;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Materials;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.ErrorType;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.client.GTSoundLoop;
import gregtech.client.volumetric.LinearSound;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_50DF extends MTEExtendedPowerMultiBlockBase<ThT_50DF> implements ISurvivalConstructable {

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final int OFFSET_X = 23;
    private static final int OFFSET_Y = 8;
    private static final int OFFSET_Z = 5;

    private static final int CYCLE_TICKS = 20;
    private static final double EFFICIENCY_CEILING_OXYGEN = 3.25D;
    private static final double EFFICIENCY_CEILING_LIQUID_OXYGEN = 9.25D;
    private static final double COEFF_DIESEL_GAS = 0.20D;
    private static final double COEFF_ROCKET = 0.025D;

    private static final int MACHINEMODE_NORMAL = 0;
    private static final int MACHINEMODE_STORAGE = 1;
    public static final long INTERNAL_ENERGY_CAPACITY = 2_000_000_000L;

    private static final double POLLUTION_SCALE = 0.2D;
    private static final int MAX_POLLUTION_PER_SECOND = 2000;

    private static final IIconContainer OVERLAY_FRONT_50DF = Textures.BlockIcons
        .custom(Tags.MODID, "overlay_front_50df");
    private static final IIconContainer OVERLAY_FRONT_50DF_ACTIVE = Textures.BlockIcons
        .custom(Tags.MODID, "overlay_front_50df_active");
    private static final IIconContainer OVERLAY_FRONT_50DF_GLOW = Textures.BlockIcons
        .custom(Tags.MODID, "overlay_front_50df_glow");
    private static final IIconContainer OVERLAY_FRONT_50DF_ACTIVE_GLOW = Textures.BlockIcons
        .custom(Tags.MODID, "overlay_front_50df_active_glow");

    //spotless:off
    private static final String[][] SHAPE = new String[][]{
        {"                          ",
        "                          ",
        "                          ",
        "                          ",
        "MMMM                      ",
        "MJJM                      ",
        "MJJM                      ",
        "MJJM                      ",
        "MMMM                      ",
        "I  I                      ",
        "I  I                      "
    },{
        "                          ",
        "                          ",
        "                          ",
        " PP                       ",
        "MOOM                      ",
        "JLLJ                      ",
        "JLLJ                      ",
        "JLLJ                      ",
        "MGGM                      ",
        "                          ",
        "                          "
    },{
        "                          ",
        "                          ",
        "           IIII           ",
        " PP        I  I           ",
        "MOOM       I  I           ",
        "JLLJ       I  I           ",
        "JLLJ       I  I           ",
        "JLLJ       I  I           ",
        "MGGM       I  I           ",
        "           I  I           ",
        "           I  I           "
    },{
        "           MMMM           ",
        "           MMMM           ",
        "  R        MMMM           ",
        " RFR                      ",
        "MMMM       MMMM           ",
        "MJJM       MMMM           ",
        "MJJM       MMMM           ",
        "MJJM      E               ",
        "MMMM      E               ",
        "I  I     E E              ",
        "I  I     C C              "
    },{
        "           MMMM           ",
        "          BB   D          ",
        "  R       BMMMMD          ",
        " RFR      B    D          ",
        "  R       BMMMMD          ",
        "          BB   D          ",
        "          BMMMMD AGGA     ",
        "         EBE  BD ARRA     ",
        "         EBE  BD AGGA     ",
        "         EE    D          ",
        "          C               "
    },{
        "           MMMM           ",
        "           MMMM           ",
        "  R        MMMM           ",
        " RFR                      ",
        "  R        MMMM           ",
        " III PPPRRRMMMMD ARRA     ",
        " I I MPM   MMMM DQQQQD    ",
        " I I MPMRRERRR  DQQQQDDDD ",
        " I I MMM  E   B DQQQQDD~D ",
        " I I MMM E E   DQQQQQQCCC ",
        " I I I I C C    HHHHHH    "
    },{
        "                          ",
        "                          ",
        " PPP                      ",
        " PFP                      ",
        " PPPPPPPRRRRRRPPPPPPPP    ",
        "   PPPFFFFFFFFPDPAGGAP    ",
        "     PFPRRRRRR  D    DPPPP",
        "     PFFFFFFFFPPD    DDDDP",
        "     MFPRRRRRRBB        DP",
        "     MMM       DD    DDDDP",
        "                DDCCCDPPPP"
    },{
        "           MMMM           ",
        "           MMMM           ",
        "  R        MMMM           ",
        " RFR                      ",
        "  R        MMMM           ",
        " III PPPRRRMMMMD ARRA     ",
        " I I MPM   MMMM DQQQQD    ",
        " I I MPMRRERRR  DQQQQDDDD ",
        " I I MMM  E   B DQQQQDDDD ",
        " I I MMM E E   DQQQQQQCCC ",
        " I I I I C C    HHHHHH    "
    },{
        "           MMMM           ",
        "          BB   D          ",
        "  R       BMMMMD          ",
        " RFR      B    D          ",
        "  R       BMMMMD          ",
        "          BB   D          ",
        "          BMMMMD AGGA     ",
        "         EBE  BD ARRA     ",
        "         EBE  BD AGGA     ",
        "         EE    D          ",
        "          C               "
    },{
        "           MMMM           ",
        "           MMMM           ",
        "  R        MMMM           ",
        " RFR                      ",
        "MMMM       MMMM           ",
        "MJJM       MMMM           ",
        "MJJM       MMMM           ",
        "MJJM      E               ",
        "MMMM      E               ",
        "I  I     E E              ",
        "I  I     C C              "
    },{
        "                          ",
        "                          ",
        "           IIII           ",
        " PP        I  I           ",
        "MNNM       I  I           ",
        "JKKJ       I  I           ",
        "JKKJ       I  I           ",
        "JKKJ       I  I           ",
        "MGGM       I  I           ",
        "           I  I           ",
        "           I  I           "
    },{
        "                          ",
        "                          ",
        "                          ",
        " PP                       ",
        "MNNM                      ",
        "JKKJ                      ",
        "JKKJ                      ",
        "JKKJ                      ",
        "MGGM                      ",
        "                          ",
        "                          "
    },{
        "                          ",
        "                          ",
        "                          ",
        "                          ",
        "MMMM                      ",
        "MJJM                      ",
        "MJJM                      ",
        "MJJM                      ",
        "MMMM                      ",
        "I  I                      ",
        "I  I                      "
    }};
    //spotless:on

    private static IStructureDefinition<ThT_50DF> STRUCTURE_DEFINITION = null;

    private long currentEfficiencyBp = 0L;
    private boolean usingLiquidOxygen = false;
    private long lastFuelRate = 0L;
    private long lastOxRate = 0L;
    private long lastLubRate = 0L;
    private long lastN2Rate = 0L;
    private long lastDwRate = 0L;
    private long internalEnergy = 0L;
    private long lastDischargeRate = 0L;
    private boolean generatedThisTick = false;
    private int activeFuelThreadCount = 0;
    private String activeFuelSummary = "";
    private String activeFuelRatesEncoded = "";

    public String getActiveFuelRatesEncoded() {
        return activeFuelRatesEncoded == null ? "" : activeFuelRatesEncoded;
    }

    public void setActiveFuelRatesEncoded(String value) {
        this.activeFuelRatesEncoded = value == null ? "" : value;
    }

    private static final class FuelCandidate {

        final FluidStack unitProto;
        long available;
        final int fuelValue;
        final double coeff;

        FuelCandidate(FluidStack unitProto, long available, int fuelValue, double coeff) {
            this.unitProto = unitProto;
            this.available = available;
            this.fuelValue = fuelValue;
            this.coeff = coeff;
        }
    }

    private static final class FuelBurnEntry {

        final FluidStack unitProto;
        final long burned;
        final int fuelValue;
        final double coeff;

        FuelBurnEntry(FluidStack unitProto, long burned, int fuelValue, double coeff) {
            this.unitProto = unitProto;
            this.burned = burned;
            this.fuelValue = fuelValue;
            this.coeff = coeff;
        }
    }

    public long getInternalEnergy() {
        return internalEnergy;
    }

    public void setInternalEnergy(long value) {
        this.internalEnergy = Math.max(0L, Math.min(INTERNAL_ENERGY_CAPACITY, value));
    }

    public ThT_50DF(int aID, String aName, String aNameRegional) {
        super(aID, aName, aNameRegional);
    }

    public ThT_50DF(String aName) {
        super(aName);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new ThT_50DF(this.mName);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
            && rotation == Rotation.NORMAL
            && flip == Flip.NONE;
    }

    @Override
    public IStructureDefinition<ThT_50DF> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<ThT_50DF>builder()
                .addShape(STRUCTURE_PIECE_MAIN, SHAPE)
                .addElement(
                    'A',
                    buildHatchAdder(ThT_50DF.class).atLeast(InputHatch, Muffler)
                        .casingIndex(Casings.SolidSteelMachineCasing.textureId)
                        .hint(1)
                        .buildAndChain(Casings.SolidSteelMachineCasing.asElement()))
                .addElement('B', Casings.TungstensteelPipeCasing.asElement())
                .addElement('C', Casings.TungstensteelFireboxCasing.asElement())
                .addElement('D', Casings.RobustTungstenSteelMachineCasing.asElement())
                .addElement(
                    'E',
                    buildHatchAdder(ThT_50DF.class).atLeast(Dynamo, ExoticDynamo, LaserSource)
                        .casingIndex(Casings.TungstensteelTurbineCasing.textureId)
                        .hint(2)
                        .buildAndChain(Casings.TungstensteelTurbineCasing.asElement()))
                .addElement('F', Casings.KanthalCoilBlock.asElement())
                .addElement('G', Casings.ChemicallyInertMachineCasing.asElement())
                .addElement('H', ofFrame(Materials.Steel))
                .addElement('I', ofFrame(Materials.Polytetrafluoroethylene))
                .addElement('J', Casings.ReinforcedGlass.asElement())
                .addElement('K', ofBlock(GregTechAPI.sBlockMetal1, 3))
                .addElement('L', ofBlock(GregTechAPI.sBlockMetal8, 6))
                .addElement('M', ofBlock(GregTechAPI.sBlockReinforced, 2))
                .addElement('N', ofSheetMetal(Materials.Copper))
                .addElement('O', ofSheetMetal(Materials.Zinc))
                .addElement('P', ofSheetMetal(Materials.TungstenSteel))
                .addElement('Q', ofBlock(ThTBlockLoader.thtCasings0, 3))
                .addElement('R', ofBlock(ThTBlockLoader.thtGlassCasings0, 0))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, OFFSET_X, OFFSET_Y, OFFSET_Z);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            OFFSET_X,
            OFFSET_Y,
            OFFSET_Z,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        if (!checkPiece(STRUCTURE_PIECE_MAIN, OFFSET_X, OFFSET_Y, OFFSET_Z, errors)) return;
        checkHasInputHatch(errors);
        checkHasMufflerHatch(errors);
        if (mDynamoHatches.isEmpty() && mExoticDynamoHatches.isEmpty()) {
            errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, Dynamo, 0, 1));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected SoundResource getActivitySoundLoop() {
        return MachineSounds.CUSTOM_LOOP;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected @NotNull GTSoundLoop createSoundLoop(SoundResource activitySound) {
        return MachineSounds.loop(getBaseMetaTileEntity(), "engine_50df",
            new LinearSound(this, -20, 2, 1, -3, 2, 1, 40));
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity te, ForgeDirection side, ForgeDirection facing, int colorIndex,
        boolean active, boolean redstone) {
        ITexture baseCasing = Casings.RobustTungstenSteelMachineCasing.getCasingTexture();
        if (side == facing) {
            if (active) {
                return new ITexture[] { baseCasing,
                    TextureFactory.builder()
                        .addIcon(OVERLAY_FRONT_50DF_ACTIVE)
                        .extFacing()
                        .build(),
                    TextureFactory.builder()
                        .addIcon(OVERLAY_FRONT_50DF_ACTIVE_GLOW)
                        .extFacing()
                        .glow()
                        .build() };
            }
            return new ITexture[] { baseCasing,
                TextureFactory.builder()
                    .addIcon(OVERLAY_FRONT_50DF)
                    .extFacing()
                    .build(),
                TextureFactory.builder()
                    .addIcon(OVERLAY_FRONT_50DF_GLOW)
                    .extFacing()
                    .glow()
                    .build() };
        }
        return new ITexture[] { baseCasing };
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(translateToLocalFormatted("mte.common.tooltips3"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips1"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips2"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips3"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips4"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips5"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips6"))
            .addInfo(translateToLocalFormatted("mte.50DF.tooltips7"))
            .addInfo(translateToLocal("mte.common.author"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginStructureBlock(26, 11, 13, false)
            .addController("(23, 8, 5)")
            .addInputHatch(Casings.SolidSteelMachineCasing.getLocalizedName(), 1)
            .addMufflerHatch(Casings.SolidSteelMachineCasing.getLocalizedName(), 1)
            .addDynamoHatch(Casings.TungstensteelTurbineCasing.getLocalizedName(), 2)
            .toolTipFinisher();
        return tt;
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
    public boolean showRecipeTextInGUI() {
        return false;
    }

    @Nonnull
    @Override
    public Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.asList(RecipeMaps.dieselFuels, RecipeMaps.gasTurbineFuels, RecipeMaps.rocketFuels);
    }

    @Override
    public int getPollutionPerSecond(ItemStack aStack) {
        if (this.lEUt <= 0L) return 0;
        return (int) Math.min(MAX_POLLUTION_PER_SECOND, Math.round(Math.sqrt(this.lEUt) * POLLUTION_SCALE));
    }

    @Override
    public boolean supportsMachineModeSwitch() {
        return true;
    }

    @Override
    public int nextMachineMode() {
        return machineMode == MACHINEMODE_NORMAL ? MACHINEMODE_STORAGE : MACHINEMODE_NORMAL;
    }

    @Override
    public String getMachineModeName() {
        return translateToLocal("mte.50DF.mode." + machineMode);
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer aPlayer, float aX, float aY, float aZ,
        ItemStack aTool) {
        setMachineMode(nextMachineMode());
        GTUtility.sendChatToPlayer(
            aPlayer,
            translateToLocalFormatted("gt.interact.desc.mb.mode", getMachineModeName()));
    }

    @Nonnull
    @Override
    protected MTEMultiBlockBaseGui<?> getGui() {
        return new ThT_50DFGui(this);
    }

    @Nonnull
    @Override
    public CheckRecipeResult checkProcessing() {
        ArrayList<FluidStack> storedFluids = getStoredFluids();
        if (storedFluids.isEmpty()) {
            clearActiveCycleStats();
            return CheckRecipeResultRegistry.NO_FUEL_FOUND;
        }

        FluidStack liquidOxygenProto = Materials.LiquidOxygen.getFluid(1);
        FluidStack oxygenProto = Materials.Oxygen.getGas(1);
        FluidStack lubricantProto = Materials.Lubricant.getFluid(1);
        FluidStack nitrogenProto = Materials.Nitrogen.getGas(1);
        FluidStack distilledWaterProto = GTModHandler.getDistilledWater(1);

        long lo2Avail = findFluidAmount(liquidOxygenProto, storedFluids);
        long o2Avail = findFluidAmount(oxygenProto, storedFluids);

        final boolean useLO2;
        final FluidStack oxProto;
        final long oxAvail;
        final double maxEff;
        if (lo2Avail > 0L) {
            useLO2 = true;
            oxProto = liquidOxygenProto;
            oxAvail = lo2Avail;
            maxEff = EFFICIENCY_CEILING_LIQUID_OXYGEN;
        } else if (o2Avail > 0L) {
            useLO2 = false;
            oxProto = oxygenProto;
            oxAvail = o2Avail;
            maxEff = EFFICIENCY_CEILING_OXYGEN;
        } else {
            clearActiveCycleStats();
            return SimpleCheckRecipeResult.ofFailure("tht_50df_no_oxidizer");
        }

        Map<Fluid, FuelCandidate> candidateMap = new LinkedHashMap<>();

        for (FluidStack fs : storedFluids) {
            if (fs == null || fs.getFluid() == null || fs.amount <= 0) continue;
            if (isSameFluid(fs, liquidOxygenProto) || isSameFluid(fs, oxygenProto)
                || isSameFluid(fs, lubricantProto)
                || isSameFluid(fs, nitrogenProto)
                || isSameFluid(fs, distilledWaterProto)) {
                continue;
            }

            Fluid fluid = fs.getFluid();
            FuelCandidate existing = candidateMap.get(fluid);
            if (existing != null) {
                existing.available += fs.amount;
                continue;
            }

            GTRecipe recipe = RecipeMaps.dieselFuels.getBackend()
                .findFuel(fs);
            double coeff = COEFF_DIESEL_GAS;
            if (recipe == null || recipe.mSpecialValue <= 0) {
                recipe = RecipeMaps.gasTurbineFuels.getBackend()
                    .findFuel(fs);
                coeff = COEFF_DIESEL_GAS;
            }
            if (recipe == null || recipe.mSpecialValue <= 0) {
                recipe = RecipeMaps.rocketFuels.getBackend()
                    .findFuel(fs);
                coeff = COEFF_ROCKET;
            }
            if (recipe != null && recipe.mSpecialValue > 0) {
                candidateMap.put(fluid, new FuelCandidate(copyUnit(fs), fs.amount, recipe.mSpecialValue, coeff));
            }
        }

        if (candidateMap.isEmpty()) {
            clearActiveCycleStats();
            return CheckRecipeResultRegistry.NO_FUEL_FOUND;
        }

        long lubAvail = findFluidAmount(lubricantProto, storedFluids);
        long n2Avail = findFluidAmount(nitrogenProto, storedFluids);
        long dwAvail = findFluidAmount(distilledWaterProto, storedFluids);

        if (lubAvail <= 0L || n2Avail <= 0L || dwAvail <= 0L) {
            clearActiveCycleStats();
            return SimpleCheckRecipeResult.ofFailure("tht_50df_missing_aux");
        }

        long maxByLub = (lubAvail > Long.MAX_VALUE / 50L) ? Long.MAX_VALUE : lubAvail * 50L;
        long maxByN2 = n2Avail / 2L;
        long maxByDw = dwAvail;
        long perThreadBudget = Math.min(maxByLub, Math.min(maxByN2, maxByDw));
        if (perThreadBudget <= 0L) {
            clearActiveCycleStats();
            return SimpleCheckRecipeResult.ofFailure("tht_50df_missing_aux");
        }

        List<FuelCandidate> candidates = new ArrayList<>(candidateMap.values());
        candidates.sort((a, b) -> {
            int cmp = Integer.compare(b.fuelValue, a.fuelValue);
            if (cmp != 0) return cmp;
            return Double.compare(a.coeff, b.coeff);
        });

        List<FuelBurnEntry> burnedFuels = new ArrayList<>(candidates.size());
        long totalActualFuel = 0L;
        long maxSingleFuel = 0L;

        for (FuelCandidate candidate : candidates) {
            long want = Math.min(candidate.available, perThreadBudget);
            if (want <= 0L) continue;
            long drained = depleteFluid(candidate.unitProto, want);
            if (drained > 0L) {
                burnedFuels.add(new FuelBurnEntry(candidate.unitProto, drained, candidate.fuelValue, candidate.coeff));
                totalActualFuel = (totalActualFuel > Long.MAX_VALUE - drained) ? Long.MAX_VALUE
                    : totalActualFuel + drained;
                if (drained > maxSingleFuel) {
                    maxSingleFuel = drained;
                }
            }
        }

        if (maxSingleFuel <= 0L) {
            clearActiveCycleStats();
            return CheckRecipeResultRegistry.NO_FUEL_FOUND;
        }

        long lubConsume = (maxSingleFuel > Long.MAX_VALUE - 49L) ? Long.MAX_VALUE / 50L + 1L
            : Math.max(1L, (maxSingleFuel + 49L) / 50L);
        long n2Consume = (maxSingleFuel > Long.MAX_VALUE / 2L) ? Long.MAX_VALUE : maxSingleFuel * 2L;
        long dwConsume = maxSingleFuel;

        long actualLub = depleteFluid(lubricantProto, lubConsume);
        long actualN2 = depleteFluid(nitrogenProto, n2Consume);
        long actualDw = depleteFluid(distilledWaterProto, dwConsume);
        long actualOx = depleteFluid(oxProto, oxAvail);

        this.updateSlots();

        if (actualOx <= 0L) {
            clearActiveCycleStats();
            return SimpleCheckRecipeResult.ofFailure("tht_50df_no_oxidizer");
        }

        double totalBaseEU = 0.0D;
        double totalCycleEU = 0.0D;
        StringBuilder summary = new StringBuilder();
        StringBuilder ratesEncoded = new StringBuilder();

        for (FuelBurnEntry entry : burnedFuels) {
            double ratio = (double) actualOx / (double) entry.burned;
            double eff = maxEff * Math.exp(-entry.coeff / ratio);
            double baseEU = (double) entry.burned * (double) entry.fuelValue;
            totalBaseEU += baseEU;
            totalCycleEU += baseEU * eff;
            if (summary.length() > 0) summary.append(", ");
            summary.append(entry.unitProto.getLocalizedName());
            String regName = FluidRegistry.getFluidName(entry.unitProto.getFluid());
            if (regName != null && !regName.isEmpty()) {
                if (ratesEncoded.length() > 0) ratesEncoded.append(';');
                ratesEncoded.append(regName)
                    .append('=')
                    .append(entry.burned);
            }
        }

        double weightedEff = totalBaseEU > 0.0D ? totalCycleEU / totalBaseEU : 0.0D;
        long effBp = Math.round(weightedEff * 10000.0D);
        long eut = (totalCycleEU >= (double) Long.MAX_VALUE * (double) CYCLE_TICKS) ? Long.MAX_VALUE
            : (long) (totalCycleEU / (double) CYCLE_TICKS);

        this.lEUt = eut;
        this.mEfficiency = 10000;
        this.mEfficiencyIncrease = 0;
        this.mMaxProgresstime = CYCLE_TICKS;
        this.mProgresstime = 0;

        this.currentEfficiencyBp = effBp;
        this.usingLiquidOxygen = useLO2;
        this.activeFuelThreadCount = burnedFuels.size();
        this.activeFuelSummary = summary.toString();
        this.activeFuelRatesEncoded = ratesEncoded.toString();
        this.lastFuelRate = totalActualFuel;
        this.lastOxRate = actualOx;
        this.lastLubRate = actualLub;
        this.lastN2Rate = actualN2;
        this.lastDwRate = actualDw;

        return CheckRecipeResultRegistry.GENERATING;
    }

    @Override
    public void onPostTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        generatedThisTick = false;
        super.onPostTick(aBaseMetaTileEntity, aTick);
        if (aBaseMetaTileEntity.isServerSide()) {
            if (mMachine && aBaseMetaTileEntity.isAllowedToWork()
                && machineMode == MACHINEMODE_NORMAL
                && !generatedThisTick
                && internalEnergy > 0L) {
                lastDischargeRate = dischargeInternalEnergyToDynamos();
            } else {
                lastDischargeRate = 0L;
            }
        }
    }

    @Override
    public boolean onRunningTick(ItemStack aStack) {
        if (this.getBaseMetaTileEntity()
            .isServerSide() && this.lEUt > 0L) {
            generatedThisTick = true;
            if (machineMode == MACHINEMODE_STORAGE) {
                long toPool = Math.min(this.lEUt, INTERNAL_ENERGY_CAPACITY - internalEnergy);
                internalEnergy += toPool;
                long overflow = this.lEUt - toPool;
                if (overflow > 0L) {
                    injectEnergyToDynamos(overflow);
                }
            } else {
                injectEnergyToDynamos(this.lEUt);
            }
        }
        return true;
    }

    private long dischargeInternalEnergyToDynamos() {
        long totalDischarged = 0L;
        for (MTEHatch hatch : validMTEList(mDynamoHatches)) {
            if (internalEnergy <= 0L) return totalDischarged;
            totalDischarged += dischargeIntoHatch(hatch);
        }
        for (MTEHatch hatch : validMTEList(mExoticDynamoHatches)) {
            if (internalEnergy <= 0L) return totalDischarged;
            totalDischarged += dischargeIntoHatch(hatch);
        }
        return totalDischarged;
    }

    private long dischargeIntoHatch(MTEHatch hatch) {
        if (internalEnergy <= 0L) return 0L;
        IGregTechTileEntity bte = hatch.getBaseMetaTileEntity();
        if (bte == null) return 0L;
        long maxV = hatch.maxEUOutput();
        long maxA = hatch.maxAmperesOut();
        if (maxV <= 0L || maxA <= 0L) return 0L;
        long maxOut = (maxV > Long.MAX_VALUE / maxA) ? Long.MAX_VALUE : maxV * maxA;
        long stored = bte.getStoredEU();
        long cap = hatch.maxEUStore();
        long freeSpace = Math.max(0L, cap - stored);
        long actualTransfer = Math.min(internalEnergy, Math.min(maxOut, freeSpace));
        if (actualTransfer > 0L) {
            hatch.setEUVar(stored + actualTransfer);
            internalEnergy -= actualTransfer;
        }
        return actualTransfer;
    }

    private void injectEnergyToDynamos(long aEU) {
        long remaining = aEU;
        for (MTEHatch hatch : validMTEList(mDynamoHatches)) {
            if (remaining <= 0L) return;
            remaining -= injectIntoHatch(hatch, remaining);
        }
        for (MTEHatch hatch : validMTEList(mExoticDynamoHatches)) {
            if (remaining <= 0L) return;
            remaining -= injectIntoHatch(hatch, remaining);
        }
    }

    private static long injectIntoHatch(MTEHatch hatch, long remaining) {
        IGregTechTileEntity bte = hatch.getBaseMetaTileEntity();
        if (bte == null) return 0L;
        long maxV = hatch.maxEUOutput();
        long maxA = hatch.maxAmperesOut();
        if (maxV <= 0L || maxA <= 0L) return 0L;
        long maxOut = (maxV > Long.MAX_VALUE / maxA) ? Long.MAX_VALUE : maxV * maxA;
        long toInject = Math.min(remaining, maxOut);
        long stored = bte.getStoredEU();
        long cap = hatch.maxEUStore();
        long nextEU = (toInject > cap - stored) ? cap : stored + toInject;
        if (nextEU != stored) {
            hatch.setEUVar(nextEU);
        }
        return toInject;
    }

    private void clearActiveCycleStats() {
        this.lEUt = 0L;
        this.currentEfficiencyBp = 0L;
        this.activeFuelThreadCount = 0;
        this.activeFuelSummary = "";
        this.activeFuelRatesEncoded = "";
        this.lastFuelRate = 0L;
        this.lastOxRate = 0L;
        this.lastLubRate = 0L;
        this.lastN2Rate = 0L;
        this.lastDwRate = 0L;
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        clearActiveCycleStats();
        this.lastDischargeRate = 0L;
        super.stopMachine(reason);
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        super.saveNBTData(aNBT);
        aNBT.setLong("tht50df_effBp", currentEfficiencyBp);
        aNBT.setBoolean("tht50df_useLO2", usingLiquidOxygen);
        aNBT.setInteger("tht50df_fuelThreads", activeFuelThreadCount);
        aNBT.setString("tht50df_fuelNames", activeFuelSummary == null ? "" : activeFuelSummary);
        aNBT.setString("tht50df_fuelRates", activeFuelRatesEncoded == null ? "" : activeFuelRatesEncoded);
        aNBT.setLong("tht50df_fuelRate", lastFuelRate);
        aNBT.setLong("tht50df_oxRate", lastOxRate);
        aNBT.setLong("tht50df_lubRate", lastLubRate);
        aNBT.setLong("tht50df_n2Rate", lastN2Rate);
        aNBT.setLong("tht50df_dwRate", lastDwRate);
        aNBT.setLong("tht50df_internalEU", internalEnergy);
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        super.loadNBTData(aNBT);
        currentEfficiencyBp = aNBT.getLong("tht50df_effBp");
        usingLiquidOxygen = aNBT.getBoolean("tht50df_useLO2");
        activeFuelThreadCount = aNBT.getInteger("tht50df_fuelThreads");
        activeFuelSummary = aNBT.getString("tht50df_fuelNames");
        activeFuelRatesEncoded = aNBT.getString("tht50df_fuelRates");
        lastFuelRate = aNBT.getLong("tht50df_fuelRate");
        lastOxRate = aNBT.getLong("tht50df_oxRate");
        lastLubRate = aNBT.getLong("tht50df_lubRate");
        lastN2Rate = aNBT.getLong("tht50df_n2Rate");
        lastDwRate = aNBT.getLong("tht50df_dwRate");
        setInternalEnergy(aNBT.getLong("tht50df_internalEU"));
    }

    @Override
    public String[] getInfoData() {
        List<String> info = new ArrayList<>(Arrays.asList(super.getInfoData()));
        boolean replacedEff = false;
        for (int i = 0; i < info.size(); i++) {
            String line = info.get(i);
            if (line != null && line.contains("GT5U.multiblock.scanner.efficiency")) {
                info.set(
                    i,
                    IGregTechDeviceInformation.encode(
                        "GT5U.multiblock.scanner.efficiency",
                        formatNumber(this.currentEfficiencyBp / 100.0D)));
                replacedEff = true;
                break;
            }
        }
        String oxName = translateToLocal(
            usingLiquidOxygen ? "mte.50DF.info.oxidizer.liquid_oxygen" : "mte.50DF.info.oxidizer.oxygen");
        String fuelText = (activeFuelSummary == null || activeFuelSummary.isEmpty()) ? "-" : activeFuelSummary;
        int poolPercent = (int) (internalEnergy * 100L / INTERNAL_ENERGY_CAPACITY);
        info.add(translateToLocalFormatted("mte.50DF.info.eut", formatNumber(this.lEUt)));
        if (!replacedEff) {
            info.add(translateToLocalFormatted("mte.50DF.info.eff", formatNumber(this.currentEfficiencyBp / 100.0D)));
        }
        info.add(translateToLocalFormatted("mte.50DF.info.fuels", activeFuelThreadCount, fuelText));
        info.add(translateToLocalFormatted("mte.50DF.info.oxidizer", oxName));
        info.add(
            translateToLocalFormatted(
                "mte.50DF.info.rates",
                formatNumber(lastFuelRate),
                formatNumber(lastOxRate),
                formatNumber(lastLubRate),
                formatNumber(lastN2Rate),
                formatNumber(lastDwRate)));
        info.add(
            translateToLocalFormatted(
                "mte.50DF.info.energy_pool",
                formatNumber(internalEnergy),
                formatNumber(INTERNAL_ENERGY_CAPACITY),
                poolPercent));
        info.add(translateToLocalFormatted("mte.50DF.info.discharge", formatNumber(lastDischargeRate)));
        return info.toArray(new String[0]);
    }

    private long depleteFluid(FluidStack proto, long amount) {
        if (proto == null || amount <= 0L) return 0L;
        long remaining = amount;
        long totalDrained = 0L;
        while (remaining > 0L) {
            int chunk = (int) Math.min(remaining, (long) Integer.MAX_VALUE);
            FluidStack req = proto.copy();
            req.amount = chunk;
            int drained = depleteInputQuantity(req, false);
            if (drained <= 0) break;
            totalDrained += drained;
            remaining -= drained;
            if (drained < chunk) break;
        }
        return totalDrained;
    }

    private static long findFluidAmount(FluidStack target, List<FluidStack> inputs) {
        if (target == null || target.getFluid() == null) return 0L;
        long total = 0L;
        for (FluidStack fs : inputs) {
            if (fs != null && fs.getFluid() == target.getFluid() && fs.amount > 0) {
                total += fs.amount;
            }
        }
        return total;
    }

    private static boolean isSameFluid(FluidStack a, FluidStack b) {
        return a != null && b != null && a.getFluid() != null && a.getFluid() == b.getFluid();
    }

    private static FluidStack copyUnit(FluidStack fs) {
        FluidStack copy = fs.copy();
        copy.amount = 1;
        return copy;
    }

    // Maintenance-free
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
