package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_381;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected Screen parent;
    private class_381 field_1205;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget doneButton;

    public LanguageOptionsScreen(Screen var1, GameOptions var2, LanguageManager var3) {
        this.parent = var1;
        this.options = var2;
        this.languageManager = var3;
    }

    @Override
    public void init() {
        this.buttons.add(this.doneButton = new OptionButtonWidget(6, this.width / 2 - 75, this.height - 38, I18n.method_5933("gui.done")));
        this.field_1205 = new class_381(this);
        this.field_1205.setButtonIds(7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 5:
                    break;
                case 6:
                    this.client.setScreen(this.parent);
                    break;
                default:
                    this.field_1205.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_1205.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("options.language"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + I18n.method_5933("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }
}

