package com.OL925.ThinkTech.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.blocks.BlockCasingsAbstract;
import gregtech.common.blocks.ItemCasings;
import gregtech.common.blocks.MaterialCasings;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;

public class ThTCasings0 extends BlockCasingsAbstract {

    // 不要给字段加 @SideOnly，避免服务端裁剪导致 NoSuchFieldError
    public static final int CHEMICAL_CASING = 4;
    public static final int VACUUM_CASING = 5;
    public static final int WEB_ROLLER = 6;
    public static final int COOLING_ROLLER = 7;
    public static final int EVAPORATION_SOURCE = 8;
    public static final int VACUUM_PUMP = 9;
    public static final int SLIT_NOZZLE = 10;
    public static final int VIBRATION_ISOLATION_MOUNT = 11;
    public static final int PRECISION_STAGE_BASE = 12;
    public static final int ELECTRON_GUN = 13;
    public static final int BASIC_COLUMN = 14;
    public static final int PRECISION_COLUMN = 15;
    private static final int VARIANT_COUNT = PRECISION_COLUMN + 1;
    private final IIcon[] icons = new IIcon[VARIANT_COUNT];
    private IIcon cylinderTopIcon;
    private IIcon isolationMountTopIcon;
    private IIcon stageBaseTopIcon;
    private IIcon gunApertureIcon;

    public ThTCasings0() {
        super(ItemCasings.class, "thinktech.thtCasings0", MaterialCasings.INSTANCE, VARIANT_COUNT);
        setBlockName("thtCasings0");
    }

    private static int clampMeta(int meta) {
        if (meta < 0) return 0;
        if (meta >= VARIANT_COUNT) return 3;
        return meta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        icons[0] = reg.registerIcon("ThinkTech:CC_1");
        icons[1] = reg.registerIcon("ThinkTech:CC_2");
        icons[2] = reg.registerIcon("ThinkTech:CC_3");
        cylinderTopIcon = reg.registerIcon("thinktech:cylinder_tungstensteel_top");
        icons[3] = reg.registerIcon("thinktech:cylinder_tungstensteel_side");
        icons[CHEMICAL_CASING] = reg.registerIcon("thinktech:chemical_equipment_casing");
        icons[VACUUM_CASING] = reg.registerIcon("thinktech:vacuum_equipment_casing");
        icons[WEB_ROLLER] = reg.registerIcon("thinktech:web_roller");
        icons[COOLING_ROLLER] = reg.registerIcon("thinktech:copper_cooling_roller");
        icons[EVAPORATION_SOURCE] = reg.registerIcon("thinktech:resistive_evaporation_source");
        icons[VACUUM_PUMP] = reg.registerIcon("thinktech:diffusion_pump_assembly");
        icons[SLIT_NOZZLE] = reg.registerIcon("thinktech:slit_nozzle");
        icons[VIBRATION_ISOLATION_MOUNT] = reg.registerIcon("thinktech:stage_isolation_mount_side");
        isolationMountTopIcon = reg.registerIcon("thinktech:stage_isolation_mount_top");
        icons[PRECISION_STAGE_BASE] = reg.registerIcon("thinktech:stage_base_side");
        stageBaseTopIcon = reg.registerIcon("thinktech:stage_base_top");
        icons[ELECTRON_GUN] = reg.registerIcon("thinktech:mask_gun_side");
        gunApertureIcon = reg.registerIcon("thinktech:mask_gun_aperture");
        icons[BASIC_COLUMN] = reg.registerIcon("thinktech:mask_column_basic");
        icons[PRECISION_COLUMN] = reg.registerIcon("thinktech:mask_column_precision");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        int clamped = clampMeta(meta);
        if (clamped == 3 && (side == 0 || side == 1)) return cylinderTopIcon;
        if (clamped == VIBRATION_ISOLATION_MOUNT && (side == 0 || side == 1)) return isolationMountTopIcon;
        if (clamped == PRECISION_STAGE_BASE) {
            if (side == 1) return stageBaseTopIcon;
            if (side == 0) return icons[VACUUM_CASING];
        }
        if (clamped == ELECTRON_GUN && side == 0) return gunApertureIcon;
        if (clamped >= ELECTRON_GUN && side < 2) return icons[VACUUM_CASING];
        return icons[clamped];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int meta = 0; meta < VARIANT_COUNT; meta++) {
            list.add(new ItemStack(item, 1, meta));
        }
    }

    @Override
    public int getTextureIndex(int meta) {
        return (16 << 7) | clampMeta(meta);
    }
}
