package com.OL925.ThinkTech.gui;

import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import com.OL925.ThinkTech.common.MTE.ThT_MeltSpinner;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_MeltSpinnerGui extends MTEMultiBlockBaseGui<ThT_MeltSpinner> {
    public ThT_MeltSpinnerGui(ThT_MeltSpinner multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        IntSyncValue state = new IntSyncValue(multiblock::getDisplayState);
        syncManager.syncValue("spinner", state);
        terminal.child(IKey.dynamic(() -> {
            int value = state.getValue();
            int lanes = (value >> 3) & 15;
            String key = lanes == 0 ? "idle" : (value & 128) != 0 ? "enhanced" : "internal";
            return translateToLocalFormatted("mte.MS." + key, value & 7, lanes);
        }).color(Color.WHITE.main).asWidget().textAlign(Alignment.CenterLeft)
            .setEnabledIf(w -> state.getValue() != 0).marginBottom(2).fullWidth());
        return terminal;
    }
}
