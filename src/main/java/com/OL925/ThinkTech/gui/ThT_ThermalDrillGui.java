package com.OL925.ThinkTech.gui;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import com.OL925.ThinkTech.common.MTE.ThT_ThermalDrill;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

/**
 * GT-style controller GUI with cycle progress and remaining burn time. Coal is supplied through the
 * steam input bus; there is no controller fuel slot.
 */
public class ThT_ThermalDrillGui extends MTEMultiBlockBaseGui<ThT_ThermalDrill> {

    public ThT_ThermalDrillGui(ThT_ThermalDrill multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        IntSyncValue burnTimeSyncer = new IntSyncValue(multiblock::getBurnTime, multiblock::setBurnTime);
        syncManager.syncValue("thermalDrillBurnTime", burnTimeSyncer);

        IntSyncValue progressSyncer = (IntSyncValue) syncManager.getSyncHandlerFromMapKey("progressTime:0");
        IntSyncValue maxProgressSyncer = (IntSyncValue) syncManager.getSyncHandlerFromMapKey("maxProgressTime:0");

        return super.createTerminalTextWidget(syncManager, parent)
            .child(
                IKey.lang("mte.ThermalDrill.ui.fuel_source")
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .marginBottom(2)
                    .fullWidth())
            .child(
                IKey.dynamic(
                    () -> StatCollector
                        .translateToLocalFormatted("mte.ThermalDrill.ui.burn", burnTimeSyncer.getValue()))
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .marginBottom(2)
                    .fullWidth())
            .child(
                IKey.dynamic(() -> {
                    int max = maxProgressSyncer.getValue();
                    int current = progressSyncer.getValue();
                    int percent = max > 0 ? (int) (current * 100L / max) : 0;
                    return StatCollector
                        .translateToLocalFormatted("mte.ThermalDrill.ui.progress", percent, current, max);
                })
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .marginBottom(2)
                    .fullWidth());
    }
}
