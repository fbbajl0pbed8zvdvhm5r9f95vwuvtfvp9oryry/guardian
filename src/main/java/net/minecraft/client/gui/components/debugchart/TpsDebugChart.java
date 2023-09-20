package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.SampleLogger;

@Environment(EnvType.CLIENT)
public class TpsDebugChart extends AbstractDebugChart {
    private static final int RED = -65536;
    private static final int YELLOW = -256;
    private static final int GREEN = -16711936;
    private static final int CHART_TOP_VALUE = 50;

    public TpsDebugChart(Font font, SampleLogger logger) {
        super(font, logger);
    }

    @Override
    protected void renderAdditionalLinesAndLabels(GuiGraphics guiGraphics, int x, int width, int height) {
        this.drawStringWithShade(guiGraphics, "20 TPS", x + 1, height - 60 + 1);
    }

    @Override
    protected String toDisplayString(double value) {
        return String.format(Locale.ROOT, "%d ms", (int)Math.round(toMilliseconds(value)));
    }

    @Override
    protected int getSampleHeight(double value) {
        return (int)Math.round(toMilliseconds(value) * 60.0 / 50.0);
    }

    @Override
    protected int getSampleColor(long value) {
        return this.getSampleColor(toMilliseconds(value), 0.0, -16711936, 25.0, -256, 50.0, -65536);
    }

    private static double toMilliseconds(double value) {
        return value / 1000000.0;
    }
}

