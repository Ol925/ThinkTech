package com.OL925.ThinkTech.common.block;

import static com.OL925.ThinkTech.common.init.ThTBlockLoader.stageComponents;

import java.util.function.BiPredicate;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.IAlignment;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureElement;

/** Check world metadata, but take the unrotated inventory item when building a stage. */
public final class StageElement<T extends IAlignment> implements IStructureElement<T> {
    private final StageComponent standard;
    private final boolean across;
    private final BiPredicate<T, StageComponent> accept;

    /** Across the front (X) or along the depth (Z). Measurement heads point back toward the center. */
    public StageElement(StageComponent standard, boolean across) {
        this(standard, across, (machine, part) -> true);
    }

    public StageElement(StageComponent standard, boolean across, BiPredicate<T, StageComponent> accept) {
        this.standard = standard;
        this.across = across;
        this.accept = accept;
    }

    private int oriented(T machine, StageComponent part) {
        ForgeDirection front = machine.getDirection();
        ForgeDirection direction = across ? front.getRotation(ForgeDirection.UP) : front;
        return ThTStageComponents.orientedMeta(part, direction);
    }

    @Override
    public boolean check(T machine, World world, int x, int y, int z) {
        if (!couldBeValid(machine, world, x, y, z, null)) return false;
        return accept.test(machine, StageComponent.fromMeta(world.getBlockMetadata(x, y, z)));
    }

    @Override
    public boolean couldBeValid(T machine, World world, int x, int y, int z, ItemStack trigger) {
        if (world.getBlock(x, y, z) != stageComponents) return false;
        int meta = world.getBlockMetadata(x, y, z);
        StageComponent part = StageComponent.fromMeta(meta);
        return part != null && part.kind == standard.kind && meta == oriented(machine, part);
    }

    @Override
    public boolean spawnHint(T machine, World world, int x, int y, int z, ItemStack trigger) {
        StructureLibAPI.hintParticle(world, x, y, z, stageComponents, oriented(machine, standard));
        return true;
    }

    @Override
    public boolean placeBlock(T machine, World world, int x, int y, int z, ItemStack trigger) {
        return world.setBlock(x, y, z, stageComponents, oriented(machine, standard), 2);
    }

    @Override
    public BlocksToPlace getBlocksToPlace(T machine, World world, int x, int y, int z, ItemStack trigger,
        AutoPlaceEnvironment env) {
        return BlocksToPlace.create(standard.casing.get(1));
    }

    @Override
    public PlaceResult survivalPlaceBlock(T machine, World world, int x, int y, int z, ItemStack trigger,
        AutoPlaceEnvironment env) {
        if (couldBeValid(machine, world, x, y, z, trigger)) return PlaceResult.SKIP;
        PlaceResult result = IStructureElement.super.survivalPlaceBlock(machine, world, x, y, z, trigger, env);
        if (result == PlaceResult.ACCEPT && world.getBlock(x, y, z) == stageComponents) {
            world.setBlockMetadataWithNotify(x, y, z, oriented(machine, standard), 3);
        }
        return result;
    }
}
