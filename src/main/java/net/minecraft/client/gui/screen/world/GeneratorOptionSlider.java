package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class GeneratorOptionSlider extends ButtonWidget {
    private float amount = 1.0F;
    public boolean hovered;
    private final String key;
    private final float min;
    private final float max;
    private final OverworldGeneratorOptionsWidget.Controller controller;
    private GeneratorOptionSlider.ValueFormatter formatter;

    public GeneratorOptionSlider(
        OverworldGeneratorOptionsWidget.Controller controller,
        int i,
        int j,
        int k,
        String string,
        float f,
        float g,
        float h,
        GeneratorOptionSlider.ValueFormatter valueFormatter
    ) {
        super(i, j, k, 150, 20, "");
        this.key = string;
        this.min = f;
        this.max = g;
        this.amount = (h - f) / (g - f);
        this.formatter = valueFormatter;
        this.controller = controller;
        this.message = this.updateMessage();
    }

    public float getValue() {
        return this.min + (this.max - this.min) * this.amount;
    }

    public void setValue(float f, boolean bl) {
        this.amount = (f - this.min) / (this.max - this.min);
        this.message = this.updateMessage();
        if (bl) {
            this.controller.setValue(this.id, this.getValue());
        }
    }

    public float getAmount() {
        return this.amount;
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

    @Override
    protected void renderBackground(Minecraft minecraft, int i, int j) {
        if (this.visible) {
            if (this.hovered) {
                this.amount = (float)(i - (this.x + 4)) / (this.width - 8);
                if (this.amount < 0.0F) {
                    this.amount = 0.0F;
                }

                if (this.amount > 1.0F) {
                    this.amount = 1.0F;
                }

                this.message = this.updateMessage();
                this.controller.setValue(this.id, this.getValue());
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.amount * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.amount * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    public void setAmount(float f) {
        this.amount = f;
        this.message = this.updateMessage();
        this.controller.setValue(this.id, this.getValue());
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, int i, int j) {
        if (super.mouseClicked(minecraft, i, j)) {
            this.amount = (float)(i - (this.x + 4)) / (this.width - 8);
            if (this.amount < 0.0F) {
                this.amount = 0.0F;
            }

            if (this.amount > 1.0F) {
                this.amount = 1.0F;
            }

            this.message = this.updateMessage();
            this.controller.setValue(this.id, this.getValue());
            this.hovered = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int i, int j) {
        this.hovered = false;
    }

    @Environment(EnvType.CLIENT)
    public interface ValueFormatter {
        String formatValue(int i, String string, float f);
    }
}

