package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class LanguageOptionsScreen extends Screen {
    protected Screen parent;
    private int reloadTimer = -1;
    private LanguageOptionsScreen__LanguageSelectionListWidget languageSelectionListWidget;
    private final GameOptions options;
    private OptionButtonWidget doneButton;

    public LanguageOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(this.doneButton = new OptionButtonWidget(6, this.width / 2 - 75, this.height - 38, var1.translate("gui.done")));
        this.languageSelectionListWidget = new LanguageOptionsScreen__LanguageSelectionListWidget(this);
        this.languageSelectionListWidget.setScrollButtonIds(this.buttons, 7, 8);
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
                default:
                    this.languageSelectionListWidget.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.languageSelectionListWidget.render(var1, var2, var3);
        if (this.reloadTimer <= 0) {
            this.minecraft.texturePacks.reload();
            this.reloadTimer += 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("options.language"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + var4.translate("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.reloadTimer--;
    }
}

