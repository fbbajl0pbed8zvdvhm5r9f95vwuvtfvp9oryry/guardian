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
    private String key;
    private final float min;
    private final float max;
    private final OverworldGeneratorOptionsWidget__Controller controller;
    private GeneratorOptionSlider__ValueFormatter formatter;

    public GeneratorOptionSlider(
        OverworldGeneratorOptionsWidget__Controller var1,
        int var2,
        int var3,
        int var4,
        String var5,
        float var6,
        float var7,
        float var8,
        GeneratorOptionSlider__ValueFormatter var9
    ) {
        super(var2, var3, var4, 150, 20, "");
        this.key = var5;
        this.min = var6;
        this.max = var7;
        this.amount = (var8 - var6) / (var7 - var6);
        this.formatter = var9;
        this.controller = var1;
        this.message = this.updateMessage();
    }

    public float getValue() {
        return this.min + (this.max - this.min) * this.amount;
    }

    public void setValue(float var1, boolean var2) {
        this.amount = (var1 - this.min) / (this.max - this.min);
        this.message = this.updateMessage();
        if (var2) {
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
    protected int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void renderBackground(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            if (this.hovered) {
                this.amount = (float)(var2 - (this.x + 4)) / (this.width - 8);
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

    public void setAmount(float var1) {
        this.amount = var1;
        this.message = this.updateMessage();
        this.controller.setValue(this.id, this.getValue());
    }

    @Override
    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        if (super.mouseClicked(var1, var2, var3)) {
            this.amount = (float)(var2 - (this.x + 4)) / (this.width - 8);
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
    public void mouseReleased(int var1, int var2) {
        this.hovered = false;
    }
}

