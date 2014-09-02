package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.options.ControlsListWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class class_1821 implements class_1803 {
    private final String field_7803;
    private final int field_7804;

    public class_1821(ControlsListWidget var1, String var2) {
        this.field_7802 = var1;
        this.field_7803 = I18n.translate(var2);
        this.field_7804 = ControlsListWidget.method_6773(var1).textRenderer.getStringWidth(this.field_7803);
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        ControlsListWidget.method_6773(this.field_7802)
            .textRenderer
            .draw(
                this.field_7803,
                ControlsListWidget.method_6773(this.field_7802).currentScreen.width / 2 - this.field_7804 / 2,
                var3 + var5 - ControlsListWidget.method_6773(this.field_7802).textRenderer.fontHeight - 1,
                16777215
            );
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void method_9473(int var1, int var2, int var3) {
    }
}

