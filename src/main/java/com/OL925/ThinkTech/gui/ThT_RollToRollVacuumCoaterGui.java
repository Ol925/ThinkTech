package com.OL925.ThinkTech.gui;

import com.OL925.ThinkTech.common.MTE.ThT_RollToRollVacuumCoater;
import com.OL925.ThinkTech.common.block.CoaterComponent;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_RollToRollVacuumCoaterGui extends MTEMultiBlockBaseGui<ThT_RollToRollVacuumCoater> {
    private static final CoaterComponent[] PARTS = CoaterComponent.values();

    public ThT_RollToRollVacuumCoaterGui(ThT_RollToRollVacuumCoater multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        for (CoaterComponent.Kind kind : CoaterComponent.Kind.values()) {
            IntSyncValue part = new IntSyncValue(() -> multiblock.getDisplayedComponent(kind));
            syncManager.syncValue("r2r_" + kind.channel, part);
            terminal.child(IKey.dynamic(() -> part.getValue() < 0 ? "" : PARTS[part.getValue()].description())
                .color(Color.WHITE.main)
                .asWidget()
                .textAlign(Alignment.CenterLeft)
                .setEnabledIf(w -> part.getValue() >= 0)
                .marginBottom(2)
                .fullWidth());
        }
        return terminal;
    }
}
