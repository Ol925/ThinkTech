package com.OL925.ThinkTech.common.block;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;
import gregtech.common.blocks.MaterialCasings;

public final class ThTHeatExchangerCasings extends BlockCasingsAbstract {
    private static final HeatExchangerTier[] TIERS = HeatExchangerTier.values();
    private final IIcon[] ends = new IIcon[TIERS.length];
    private final IIcon[] sides = new IIcon[TIERS.length];

    public ThTHeatExchangerCasings() {
        super(ItemCasings.class, "thinktech.tubeBundle", MaterialCasings.INSTANCE, TIERS.length);
        setBlockName("tubeBundle");
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | (32 + meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister registry) {
        for (HeatExchangerTier tier : TIERS) {
            ends[tier.meta] = registry.registerIcon(tier.texture + "_end");
            sides[tier.meta] = registry.registerIcon(tier.texture + "_side");
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (HeatExchangerTier.fromMeta(meta) == null) return null;
        return side < 2 ? ends[meta] : sides[meta];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (HeatExchangerTier tier : TIERS) items.add(new ItemStack(item, 1, tier.meta));
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        HeatExchangerTier tier = HeatExchangerTier.fromMeta(stack.getItemDamage());
        if (tier != null) {
            tooltip.add(StatCollector.translateToLocalFormatted(
                "thinktech.tubeBundle.tooltip", tier.meta + 1, tier.speedMultiplier));
        }
    }
}
