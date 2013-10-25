package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.render.Tessellator;

@Environment(EnvType.CLIENT)
public class class_1805 implements class_1803 {
    private final MinecraftClient field_7730 = MinecraftClient.getInstance();
    private final ButtonWidget field_7731;
    private final ButtonWidget field_7732;

    public class_1805(ButtonWidget var1, ButtonWidget var2) {
        this.field_7731 = var1;
        this.field_7732 = var2;
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
        if (this.field_7731 != null) {
            this.field_7731.y = var3;
            this.field_7731.method_21887(this.field_7730, var7, var8);
        }

        if (this.field_7732 != null) {
            this.field_7732.y = var3;
            this.field_7732.method_21887(this.field_7730, var7, var8);
        }
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.field_7731.method_21893(this.field_7730, var2, var3)) {
            if (this.field_7731 instanceof OptionButtonWidget) {
                this.field_7730.options.setOption(((OptionButtonWidget)this.field_7731).method_1088(), 1);
                this.field_7731.field_22510 = this.field_7730.options.getStringOption(GameOption.method_880(this.field_7731.id));
            }

            return true;
        } else if (this.field_7732 != null && this.field_7732.method_21893(this.field_7730, var2, var3)) {
            if (this.field_7732 instanceof OptionButtonWidget) {
                this.field_7730.options.setOption(((OptionButtonWidget)this.field_7732).method_1088(), 1);
                this.field_7732.field_22510 = this.field_7730.options.getStringOption(GameOption.method_880(this.field_7732.id));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.field_7731 != null) {
            this.field_7731.method_21886(var2, var3);
        }

        if (this.field_7732 != null) {
            this.field_7732.method_21886(var2, var3);
        }
    }
}

