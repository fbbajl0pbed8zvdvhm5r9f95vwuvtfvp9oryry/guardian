package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ConfirmationScreen extends Screen {
    private final ConfirmationType type;
    private final String title;
    private final String description;
    protected final Screen parent;
    protected final String confirmYes;
    protected final String confirmNo;
    protected final int id;

    public ConfirmationScreen(Screen var1, ConfirmationType var2, String var3, String var4, int var5) {
        this.parent = var1;
        this.id = var5;
        this.type = var2;
        this.title = var3;
        this.description = var4;
        this.confirmYes = I18n.translate("gui.yes");
        this.confirmNo = I18n.translate("gui.no");
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 112, this.confirmYes));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 112, this.confirmNo));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.parent.confirmResult(var1.id == 0, this.id);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.type.text, this.width / 2, 70, this.type.color);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 90, 16777215);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 110, 16777215);
        super.render(var1, var2, var3);
    }
}

