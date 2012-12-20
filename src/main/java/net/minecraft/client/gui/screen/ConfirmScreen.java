package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class ConfirmScreen extends Screen {
    protected Screen field_1077;
    private String title;
    private String subtitle;
    protected String yesText;
    protected String noText;
    protected int identifier;

    public ConfirmScreen(Screen var1, String var2, String var3, int var4) {
        this.field_1077 = var1;
        this.title = var2;
        this.subtitle = var3;
        this.identifier = var4;
        Language var5 = Language.getInstance();
        this.yesText = var5.translate("gui.yes");
        this.noText = var5.translate("gui.no");
    }

    public ConfirmScreen(Screen var1, String var2, String var3, String var4, String var5, int var6) {
        this.field_1077 = var1;
        this.title = var2;
        this.subtitle = var3;
        this.yesText = var4;
        this.noText = var5;
        this.identifier = var6;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 96, this.yesText));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.noText));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.field_1077.confirmResult(var1.id == 0, this.identifier);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 70, 16777215);
        this.drawCenteredString(this.textRenderer, this.subtitle, this.width / 2, 90, 16777215);
        super.render(var1, var2, var3);
    }
}

