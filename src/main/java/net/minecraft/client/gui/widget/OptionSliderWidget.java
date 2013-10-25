package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOption;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class OptionSliderWidget extends ButtonWidget {
    private float value = 1.0F;
    public boolean dragging;
    private GameOption field_7740;
    private final float min;
    private final float max;

    public OptionSliderWidget(int var1, int var2, int var3, GameOption var4) {
        this(var1, var2, var3, var4, 0.0F, 1.0F);
    }

    public OptionSliderWidget(int var1, int var2, int var3, GameOption var4, float var5, float var6) {
        super(var1, var2, var3, 150, 20, "");
        this.field_7740 = var4;
        this.min = var5;
        this.max = var6;
        MinecraftClient var7 = MinecraftClient.getInstance();
        this.value = var4.method_6660(var7.options.getFLoatOption(var4));
        this.field_22510 = var7.options.getStringOption(var4);
    }

    @Override
    protected int method_21889(boolean var1) {
        return 0;
    }

    @Override
    protected void method_21892(MinecraftClient var1, int var2, int var3) {
        if (this.field_22512) {
            if (this.dragging) {
                this.value = (float)(var2 - (this.x + 4)) / (this.field_22508 - 8);
                if (this.value < 0.0F) {
                    this.value = 0.0F;
                }

                if (this.value > 1.0F) {
                    this.value = 1.0F;
                }

                float var4 = this.field_7740.method_6661(this.value);
                var1.options.setOption(this.field_7740, var4);
                this.value = this.field_7740.method_6660(var4);
                this.field_22510 = var1.options.getStringOption(this.field_7740);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.method_21883(this.x + (int)(this.value * (this.field_22508 - 8)), this.y, 0, 66, 4, 20);
            this.method_21883(this.x + (int)(this.value * (this.field_22508 - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean method_21893(MinecraftClient var1, int var2, int var3) {
        if (super.method_21893(var1, var2, var3)) {
            this.value = (float)(var2 - (this.x + 4)) / (this.field_22508 - 8);
            if (this.value < 0.0F) {
                this.value = 0.0F;
            }

            if (this.value > 1.0F) {
                this.value = 1.0F;
            }

            var1.options.setOption(this.field_7740, this.field_7740.method_6661(this.value));
            this.field_22510 = var1.options.getStringOption(this.field_7740);
            this.dragging = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void method_21886(int var1, int var2) {
        this.dragging = false;
    }
}

