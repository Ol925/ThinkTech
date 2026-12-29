package com.OL925.ThinkTech.gui;

import net.minecraft.util.StatCollector;

import com.OL925.ThinkTech.common.MTE.ThT_FixedBedAdsorptionTower;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_FixedBedAdsorptionTowerGui extends MTEMultiBlockBaseGui<ThT_FixedBedAdsorptionTower> {

    public ThT_FixedBedAdsorptionTowerGui(ThT_FixedBedAdsorptionTower multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        IntSyncValue bedsSyncer = new IntSyncValue(multiblock::getDisplayedBedCount);
        syncManager.syncValue("fbatBedCount", bedsSyncer);

        return super.createTerminalTextWidget(syncManager, parent)
            .child(
                IKey.dynamic(() -> {
                    int beds = bedsSyncer.getValue();
                    return StatCollector.translateToLocalFormatted(
                        "mte.FBAT.status",
                        beds,
                        ThT_FixedBedAdsorptionTower.getPowerPercent(beds));
                })
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .setEnabledIf(w -> bedsSyncer.getValue() > 0)
                    .marginBottom(2)
                    .fullWidth());
    }
}
