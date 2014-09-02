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
    public void init() {
        this.buttons
            .add(
                this.forceUnicodeButton = new OptionButtonWidget(
                    100, this.width / 2 - 155, this.height - 38, GameOption.FORCE_UNICODE_FONT, this.options.getStringOption(GameOption.FORCE_UNICODE_FONT)
                )
            );
        this.buttons.add(this.doneButton = new OptionButtonWidget(6, this.width / 2 - 155 + 160, this.height - 38, I18n.translate("gui.done")));
        this.field_1205 = new class_381(this, this.client);
        this.field_1205.setButtonIds(7, 8);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.field_1205.handleMouse();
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
                case 100:
                    if (var1 instanceof OptionButtonWidget) {
                        this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                        var1.message = this.options.getStringOption(GameOption.FORCE_UNICODE_FONT);
                        Window var2 = new Window(this.client, this.client.width, this.client.height);
                        int var3 = var2.getWidth();
                        int var4 = var2.getHeight();
                        this.init(this.client, var3, var4);
                    }
                    break;
                default:
                    this.field_1205.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_1205.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("options.language"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + I18n.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }
}

