package com.OL925.ThinkTech.client;

import net.minecraft.util.ResourceLocation;

import com.OL925.ThinkTech.Tags;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.SoundResource;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.client.GTSoundLoop;
import gregtech.client.volumetric.ISoundPosition;

@SideOnly(Side.CLIENT)
public final class MachineSounds {
    // GT checks for a non-null enum before calling createSoundLoop with our own sound event.
    public static final SoundResource CUSTOM_LOOP = SoundResource.GTCEU_LOOP_HUM;

    private MachineSounds() {}

    public static GTSoundLoop loop(IGregTechTileEntity tile, String event, ISoundPosition position) {
        return new GTSoundLoop(new ResourceLocation(Tags.MODID, event), tile, false, true).setPosition(position);
    }
}
