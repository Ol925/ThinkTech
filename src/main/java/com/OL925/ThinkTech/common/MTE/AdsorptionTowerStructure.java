package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.block.ThTCasings0.CHEMICAL_CASING;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.liquidDistributor;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.api.util.GTStructureUtility.ofFrame;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;

import com.OL925.ThinkTech.common.block.LiquidDistributorTier;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.Flip;
import com.gtnewhorizon.structurelib.alignment.enumerable.Rotation;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.structure.error.ErrorType;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrorRegistry;
import gregtech.api.structure.error.StructureErrors;

public abstract class AdsorptionTowerStructure extends MTEExtendedPowerMultiBlockBase<ThT_FixedBedAdsorptionTower>
        implements ISurvivalConstructable {

    private static final String BOTTOM = "bottom";
    private static final String BED = "bed";
    private static final String TOP = "top";
    private static final String FRAME_MARKER = "frame_marker";
    private static final int MAX_BEDS = 8;
    private static final int MIN_END_CASINGS = 110;
    protected static final int BED_HEIGHT = 4;
    private static final int TOP_HEIGHT = 3;
    protected static final int FIRST_BED_Y = 2;

    protected int bedCount;
    protected LiquidDistributorTier distributorTier;
    private int endCasings;

    protected AdsorptionTowerStructure(int id, String name, String regional) {
        super(id, name, regional);
    }

    protected AdsorptionTowerStructure(String name) {
        super(name);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
                && rotation == Rotation.NORMAL && flip == Flip.NONE;
    }

    private static final class Definition {
        private static final IStructureDefinition<ThT_FixedBedAdsorptionTower> INSTANCE = createDefinition();
    }

    @Override
    public IStructureDefinition<ThT_FixedBedAdsorptionTower> getStructureDefinition() {
        return Definition.INSTANCE;
    }

    private static IStructureDefinition<ThT_FixedBedAdsorptionTower> createDefinition() {
        // Horizontal layers, front row first. Spaces are skipped, not required air.
        String[] floor = { "AAAAAAA", "ACCCCCA", "ACCCCCA", "ACCCCCA", "ACCCCCA", "ACCCCCA", "AAAAAAA" };
        String[] controller = { "AAA~AAA", "ACCCCCA", "ACCPCCA", "ACPPPCA", "ACCPCCA", "ACCCCCA", "AAAAAAA" };
        String[] support = { "F     F", "  CCC  ", " CCCCC ", " CCPCC ", " CCCCC ", "  CCC  ", "F     F" };

        // B is the same chemical casing as C, but does not count towards the end minimum.
        String[] grate = { "F     F", "  BGB  ", " BRRRB ", " GRPRG ", " BRRRB ", "  BGB  ", "F     F" };
        String[] distributor = { "FF   FF", "F BDB F", " BDDDB ", " DDPDD ", " BDDDB ", "F BDB F", "FF   FF" };

        String[] cap = { "C     C", "  AAA  ", " ACCCA ", " ACPCA ", " ACCCA ", "  AAA  ", "C     C" };
        String[] neck = { "       ", "       ", "  CCC  ", "  CPC  ", "  CCC  ", "       ", "       " };
        String[] outlet = { "       ", "       ", "       ", "   P   ", "       ", "       ", "       " };

        IStructureElement<ThT_FixedBedAdsorptionTower> casing = ofBlock(thtCasings0, CHEMICAL_CASING);
        IStructureElement<ThT_FixedBedAdsorptionTower> endCasing = onElementPass(AdsorptionTowerStructure::countCasing, casing);
        Map<IHatchElement<? super ThT_FixedBedAdsorptionTower>, Integer> hatches = new LinkedHashMap<>();
        hatches.put(InputHatch, 2);
        hatches.put(OutputHatch, 2);
        hatches.put(InputBus, 1);
        hatches.put(Maintenance, 1);
        hatches.put(Energy.or(ExoticEnergy), 1);
        hatches.put(OutputBus, 0);
        List<Pair<Block, Integer>> tiers = new ArrayList<>();
        for (LiquidDistributorTier tier : LiquidDistributorTier.values()) tiers.add(Pair.of(liquidDistributor, tier.meta));

        return StructureDefinition.<ThT_FixedBedAdsorptionTower>builder()
                .addShape(BOTTOM, transpose(new String[][] { support, controller, floor }))
                .addShape(BED, transpose(new String[][] { distributor, grate, grate, grate }))
                .addShape(TOP, transpose(new String[][] { outlet, neck, cap }))
                .addShape(FRAME_MARKER, new String[][] { { "F" } })
                .addElement('A', buildHatchAdder(ThT_FixedBedAdsorptionTower.class)
                        .atLeast(hatches)
                        .casingIndex(((ThTCasings0) thtCasings0).getTextureIndex(CHEMICAL_CASING))
                        .hint(1)
                        .buildAndChain(endCasing))
                .addElement('B', casing)
                .addElement('C', endCasing)
                .addElement('F', ofFrame(Materials.Steel))
                .addElement('P', Casings.SteelPipeCasing.asElement())
                .addElement('G', ofBlock(Blocks.glass, 0))
                .addElement('R', Casings.GrateMachineCasing.asElement())
                .addElement('D', withChannel("distributor", ofBlocksTiered(
                        (block, meta) -> block == liquidDistributor ? LiquidDistributorTier.fromMeta(meta) : null,
                        tiers, null, (machine, tier) -> machine.distributorTier = tier, machine -> machine.distributorTier)))
                .build();
    }

    private void countCasing() {
        endCasings++;
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        bedCount = 0;
        distributorTier = null;
        endCasings = 0;
        if (!checkPiece(BOTTOM, 3, 1, 0, errors)) return;

        // Probe the lower front corner only: a frame starts a bed, a casing starts the cap.
        // The probe uses the lowest layer; whole pieces are anchored at their highest layer.
        int y = FIRST_BED_Y;
        while (checkPiece(FRAME_MARKER, 3, y, 0, null)) {
            if (bedCount == MAX_BEDS) {
                errors.add(StructureErrorRegistry.TOO_TALL);
                return;
            }
            if (!checkPiece(BED, 3, y + BED_HEIGHT - 1, 0, errors)) return;
            bedCount++;
            y += BED_HEIGHT;
        }
        if (!checkPiece(TOP, 3, y + TOP_HEIGHT - 1, 0, errors)) return;
        if (bedCount == 0) errors.add(StructureErrorRegistry.TOO_SHORT_HEIGHT);
        if (endCasings < MIN_END_CASINGS) errors.add(StructureErrors.missingCasings(endCasings, MIN_END_CASINGS));
        requireHatches(errors, InputHatch, 2);
        requireHatches(errors, OutputHatch, 2);
        requireHatches(errors, InputBus, 1);
        if (mMaintenanceHatches.size() != 1) {
            errors.add(StructureErrors.hatchCount(ErrorType.NOT_MATCH, Maintenance, mMaintenanceHatches.size(), 1));
        }
        if (mEnergyHatches.isEmpty() && mExoticEnergyHatches.isEmpty()) {
            errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, Energy, 0, 1));
        }
    }

    private void requireHatches(List<StructureError> errors, HatchElement hatch, int minimum) {
        int count = (int) hatch.count(this);
        if (count < minimum) errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, hatch, count, minimum));
    }

    private static int requestedBeds(ItemStack trigger) {
        return Math.max(1, Math.min(MAX_BEDS, trigger.stackSize));
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        buildPiece(BOTTOM, trigger, hintsOnly, 3, 1, 0);
        int y = FIRST_BED_Y;
        for (int i = requestedBeds(trigger); i > 0; i--) {
            buildPiece(BED, trigger, hintsOnly, 3, y + BED_HEIGHT - 1, 0);
            y += BED_HEIGHT;
        }
        buildPiece(TOP, trigger, hintsOnly, 3, y + TOP_HEIGHT - 1, 0);
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int result = survivalBuildPiece(BOTTOM, trigger, 3, 1, 0, budget, env, false, true);
        if (result >= 0) return result;
        int y = FIRST_BED_Y;
        for (int i = requestedBeds(trigger); i > 0; i--) {
            result = survivalBuildPiece(BED, trigger, 3, y + BED_HEIGHT - 1, 0, budget, env, false, true);
            if (result >= 0) return result;
            y += BED_HEIGHT;
        }
        return survivalBuildPiece(TOP, trigger, 3, y + TOP_HEIGHT - 1, 0, budget, env, false, true);
    }
}
