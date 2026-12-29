package com.OL925.ThinkTech.common.item;

import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.GregTechAPI;

public final class DistributorPart extends Item {
    public DistributorPart(String name, String texture) {
        setUnlocalizedName(name);
        setTextureName("thinktech:" + texture);
        setCreativeTab(GregTechAPI.TAB_GREGTECH_MATERIALS);
        GameRegistry.registerItem(this, name);
    }
}
