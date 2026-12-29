package com.OL925.ThinkTech.gui;

import com.OL925.ThinkTech.common.MTE.ThT_DrillingRig;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_DrillingRigGui extends MTEMultiBlockBaseGui<ThT_DrillingRig> {

    public ThT_DrillingRigGui(ThT_DrillingRig multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        LongSyncValue required = new LongSyncValue(multiblock::getFullParallelEnergy);
        LongSyncValue available = new LongSyncValue(multiblock::getPowerBudget);
        IntSyncValue cap = new IntSyncValue(multiblock::getPowerLimitedParallel);
        syncManager.syncValue("drFullParallelEUt", required);
        syncManager.syncValue("drPowerBudget", available);
        syncManager.syncValue("drParallelCap", cap);

        return super.createTerminalTextWidget(syncManager, parent)
            .child(
                IKey.dynamic(() -> ThT_DrillingRig.parallelHint(required.getValue(), available.getValue(), cap.getValue()))
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .setEnabledIf(w -> multiblock.mMachine)
                    .marginBottom(2)
                    .fullWidth());
    }
}
