package com.OL925.ThinkTech.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;

public class ThTGlassCasings0 extends BlockCasingsAbstract {

    // 不要给字段加 @SideOnly，避免服务端裁剪导致 NoSuchFieldError
    private IIcon[] icons = new IIcon[1];

    public ThTGlassCasings0() {
        super(ItemCasings.class, "thinktech.thtGlassCasings0", Material.glass, 16);
        setBlockName("thtGlassCasings0");
        setHardness(5.0F);
        setResistance(180.0F);
        setStepSound(soundTypeGlass);
        this.opaque = false;
    }

    private static int clampMeta(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        icons[0] = reg.registerIcon("thinktech:tungstensteel_reinforced_glass");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icons[clampMeta(meta)];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | (64 + clampMeta(meta));
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isNormalCube(IBlockAccess aWorld, int aX, int aY, int aZ) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess worldClient, int xCoord, int yCoord, int zCoord, int aSide) {
        Block neighbor = worldClient.getBlock(xCoord, yCoord, zCoord);
        int neighborMeta = worldClient.getBlockMetadata(xCoord, yCoord, zCoord);
        int selfMeta = worldClient.getBlockMetadata(
            xCoord - Facing.offsetsXForSide[aSide],
            yCoord - Facing.offsetsYForSide[aSide],
            zCoord - Facing.offsetsZForSide[aSide]);
        if (neighborMeta != selfMeta) return true;
        if (neighbor == this) return false;
        return super.shouldSideBeRendered(worldClient, xCoord, yCoord, zCoord, aSide);
    }

    @Override
    public float getBlockHardness(World aWorld, int aX, int aY, int aZ) {
        return 5.0F;
    }

    @Override
    public float getExplosionResistance(Entity par1Entity) {
        return 180.0F;
    }

    @Override
    public float getExplosionResistance(Entity par1Entity, World world, int x, int y, int z, double explosionX,
        double explosionY, double explosionZ) {
        return 180.0F;
    }

    @Override
    public void addInformation(ItemStack aStack, EntityPlayer aPlayer, List<String> aList, boolean aF3_H) {
        aList.add(BLAST_PROOF.get());
    }
}
