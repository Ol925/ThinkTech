package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.block.ThTCasings0.CHEMICAL_CASING;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.tubeBundle;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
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

import org.apache.commons.lang3.tuple.Pair;

import com.OL925.ThinkTech.common.block.HeatExchangerTier;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEEnhancedMultiBlockBase;
import gregtech.api.structure.error.ErrorType;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrorRegistry;
import gregtech.api.structure.error.StructureErrors;

public abstract class EvaporatorStructure extends MTEEnhancedMultiBlockBase<ThT_MultiEffectEvaporator>
        implements ISurvivalConstructable {

    private static final String HEAD = "head";
    private static final String EFFECT = "effect";
    private static final String TAIL = "tail";
    private static final String FRAME_MARKER = "frame_marker";
    private static final int MAX_EFFECTS = 5;
    private static final int MIN_END_CASINGS = 160;
    protected static final int END_DEPTH = 3;
    protected static final int EFFECT_DEPTH = 7;

    protected int effectCount;
    protected HeatExchangerTier tubeTier;
    private int endCasings;

    protected EvaporatorStructure(int id, String name, String regional) {
        super(id, name, regional);
    }

    protected EvaporatorStructure(String name) {
        super(name);
    }

    private static final class Definition {
        private static final IStructureDefinition<ThT_MultiEffectEvaporator> INSTANCE = createDefinition();
    }

    @Override
    public IStructureDefinition<ThT_MultiEffectEvaporator> getStructureDefinition() {
        return Definition.INSTANCE;
    }

    private static IStructureDefinition<ThT_MultiEffectEvaporator> createDefinition() {
        // End sections are front views, top to bottom. Only the two connectors use fixed, counted casings.
        String[] front = { "   P   ", "FFFPFFF", " AGGGA ", " AGGGA ", " AGGGA ", "AAAAAAA", "AAA~AAA", "AAAAAAA", "AAAAAAA" };
        String[] rear = front.clone();
        rear[6] = "AAAAAAA";
        String[] inlet = { "   P   ", "FFFPFFF", " APPPA ", " APPPA ", " APPPA ", " AAPAA ", " AAPAA ", "AAAPAAA", "AAAAAAA" };
        String[] condenser = inlet.clone();
        condenser[2] = condenser[3] = condenser[4] = " AHHHA ";
        String[] connector = { "   P   ", "FFFPFFF", " CCCCC ", " CCCCC ", " CCCCC ", "CCCCCCC", "CCCCCCC", "CCCCCCC", "CCCCCCC" };

        // Each effect is drawn in horizontal layers. B is uncounted chemical casing; '-' is mandatory air.
        String[] pipe = { "   P   ", "   P   ", "   P   ", "   P   ", "   P   ", "   P   ", "   P   " };
        String[] frame = { "FFFFFFF", "F     F", "F BBB F", "F BPB F", "F BBB F", "F     F", "FFFFFFF" };
        String[] plate = { "F     F", "  BBB  ", " BBBBB ", " BBPBB ", " BBBBB ", "  BBB  ", "F     F" };
        String[] glass = { "F     F", "  GGG  ", " G---G ", " G---G ", " G---G ", "  GGG  ", "F     F" };
        String[] tubes = { "F     F", "  BBB  ", " H---H ", " H---H ", " H---H ", "  BBB  ", "F     F" };
        String[] base = { "BBBBBBB", "BBBBBBB", "BBBBBBB", "BBBBBBB", "BBBBBBB", "BBBBBBB", "BBBBBBB" };

        IStructureElement<ThT_MultiEffectEvaporator> casing = ofBlock(thtCasings0, CHEMICAL_CASING);
        IStructureElement<ThT_MultiEffectEvaporator> endCasing = onElementPass(EvaporatorStructure::countCasing, casing);
        Map<IHatchElement<? super ThT_MultiEffectEvaporator>, Integer> hatches = new LinkedHashMap<>();
        hatches.put(InputHatch, 2);
        hatches.put(OutputHatch, 2);
        hatches.put(OutputBus, 1);
        hatches.put(Maintenance, 1);
        hatches.put(InputBus, 0);
        List<Pair<Block, Integer>> tiers = new ArrayList<>();
        for (HeatExchangerTier tier : HeatExchangerTier.values()) tiers.add(Pair.of(tubeBundle, tier.meta));

        return StructureDefinition.<ThT_MultiEffectEvaporator>builder()
                .addShape(HEAD, new String[][] { front, inlet, connector })
                .addShape(EFFECT, transpose(new String[][] { pipe, frame, plate, glass, tubes, tubes, tubes, plate, base }))
                .addShape(TAIL, new String[][] { connector, condenser, rear })
                .addShape(FRAME_MARKER, new String[][] { { "F" } })
                .addElement('A', buildHatchAdder(ThT_MultiEffectEvaporator.class)
                        .atLeast(hatches)
                        .casingIndex(((ThTCasings0) thtCasings0).getTextureIndex(CHEMICAL_CASING))
                        .hint(1)
                        .buildAndChain(endCasing))
                .addElement('B', casing)
                .addElement('C', endCasing)
                .addElement('F', ofFrame(Materials.Steel))
                .addElement('P', Casings.SteelPipeCasing.asElement())
                .addElement('G', ofBlock(Blocks.glass, 0))
                .addElement('H', withChannel("tube", ofBlocksTiered(
                        (block, meta) -> block == tubeBundle ? HeatExchangerTier.fromMeta(meta) : null,
                        tiers, null, (machine, tier) -> machine.tubeTier = tier, machine -> machine.tubeTier)))
                .build();
    }

    private void countCasing() {
        endCasings++;
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        effectCount = 0;
        tubeTier = null;
        endCasings = 0;
        if (!checkPiece(HEAD, 3, 6, 0, errors)) return;

        int depth = END_DEPTH;
        // The leftmost block at controller height is a frame on each effect and casing on the tail.
        // Probe only this block so a failed candidate cannot register hatches or change the tier.
        while (checkPiece(FRAME_MARKER, 3, 0, -depth, null)) {
            if (effectCount == MAX_EFFECTS) {
                errors.add(StructureErrorRegistry.TOO_LONG);
                return;
            }
            if (!checkPiece(EFFECT, 3, 6, -depth, errors)) return;
            effectCount++;
            depth += EFFECT_DEPTH;
        }
        if (!checkPiece(TAIL, 3, 6, -depth, errors)) return;
        if (effectCount == 0) errors.add(StructureErrorRegistry.TOO_SHORT_LENGTH);
        if (endCasings < MIN_END_CASINGS) errors.add(StructureErrors.missingCasings(endCasings, MIN_END_CASINGS));
        requireHatches(errors, InputHatch, 2);
        requireHatches(errors, OutputHatch, 2);
        requireHatches(errors, OutputBus, 1);
        if (mMaintenanceHatches.size() != 1) {
            errors.add(StructureErrors.hatchCount(ErrorType.NOT_MATCH, Maintenance, mMaintenanceHatches.size(), 1));
        }
    }

    private void requireHatches(List<StructureError> errors, HatchElement hatch, int minimum) {
        int count = (int) hatch.count(this);
        if (count < minimum) errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, hatch, count, minimum));
    }

    private static int requestedEffects(ItemStack trigger) {
        return Math.max(1, Math.min(MAX_EFFECTS, trigger.stackSize));
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        buildPiece(HEAD, trigger, hintsOnly, 3, 6, 0);
        int depth = END_DEPTH;
        for (int i = requestedEffects(trigger); i > 0; i--) {
            buildPiece(EFFECT, trigger, hintsOnly, 3, 6, -depth);
            depth += EFFECT_DEPTH;
        }
        buildPiece(TAIL, trigger, hintsOnly, 3, 6, -depth);
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int result = survivalBuildPiece(HEAD, trigger, 3, 6, 0, budget, env, false, true);
        if (result >= 0) return result;
        int depth = END_DEPTH;
        for (int i = requestedEffects(trigger); i > 0; i--) {
            result = survivalBuildPiece(EFFECT, trigger, 3, 6, -depth, budget, env, false, true);
            if (result >= 0) return result;
            depth += EFFECT_DEPTH;
        }
        return survivalBuildPiece(TAIL, trigger, 3, 6, -depth, budget, env, false, true);
    }
}
