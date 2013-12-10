package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_381;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.util.Window;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected Screen parent;
    private class_381 field_1205;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget forceUnicodeButton;
    private OptionButtonWidget doneButton;

    public LanguageOptionsScreen(Screen var1, GameOptions var2, LanguageManager var3) {
        this.parent = var1;
        this.options = var2;
        this.languageManager = var3;
    }

    @Override
    public void method_21947() {
        boolean var1 = false;
        if (this.forceUnicodeButton != null) {
        }

        this.field_22537
            .add(
                this.forceUnicodeButton = new OptionButtonWidget(
                    100,
                    this.field_22535 / 2 - 155,
                    this.field_22536 - 38,
                    GameOption.FORCE_UNICODE_FONT,
                    this.options.getStringOption(GameOption.FORCE_UNICODE_FONT)
                )
            );
        this.field_22537.add(this.doneButton = new OptionButtonWidget(6, this.field_22535 / 2 - 155 + 160, this.field_22536 - 38, I18n.translate("gui.done")));
        this.field_1205 = new class_381(this);
        this.field_1205.method_21913(7, 8);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            switch (var1.id) {
                case 5:
                    break;
                case 6:
                    this.field_22534.setScreen(this.parent);
                    break;
                case 100:
                    if (var1 instanceof OptionButtonWidget) {
                        this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                        var1.field_22510 = this.options.getStringOption(GameOption.FORCE_UNICODE_FONT);
                        Window var2 = new Window(this.field_22534, this.field_22534.width, this.field_22534.height);
                        int var3 = var2.getWidth();
                        int var4 = var2.getHeight();
                        this.method_21929(this.field_22534, var3, var4);
                    }
                    break;
                default:
                    this.field_1205.method_21902(var1);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.field_1205.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("options.language"), this.field_22535 / 2, 16, 16777215);
        this.method_21881(this.field_22540, "(" + I18n.translate("options.languageWarning") + ")", this.field_22535 / 2, this.field_22536 - 56, 8421504);
        super.method_21925(var1, var2, var3);
    }
}

