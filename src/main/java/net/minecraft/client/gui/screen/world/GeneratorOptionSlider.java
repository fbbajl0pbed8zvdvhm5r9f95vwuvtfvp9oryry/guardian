package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class GeneratorOptionSlider extends ButtonWidget {
    private double hovered = 1.0;
    private final String key;
    private final double min;
    private final double max;
    private final OverworldGeneratorOptionsWidget.Controller controller;
    private GeneratorOptionSlider.ValueFormatter formatter;

    public GeneratorOptionSlider(
        OverworldGeneratorOptionsWidget.Controller controller,
        int i,
        int j,
        int k,
        String string,
        double d,
        double e,
        double f,
        GeneratorOptionSlider.ValueFormatter valueFormatter
    ) {
        super(i, j, k, 150, 20, "");
        this.key = string;
        this.min = d;
        this.max = e;
        this.hovered = (f - d) / (e - d);
        this.formatter = valueFormatter;
        this.controller = controller;
        this.message = this.updateMessage();
    }

    public double getValue() {
        return this.min + (this.max - this.min) * this.hovered;
    }

    public void setValue(double d, boolean bl) {
        this.hovered = (d - this.min) / (this.max - this.min);
        this.message = this.updateMessage();
        if (bl) {
            this.controller.setValue(this.id, this.getValue());
        }
    }

    public double getAmount() {
        return this.hovered;
    }

    private String updateMessage() {
        return this.formatter == null
            ? I18n.translate(this.key) + ": " + this.getValue()
            : this.formatter.formatValue(this.id, I18n.translate(this.key), this.getValue());
    }

    @Override
    protected int getYImage(boolean bl) {
        return 0;
    }

    private void m_37279642(double d, double e) {
        this.hovered = (d - (this.x + 4)) / (this.width - 8);
        if (this.hovered < 0.0) {
            this.hovered = 0.0;
        }

        if (this.hovered > 1.0) {
            this.hovered = 1.0;
        }

        this.message = this.updateMessage();
        this.controller.setValue(this.id, this.getValue());
    }

    @Override
    protected void renderBackground(Minecraft minecraft, int i, int j) {
        if (this.visible) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.hovered * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.hovered * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    public void setAmount(double d) {
        this.hovered = d;
        this.message = this.updateMessage();
        this.controller.setValue(this.id, this.getValue());
    }

    @Override
    public void click(double d, double e) {
        super.click(d, e);
        this.m_37279642(d, e);
    }

    @Override
    protected void drag(double d, double e, double f, double g) {
        super.drag(d, e, f, g);
        this.m_37279642(d, e);
    }

    @Environment(EnvType.CLIENT)
    public interface ValueFormatter {
        String formatValue(int i, String string, double d);
    }
}

