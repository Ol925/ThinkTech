package com.OL925.ThinkTech.common.item;

import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.GregTechAPI;

public final class CorrugatedTitaniumTube extends Item {
    public CorrugatedTitaniumTube() {
        setUnlocalizedName("corrugatedTitaniumTube");
        setTextureName("thinktech:corrugated_titanium_tube");
        setCreativeTab(GregTechAPI.TAB_GREGTECH_MATERIALS);
        GameRegistry.registerItem(this, "corrugatedTitaniumTube");
    }
}
