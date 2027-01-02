package com.OL925.ThinkTech.common.block;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;
import gregtech.common.blocks.MaterialCasings;

public final class ThTStageComponents extends BlockCasingsAbstract {

    private static final ForgeDirection[] FACING = {
        ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH, ForgeDirection.EAST };
    private final IIcon[][] icons = new IIcon[16][6];

    public ThTStageComponents() {
        super(ItemCasings.class, "thinktech.stage", MaterialCasings.INSTANCE, 16);
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | (96 + meta);
    }

    public static int orientedMeta(StageComponent part, ForgeDirection direction) {
        if (part.kind != StageComponent.Kind.INTERFEROMETER) {
            return part.meta + Math.abs(direction.offsetZ);
        }
        for (int i = 0; i < FACING.length; i++) {
            if (FACING[i] == direction) return part.meta + i;
        }
        throw new IllegalArgumentException("Expected a horizontal stage direction");
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        StageComponent part = StageComponent.fromMeta(stack.getItemDamage());
        if (part == null || placer == null) return;
        int yaw = MathHelper.floor_double(placer.rotationYaw / 90.0 + 0.5) & 3;
        // The window faces the player. Linear parts run along the sight line (0 = X, 1 = Z).
        world.setBlockMetadataWithNotify(x, y, z, orientedMeta(part, FACING[yaw].getOpposite()), 3);
    }

    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        return new ForgeDirection[] { ForgeDirection.UP, ForgeDirection.DOWN };
    }

    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis) {
        if (axis != ForgeDirection.UP && axis != ForgeDirection.DOWN) return false;
        int meta = world.getBlockMetadata(x, y, z);
        StageComponent part = StageComponent.fromMeta(meta);
        int orientation = Math.floorMod(meta - part.meta + axis.offsetY, part.orientations());
        return world.setBlockMetadataWithNotify(x, y, z, part.meta + orientation, 3);
    }

    @Override
    public int damageDropped(int meta) {
        StageComponent part = StageComponent.fromMeta(meta);
        return part == null ? meta : part.meta;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return damageDropped(world.getBlockMetadata(x, y, z));
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (StageComponent part : StageComponent.values()) items.add(new ItemStack(item, 1, part.meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister registry) {
        for (StageComponent part : StageComponent.values()) {
            String family = "thinktech:stage_" + part.kind.key;
            String name = part.tier == 0 ? family : family + "_" + part.tier;
            IIcon end = registry.registerIcon(family + "_end");
            IIcon side = registry.registerIcon(name + "_side");
            IIcon face = registry.registerIcon(name + "_face");
            if (part.kind == StageComponent.Kind.INTERFEROMETER) {
                for (int i = 0; i < FACING.length; i++) {
                    IIcon[] faces = { end, end, side, side, side, side };
                    faces[FACING[i].ordinal()] = face;
                    icons[part.meta + i] = faces;
                }
            } else {
                IIcon rotated = registry.registerIcon(name + "_face_z");
                // Vanilla side order is down, up, north, south, west, east.
                icons[part.meta] = new IIcon[] { face, face, side, side, end, end };
                icons[part.meta + 1] = new IIcon[] { rotated, rotated, end, end, side, side };
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (StageComponent.fromMeta(meta) == null || side < 0 || side >= 6) return null;
        return icons[meta][side];
    }
}
