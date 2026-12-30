package com.OL925.ThinkTech.common.block;

import static com.OL925.ThinkTech.common.block.CoaterComponent.UPGRADES;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;
import gregtech.common.blocks.MaterialCasings;

public final class ThTCoaterCasings extends BlockCasingsAbstract {
    private final IIcon[] icons = new IIcon[UPGRADES.length];

    public ThTCoaterCasings() {
        super(ItemCasings.class, "thinktech.coater", MaterialCasings.INSTANCE, UPGRADES.length);
        setBlockName("coater");
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | (80 + meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister registry) {
        for (CoaterComponent part : UPGRADES) {
            icons[part.meta] = registry.registerIcon("thinktech:coater_" + part.name().toLowerCase(Locale.ROOT));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return CoaterComponent.fromMeta(false, meta) == null ? null : icons[meta];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (CoaterComponent part : UPGRADES) items.add(new ItemStack(item, 1, part.meta));
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        CoaterComponent part = CoaterComponent.fromMeta(false, stack.getItemDamage());
        if (part != null) tooltip.add(part.description());
    }
}
