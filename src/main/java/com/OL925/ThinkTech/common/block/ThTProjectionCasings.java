package com.OL925.ThinkTech.common.block;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.OL925.ThinkTech.common.init.ThTList;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;
import gregtech.common.blocks.MaterialCasings;

public final class ThTProjectionCasings extends BlockCasingsAbstract {
    public enum Part {
        LAMP(0, ThTList.mercuryLamp),
        ENHANCED_LAMP(1, ThTList.enhancedMercuryLamp),
        HIGH_FLUX_LAMP(2, ThTList.highFluxMercuryLamp),
        OBJECTIVE(3, ThTList.projectionObjective),
        PRECISION_OBJECTIVE(4, ThTList.precisionObjective),
        WIDE_OBJECTIVE(5, ThTList.wideFieldObjective),
        RETICLE_STAGE(6, ThTList.reticleStage),
        INTEGRATOR(7, ThTList.illuminationIntegrator);

        public final int meta;
        public final ThTList casing;

        Part(int meta, ThTList casing) {
            this.meta = meta;
            this.casing = casing;
        }
    }

    private static final Part[] PARTS = Part.values();
    private final IIcon[] sides = new IIcon[PARTS.length];
    private IIcon aperture;
    private IIcon housing;

    public ThTProjectionCasings() {
        super(ItemCasings.class, "thinktech.projection", MaterialCasings.INSTANCE, PARTS.length);
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | (112 + meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister registry) {
        for (Part part : PARTS) {
            sides[part.meta] = registry.registerIcon("thinktech:stepper_" + part.name().toLowerCase(Locale.ROOT));
        }
        aperture = registry.registerIcon("thinktech:stepper_aperture");
        housing = registry.registerIcon("thinktech:vacuum_equipment_casing");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta < 0 || meta >= PARTS.length) return null;
        if (side >= 2) return sides[meta];
        return meta < Part.OBJECTIVE.meta ? housing : aperture;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (Part part : PARTS) items.add(new ItemStack(item, 1, part.meta));
    }
}
