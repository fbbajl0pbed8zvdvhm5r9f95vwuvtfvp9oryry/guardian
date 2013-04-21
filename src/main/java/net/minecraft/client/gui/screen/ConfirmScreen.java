package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    protected Screen listener;
    protected String title;
    private String description;
    protected String confirmText;
    protected String abortText;
    protected int id;

    public ConfirmScreen(Screen var1, String var2, String var3, int var4) {
        this.listener = var1;
        this.title = var2;
        this.description = var3;
        this.id = var4;
        Language var5 = Language.getInstance();
        this.confirmText = var5.translate("gui.yes");
        this.abortText = var5.translate("gui.no");
    }

    public ConfirmScreen(Screen var1, String var2, String var3, String var4, String var5, int var6) {
        this.listener = var1;
        this.title = var2;
        this.description = var3;
        this.confirmText = var4;
        this.abortText = var5;
        this.id = var6;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmText));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.abortText));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.listener.confirmResult(var1.id == 0, this.id);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 90, 16777215);
        super.render(var1, var2, var3);
    }
}

