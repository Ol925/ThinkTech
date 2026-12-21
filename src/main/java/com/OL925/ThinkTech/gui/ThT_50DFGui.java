package com.OL925.ThinkTech.gui;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

import java.nio.charset.StandardCharsets;

import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.OL925.ThinkTech.common.MTE.ThT_50DF;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.utils.Color;
import com.cleanroommc.modularui.value.sync.DynamicSyncHandler;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widgets.DynamicSyncedWidget;
import com.cleanroommc.modularui.widgets.FluidDisplayWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTWidgetThemes;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

/**
 * MUI2 controller GUI for ThT_50DF (Wartsila 50DF).
 * Shows the internal 2B EU virtual energy pool and each active fuel thread as
 * (fluid icon) Name xxx L/t.
 */
public class ThT_50DFGui extends MTEMultiBlockBaseGui<ThT_50DF> {

    private static final int CYCLE_TICKS = 20;

    public ThT_50DFGui(ThT_50DF multiblock) {
        super(multiblock);
        withMachineModeIcons(
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_DEFAULT,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_POLARIZER);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        LongSyncValue poolSyncer = new LongSyncValue(multiblock::getInternalEnergy, multiblock::setInternalEnergy);
        syncManager.syncValue("tht50dfInternalEU", poolSyncer);

        StringSyncValue fuelRatesSyncer = new StringSyncValue(
            multiblock::getActiveFuelRatesEncoded,
            multiblock::setActiveFuelRatesEncoded);
        syncManager.syncValue("tht50dfFuelRates", fuelRatesSyncer);

        DynamicSyncHandler fuelListHandler = new DynamicSyncHandler()
            .widgetProvider((sm, buf) -> buildFuelListWidget(buf != null ? readUtf8(buf) : fuelRatesSyncer.getValue()))
            .allowC2S();

        fuelRatesSyncer.setChangeListener(
            () -> fuelListHandler.notifyUpdate(buf -> writeUtf8(buf, fuelRatesSyncer.getValue())));

        return super.createTerminalTextWidget(syncManager, parent)
            .child(
                IKey.dynamic(() -> {
                    long stored = poolSyncer.getValue();
                    long cap = ThT_50DF.INTERNAL_ENERGY_CAPACITY;
                    int percent = (int) (stored * 100L / cap);
                    return translateToLocalFormatted(
                        "mte.50DF.info.energy_pool",
                        formatNumber(stored),
                        formatNumber(cap),
                        percent);
                })
                    .color(Color.WHITE.main)
                    .asWidget()
                    .textAlign(Alignment.CenterLeft)
                    .marginBottom(2)
                    .fullWidth())
            .child(
                new DynamicSyncedWidget<>().widthRel(0.95f)
                    .coverChildrenHeight(0)
                    .marginBottom(2)
                    .initialChild(buildFuelListWidget(multiblock.getActiveFuelRatesEncoded()))
                    .syncHandler(fuelListHandler));
    }

    private static Flow emptyColumn() {
        return Flow.column()
            .fullWidth()
            .coverChildrenHeight(0)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .childPadding(1);
    }

    private static void writeUtf8(PacketBuffer buf, String value) {
        byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
        buf.writeInt(bytes.length);
        buf.writeBytes(bytes);
    }

    private static String readUtf8(PacketBuffer buf) {
        if (buf.readableBytes() < 4) return "";
        int len = buf.readInt();
        if (len <= 0 || len > buf.readableBytes()) return "";
        byte[] bytes = new byte[len];
        buf.readBytes(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private IWidget buildFuelListWidget(String encoded) {
        Flow column = emptyColumn();
        if (encoded == null || encoded.isEmpty()) {
            return column;
        }

        int count = 0;
        String[] entries = encoded.split(";");
        for (String entry : entries) {
            if (entry.isEmpty()) continue;
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq >= entry.length() - 1) continue;

            String fluidName = entry.substring(0, eq);
            long ratePerSec;
            try {
                ratePerSec = Long.parseLong(entry.substring(eq + 1));
            } catch (NumberFormatException ignored) {
                continue;
            }
            if (ratePerSec <= 0L) continue;

            Fluid fluid = FluidRegistry.getFluid(fluidName);
            if (fluid == null) continue;

            if (count == 0) {
                column.child(
                    IKey.lang("mte.50DF.ui.fuel_consumption")
                        .color(Color.WHITE.main)
                        .asWidget()
                        .textAlign(Alignment.CenterLeft)
                        .height(10)
                        .fullWidth());
            }

            FluidStack fluidStack = new FluidStack(fluid, 1);
            String localizedName = fluidStack.getLocalizedName();
            String ratePerTickText = (ratePerSec % CYCLE_TICKS == 0L) ? formatNumber(ratePerSec / CYCLE_TICKS)
                : formatNumber(ratePerSec / (double) CYCLE_TICKS);
            String ratePerSecText = formatNumber(ratePerSec);

            Flow row = Flow.row()
                .fullWidth()
                .height(14)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .child(
                    new FluidDisplayWidget().disableThemeBackground(true)
                        .disableHoverThemeBackground(true)
                        .widgetTheme(GTWidgetThemes.BACKGROUND_TERMINAL)
                        .displayAmount(false)
                        .value(fluidStack)
                        .size(12, 12)
                        .marginRight(3))
                .child(
                    IKey.str(EnumChatFormatting.AQUA + localizedName + EnumChatFormatting.WHITE + " " + ratePerTickText + " L/t")
                        .scale(0.85f)
                        .asWidget()
                        .textAlign(Alignment.CenterLeft)
                        .expanded()
                        .height(12))
                .tooltip(
                    t -> t.addLine(
                        EnumChatFormatting.AQUA + localizedName
                            + "\n"
                            + EnumChatFormatting.WHITE
                            + ratePerTickText
                            + " L/t ("
                            + ratePerSecText
                            + " L/s)"));

            column.child(row);
            count++;
        }

        return column;
    }
}
