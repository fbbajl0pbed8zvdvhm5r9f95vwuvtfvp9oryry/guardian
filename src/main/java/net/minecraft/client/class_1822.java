package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.options.ControlsListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public class class_1822 implements class_1803 {
    private final KeyBinding field_7806;
    private final String field_7807;
    private final ButtonWidget field_7808;
    private final ButtonWidget field_7809;

    private class_1822(ControlsListWidget var1, KeyBinding var2) {
        this.field_7805 = var1;
        this.field_7806 = var2;
        this.field_7807 = I18n.translate(var2.getTranslationKey());
        this.field_7808 = new ButtonWidget(0, 0, 0, 75, 18, I18n.translate(var2.getTranslationKey()));
        this.field_7809 = new ButtonWidget(0, 0, 0, 50, 18, I18n.translate("controls.reset"));
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
        boolean var10 = ControlsListWidget.method_6774(this.field_7805).selectedKeyBinding == this.field_7806;
        ControlsListWidget.method_6773(this.field_7805)
            .textRenderer
            .draw(
                this.field_7807,
                var2 + 90 - ControlsListWidget.method_6775(this.field_7805),
                var3 + var5 / 2 - ControlsListWidget.method_6773(this.field_7805).textRenderer.fontHeight / 2,
                16777215
            );
        this.field_7809.x = var2 + 190;
        this.field_7809.y = var3;
        this.field_7809.field_22511 = this.field_7806.getCode() != this.field_7806.getDefaultCode();
        this.field_7809.method_21887(ControlsListWidget.method_6773(this.field_7805), var7, var8);
        this.field_7808.x = var2 + 105;
        this.field_7808.y = var3;
        this.field_7808.field_22510 = GameOptions.getFormattedNameForKeyCode(this.field_7806.getCode());
        boolean var11 = false;
        if (this.field_7806.getCode() != 0) {
            for (KeyBinding var15 : ControlsListWidget.method_6773(this.field_7805).options.allKeys) {
                if (var15 != this.field_7806 && var15.getCode() == this.field_7806.getCode()) {
                    var11 = true;
                    break;
                }
            }
        }

        if (var10) {
            this.field_7808.field_22510 = Formatting.WHITE + "> " + Formatting.YELLOW + this.field_7808.field_22510 + Formatting.WHITE + " <";
        } else if (var11) {
            this.field_7808.field_22510 = Formatting.RED + this.field_7808.field_22510;
        }

        this.field_7808.method_21887(ControlsListWidget.method_6773(this.field_7805), var7, var8);
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.field_7808.method_21893(ControlsListWidget.method_6773(this.field_7805), var2, var3)) {
            ControlsListWidget.method_6774(this.field_7805).selectedKeyBinding = this.field_7806;
            return true;
        } else if (this.field_7809.method_21893(ControlsListWidget.method_6773(this.field_7805), var2, var3)) {
            ControlsListWidget.method_6773(this.field_7805).options.setKeyBindingCode(this.field_7806, this.field_7806.getDefaultCode());
            KeyBinding.updateKeysByCode();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.field_7808.method_21886(var2, var3);
        this.field_7809.method_21886(var2, var3);
    }
}

