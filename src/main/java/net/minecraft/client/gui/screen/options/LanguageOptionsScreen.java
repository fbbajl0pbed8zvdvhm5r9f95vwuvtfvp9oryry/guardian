package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.render.Window;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected Screen parent;
    private LanguageOptionsScreen__LanguageSelectionListWidget languageSelectionListWidget;
    private final GameOptions options;
    private final LanguageManager languageManager;
    private OptionButtonWidget forceUnicodeFontButton;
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
                this.forceUnicodeFontButton = new OptionButtonWidget(
                    100,
                    this.width / 2 - 155,
                    this.height - 38,
                    GameOptions__Option.FORCE_UNICODE_FONT,
                    this.options.getAsString(GameOptions__Option.FORCE_UNICODE_FONT)
                )
            );
        this.buttons.add(this.doneButton = new OptionButtonWidget(6, this.width / 2 - 155 + 160, this.height - 38, I18n.translate("gui.done")));
        this.languageSelectionListWidget = new LanguageOptionsScreen__LanguageSelectionListWidget(this, this.minecraft);
        this.languageSelectionListWidget.setScrollButtonIds(7, 8);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.languageSelectionListWidget.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 5:
                    break;
                case 6:
                    this.minecraft.openScreen(this.parent);
                    break;
                case 100:
                    if (var1 instanceof OptionButtonWidget) {
                        this.options.set(((OptionButtonWidget)var1).getOption(), 1);
                        var1.message = this.options.getAsString(GameOptions__Option.FORCE_UNICODE_FONT);
                        Window var2 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
                        int var3 = var2.getWidth();
                        int var4 = var2.getHeight();
                        this.init(this.minecraft, var3, var4);
                    }
                    break;
                default:
                    this.languageSelectionListWidget.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.languageSelectionListWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("options.language"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + I18n.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }
}

