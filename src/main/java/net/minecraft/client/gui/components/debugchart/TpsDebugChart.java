package net.minecraft.client.gui.components.debugchart;

import java.util.Locale;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.SampleLogger;
import net.minecraft.util.TimeUtil;

@Environment(EnvType.CLIENT)
public class TpsDebugChart extends AbstractDebugChart {
    private static final int RED = -65536;
    private static final int YELLOW = -256;
    private static final int GREEN = -16711936;
    private final Supplier<Float> msptSupplier;

    public TpsDebugChart(Font font, SampleLogger logger, Supplier<Float> msptSupplier) {
        super(font, logger);
        this.msptSupplier = msptSupplier;
    }

    @Override
    protected void renderAdditionalLinesAndLabels(GuiGraphics guiGraphics, int x, int width, int height) {
        float f = (float)TimeUtil.MILLISECONDS_PER_SECOND / this.msptSupplier.get();
        this.drawStringWithShade(guiGraphics, String.format("%.1f TPS", f), x + 1, height - 60 + 1);
    }

    @Override
    protected String toDisplayString(double value) {
        return String.format(Locale.ROOT, "%d ms", (int)Math.round(toMilliseconds(value)));
    }

    @Override
    protected int getSampleHeight(double value) {
        return (int)Math.round(toMilliseconds(value) * 60.0 / this.msptSupplier.get().floatValue());
    }

    @Override
    protected int getSampleColor(long value) {
        float f = this.msptSupplier.get();
        return this.getSampleColor(toMilliseconds(value), 0.0, -16711936, f / 2.0, -256, f, -65536);
    }

    private static double toMilliseconds(double value) {
        return value / 1000000.0;
    }
}

