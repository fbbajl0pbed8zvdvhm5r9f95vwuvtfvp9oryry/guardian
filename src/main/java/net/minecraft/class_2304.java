package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class class_2304 implements class_1803 {
    private final MinecraftClient field_10389 = MinecraftClient.getInstance();
    private final DrawableHelper field_10390;
    private final DrawableHelper field_10391;
    private DrawableHelper field_10392;

    public class_2304(DrawableHelper var1, DrawableHelper var2) {
        this.field_10390 = var1;
        this.field_10391 = var2;
    }

    public DrawableHelper method_9498() {
        return this.field_10390;
    }

    public DrawableHelper method_9507() {
        return this.field_10391;
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        this.method_9500(this.field_10390, var3, var6, var7, false);
        this.method_9500(this.field_10391, var3, var6, var7, false);
    }

    private void method_9500(DrawableHelper var1, int var2, int var3, int var4, boolean var5) {
        if (var1 != null) {
            if (var1 instanceof ButtonWidget) {
                this.method_9502((ButtonWidget)var1, var2, var3, var4, var5);
            } else if (var1 instanceof TextFieldWidget) {
                this.method_9504((TextFieldWidget)var1, var2, var5);
            } else if (var1 instanceof LabelWidget) {
                this.method_9505((LabelWidget)var1, var2, var3, var4, var5);
            }
        }
    }

    private void method_9502(ButtonWidget var1, int var2, int var3, int var4, boolean var5) {
        var1.y = var2;
        if (!var5) {
            var1.render(this.field_10389, var3, var4);
        }
    }

    private void method_9504(TextFieldWidget var1, int var2, boolean var3) {
        var1.y = var2;
        if (!var3) {
            var1.render();
        }
    }

    private void method_9505(LabelWidget var1, int var2, int var3, int var4, boolean var5) {
        var1.y = var2;
        if (!var5) {
            var1.render(this.field_10389, var3, var4);
        }
    }

    @Override
    public void method_9473(int var1, int var2, int var3) {
        this.method_9500(this.field_10390, var3, 0, 0, true);
        this.method_9500(this.field_10391, var3, 0, 0, true);
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        boolean var7 = this.method_9499(this.field_10390, var2, var3, var4);
        boolean var8 = this.method_9499(this.field_10391, var2, var3, var4);
        return var7 || var8;
    }

    private boolean method_9499(DrawableHelper var1, int var2, int var3, int var4) {
        if (var1 == null) {
            return false;
        }

        if (var1 instanceof ButtonWidget) {
            return this.method_9501((ButtonWidget)var1, var2, var3, var4);
        }

        if (var1 instanceof TextFieldWidget) {
            this.method_9503((TextFieldWidget)var1, var2, var3, var4);
        }

        return false;
    }

    private boolean method_9501(ButtonWidget var1, int var2, int var3, int var4) {
        boolean var5 = var1.isMouseOver(this.field_10389, var2, var3);
        if (var5) {
            this.field_10392 = var1;
        }

        return var5;
    }

    private void method_9503(TextFieldWidget var1, int var2, int var3, int var4) {
        var1.mouseClicked(var2, var3, var4);
        if (var1.isFocused()) {
            this.field_10392 = var1;
        }
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.method_9508(this.field_10390, var2, var3, var4);
        this.method_9508(this.field_10391, var2, var3, var4);
    }

    private void method_9508(DrawableHelper var1, int var2, int var3, int var4) {
        if (var1 != null) {
            if (var1 instanceof ButtonWidget) {
                this.method_9509((ButtonWidget)var1, var2, var3, var4);
            }
        }
    }

    private void method_9509(ButtonWidget var1, int var2, int var3, int var4) {
        var1.mouseReleased(var2, var3);
    }
}

