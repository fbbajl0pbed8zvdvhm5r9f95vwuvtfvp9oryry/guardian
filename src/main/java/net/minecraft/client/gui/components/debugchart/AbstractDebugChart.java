package net.minecraft.client.gui.components.debugchart;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.SampleLogger;

@Environment(EnvType.CLIENT)
public abstract class AbstractDebugChart {
    protected static final int COLOR_GREY = 14737632;
    protected static final int CHART_HEIGHT = 60;
    protected static final int LINE_WIDTH = 1;
    protected final Font font;
    protected final SampleLogger logger;

    protected AbstractDebugChart(Font font, SampleLogger logger) {
        this.font = font;
        this.logger = logger;
    }

    public int getWidth(int maxWidth) {
        return Math.min(this.logger.capacity() + 2, maxWidth);
    }

    public void drawChart(GuiGraphics guiGraphics, int x, int width) {
        int i = guiGraphics.guiHeight();
        guiGraphics.fill(RenderType.guiOverlay(), x, i - 60, x + width, i, -1873784752);
        long l = 0L;
        long m = 2147483647L;
        long n = -2147483648L;
        int j = Math.max(0, this.logger.capacity() - (width - 2));
        int k = this.logger.size() - j;

        for (int o = 0; o < k; o++) {
            int p = x + o + 1;
            long q = this.logger.get(j + o);
            m = Math.min(m, q);
            n = Math.max(n, q);
            l += q;
            int r = this.getSampleHeight(q);
            int s = this.getSampleColor(q);
            guiGraphics.fill(RenderType.guiOverlay(), p, i - r, p + 1, i, s);
        }

        guiGraphics.hLine(RenderType.guiOverlay(), x, x + width - 1, i - 60, -1);
        guiGraphics.hLine(RenderType.guiOverlay(), x, x + width - 1, i - 1, -1);
        guiGraphics.vLine(RenderType.guiOverlay(), x, i - 60, i, -1);
        guiGraphics.vLine(RenderType.guiOverlay(), x + width - 1, i - 60, i, -1);
        if (k > 0) {
            String string = this.toDisplayString(m) + " min";
            String string2 = this.toDisplayString((double)l / k) + " avg";
            String string3 = this.toDisplayString(n) + " max";
            guiGraphics.drawString(this.font, string, x + 2, i - 60 - 9, 14737632);
            guiGraphics.drawCenteredString(this.font, string2, x + width / 2, i - 60 - 9, 14737632);
            guiGraphics.drawString(this.font, string3, x + width - this.font.width(string3) - 2, i - 60 - 9, 14737632);
        }

        this.renderAdditionalLinesAndLabels(guiGraphics, x, width, i);
    }

    protected void renderAdditionalLinesAndLabels(GuiGraphics guiGraphics, int x, int width, int height) {
    }

    protected void drawStringWithShade(GuiGraphics guiGraphics, String text, int x, int y) {
        guiGraphics.fill(RenderType.guiOverlay(), x, y, x + this.font.width(text) + 1, y + 9, -1873784752);
        guiGraphics.drawString(this.font, text, x + 1, y + 1, 14737632, false);
    }

    protected abstract String toDisplayString(double value);

    protected abstract int getSampleHeight(double value);

    protected abstract int getSampleColor(long value);

    protected int getSampleColor(double value, double minPosition, int minColor, double midPosition, int midColor, double maxPosition, int guiGraphics) {
        value = Mth.clamp(value, minPosition, maxPosition);
        return value < midPosition
            ? FastColor.ARGB32.lerp((float)(value / (midPosition - minPosition)), minColor, midColor)
            : FastColor.ARGB32.lerp((float)((value - midPosition) / (maxPosition - midPosition)), midColor, guiGraphics);
    }
}

