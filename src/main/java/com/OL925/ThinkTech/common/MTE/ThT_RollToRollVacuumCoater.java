package com.OL925.ThinkTech.common.MTE;

import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.COOLING;
import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.PUMP;
import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.SOURCE;
import static com.OL925.ThinkTech.common.block.ThTCasings0.VACUUM_CASING;
import static com.OL925.ThinkTech.common.block.ThTCasings0.WEB_ROLLER;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.coaterCasings;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtGlassCasings0;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static net.minecraft.util.StatCollector.translateToLocal;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.OL925.ThinkTech.Recipe.ThTRecipeMap;
import com.OL925.ThinkTech.Tags;
import com.OL925.ThinkTech.common.block.CoaterComponent;
import com.OL925.ThinkTech.common.block.CoaterComponent.Kind;
import com.OL925.ThinkTech.common.block.ThTCasings0;
import com.OL925.ThinkTech.gui.ThT_RollToRollVacuumCoaterGui;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.Flip;
import com.gtnewhorizon.structurelib.alignment.enumerable.Rotation;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.ErrorType;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_RollToRollVacuumCoater extends MTEExtendedPowerMultiBlockBase<ThT_RollToRollVacuumCoater>
    implements ISurvivalConstructable {

    private static final String MAIN = "main";
    private final EnumMap<Kind, CoaterComponent> components = new EnumMap<>(Kind.class);
    private static final ITexture CASING = TextureFactory.of(thtCasings0, VACUUM_CASING);
    private static final ITexture[] WALL = { CASING };
    private static final ITexture[] FRONT = { CASING, TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_r2r")).extFacing().build() };
    private static final ITexture[] ACTIVE = { CASING, FRONT[1], TextureFactory.builder()
        .addIcon(Textures.BlockIcons.custom(Tags.MODID, "overlay_front_r2r_active")).extFacing().glow().build() };

    public ThT_RollToRollVacuumCoater(int id, String name, String regional) {
        super(id, name, regional);
    }

    private ThT_RollToRollVacuumCoater(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new ThT_RollToRollVacuumCoater(mName);
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (direction, rotation, flip) -> direction.offsetY == 0 && direction != ForgeDirection.UNKNOWN
            && rotation == Rotation.NORMAL && flip == Flip.NONE;
    }

    private static final class Definition {
        private static IStructureElement<ThT_RollToRollVacuumCoater> component(Kind kind) {
            List<Pair<Block, Integer>> tiers = new ArrayList<>();
            for (CoaterComponent part : CoaterComponent.values()) {
                if (part.kind == kind) tiers.add(Pair.of(part.tier == 1 ? thtCasings0 : coaterCasings, part.meta));
            }
            return withChannel(kind.channel, ofBlocksTiered((block, meta) -> {
                if (block != thtCasings0 && block != coaterCasings) return null;
                CoaterComponent part = CoaterComponent.fromMeta(block == thtCasings0, meta);
                return part != null && part.kind == kind ? part : null;
            }, tiers, null, (machine, part) -> machine.components.put(kind, part), machine -> machine.components.get(kind)));
        }

        // Top to bottom, front row first. The web path must be clear, not skipped by the checker.
        static final IStructureDefinition<ThT_RollToRollVacuumCoater> INSTANCE = StructureDefinition
            .<ThT_RollToRollVacuumCoater>builder()
            .addShape(MAIN, transpose(new String[][] {
                { "CCCCCCCCC", "CCCGGGCCC", "CCCGGGCCC", "CCCGGGCCC", "CCCCCCCCC" },
                { "CGGGGGGGC", "C-R---R-C", "C-R---R-C", "C-R---R-C", "CCCPPPCCC" },
                { "CGGGGGGGC", "CR-KKK-RC", "CR-KKK-RC", "CR-KKK-RC", "CCCCCCCCC" },
                { "CGGGGGGGC", "C--SSS--C", "C--SSS--C", "C--SSS--C", "CCCCCCCCC" },
                { "CCCC~CCCC", "CCCBBBCCC", "CCCBBBCCC", "CCCBBBCCC", "HHHHCHHHH" }
            }))
            .addElement('C', ofBlock(thtCasings0, VACUUM_CASING))
            .addElement('G', ofBlock(thtGlassCasings0, 0))
            .addElement('B', Casings.NichromeCoilBlock.asElement())
            .addElement('R', ofBlock(thtCasings0, WEB_ROLLER))
            .addElement('K', component(COOLING))
            .addElement('S', component(SOURCE))
            .addElement('P', component(PUMP))
            .addElement('H', buildHatchAdder(ThT_RollToRollVacuumCoater.class)
                .atLeast(InputBus, OutputBus, Maintenance, Energy.or(ExoticEnergy))
                .casingIndex(((ThTCasings0) thtCasings0).getTextureIndex(VACUUM_CASING))
                .hint(1)
                .buildAndChain(ofBlock(thtCasings0, VACUUM_CASING)))
            .build();
    }

    @Override
    public IStructureDefinition<ThT_RollToRollVacuumCoater> getStructureDefinition() {
        return Definition.INSTANCE;
    }

    @Override
    public void construct(ItemStack trigger, boolean hintsOnly) {
        buildPiece(MAIN, trigger, hintsOnly, 4, 4, 0);
    }

    @Override
    public int survivalConstruct(ItemStack trigger, int budget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(MAIN, trigger, 4, 4, 0, budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity tile, ItemStack stack, List<StructureError> errors) {
        components.clear();
        if (!checkPiece(MAIN, 4, 4, 0, errors)) {
            components.clear();
            return;
        }
        if (mInputBusses.isEmpty()) errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, InputBus, 0, 1));
        if (mOutputBusses.isEmpty()) errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, OutputBus, 0, 1));
        if (mMaintenanceHatches.size() != 1) {
            errors.add(StructureErrors.hatchCount(ErrorType.NOT_MATCH, Maintenance, mMaintenanceHatches.size(), 1));
        }
        if (mEnergyHatches.isEmpty() && mExoticEnergyHatches.isEmpty()) {
            errors.add(StructureErrors.hatchCount(ErrorType.TOO_FEW, Energy, 0, 1));
        }
        if (!errors.isEmpty()) components.clear();
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return ThTRecipeMap.RollToRollVacuumCoater;
    }

    @Override
    public int getMaxParallelRecipes() {
        CoaterComponent source = components.get(SOURCE);
        return source == null ? 0 : (int) source.rating;
    }

    public int getDisplayedComponent(Kind kind) {
        CoaterComponent part = components.get(kind);
        return mMachine && part != null ? part.ordinal() : -1;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new ThT_RollToRollVacuumCoaterGui(this);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                if (recipe.mSpecialValue > components.get(PUMP).tier) {
                    return CheckRecipeResultRegistry.insufficientMachineTier(recipe.mSpecialValue);
                }
                return super.validateRecipe(recipe);
            }
        }.setMaxTierSkips(0)
            .setMaxParallelSupplier(this::getTrueParallel)
            .setEuModifierSupplier(() -> components.get(PUMP).rating / 100.0)
            .setSpeedBonusSupplier(() -> 1.0 / components.get(COOLING).rating);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity tile, ForgeDirection side, ForgeDirection facing,
        int color, boolean active, boolean redstone) {
        return side != facing ? WALL : active ? ACTIVE : FRONT;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        String ports = translateToLocal("mte.R2R.ports");
        return new MultiblockTooltipBuilder().addMachineType(translateToLocal("mte.R2R"))
            .addInfo(translateToLocal("mte.R2R.process"))
            .addInfo(translateToLocal("mte.R2R.performance"))
            .addInfo(translateToLocal("mte.R2R.parallel"))
            .addInfo(translateToLocal("mte.R2R.cooling"))
            .addInfo(translateToLocal("mte.common.tooltips4"))
            .addInfo("§d§l§o" + Tags.MODNAME)
            .beginStructureBlock(9, 5, 5, false)
            .addController(translateToLocal("mte.R2R.controller"))
            .addStructureInfo(translateToLocal("mte.R2R.shell"))
            .addStructureInfo(translateToLocal("mte.R2R.rollers"))
            .addStructureInfo(translateToLocal("mte.R2R.sources"))
            .addStructureInfo(translateToLocal("mte.R2R.tiers"))
            .addStructureInfo(translateToLocal("mte.R2R.channels"))
            .addInputBus("1+ " + ports)
            .addOutputBus("1+ " + ports)
            .addEnergyHatch("1+ " + ports)
            .addMaintenanceHatch("1 " + ports)
            .toolTipFinisher();
    }

    @Override
    public boolean supportsVoidProtection() { return true; }

    @Override
    public boolean supportsBatchMode() { return true; }

    @Override
    public boolean supportsInputSeparation() { return true; }
}
