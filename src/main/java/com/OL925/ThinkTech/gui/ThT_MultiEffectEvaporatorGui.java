package com.OL925.ThinkTech.gui;

import net.minecraft.util.StatCollector;

import com.OL925.ThinkTech.common.MTE.ThT_MultiEffectEvaporator;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

public class ThT_MultiEffectEvaporatorGui extends MTEMultiBlockBaseGui<ThT_MultiEffectEvaporator> {

    public ThT_MultiEffectEvaporatorGui(ThT_MultiEffectEvaporator multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        IntSyncValue effectSyncer = new IntSyncValue(multiblock::getEffectCount);
        IntSyncValue rateSyncer = new IntSyncValue(multiblock::getAverageSteamRate);
        BooleanSyncValue waitingSyncer = new BooleanSyncValue(multiblock::isWaitingForSteam);
        syncManager.syncValue("meeEffectCount", effectSyncer);
        syncManager.syncValue("meeSteamRate", rateSyncer);
        syncManager.syncValue("meeWaitingForSteam", waitingSyncer);

        return super.createTerminalTextWidget(syncManager, parent)
            .child(
                IKey.dynamic(() -> {
                    int effects = effectSyncer.getValue();
                    return StatCollector.translateToLocalFormatted(
                        "mte.MEE.status",
                        effects,
                        ThT_MultiEffectEvaporator.getSteamPercent(effects),
                        rateSyncer.getValue());
                })
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .setEnabledIf(w -> effectSyncer.getValue() > 0)
                    .marginBottom(2)
                    .fullWidth())
            .child(
                IKey.dynamic(() -> StatCollector.translateToLocal("GT5U.gui.text.recipe_result.mee_no_steam"))
                    .color(Color.RED.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .setEnabledIf(w -> waitingSyncer.getValue())
                    .marginBottom(2)
                    .fullWidth());
    }
}
