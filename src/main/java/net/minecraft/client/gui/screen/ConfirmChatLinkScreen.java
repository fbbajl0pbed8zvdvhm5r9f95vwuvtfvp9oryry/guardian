package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public abstract class ConfirmChatLinkScreen extends ConfirmScreen {
    private String warning;
    private String copy;

    public ConfirmChatLinkScreen(Screen var1, String var2, int var3) {
        super(var1, Language.getInstance().translate("chat.link.confirm"), var2, var3);
        Language var4 = Language.getInstance();
        this.yesText = var4.translate("gui.yes");
        this.noText = var4.translate("gui.no");
        this.copy = var4.translate("chat.copy");
        this.warning = var4.translate("chat.link.warning");
    }

    @Override
    public void init() {
        this.buttons.add(new ButtonWidget(0, this.width / 3 - 83 + 0, this.height / 6 + 96, 100, 20, this.yesText));
        this.buttons.add(new ButtonWidget(2, this.width / 3 - 83 + 105, this.height / 6 + 96, 100, 20, this.copy));
        this.buttons.add(new ButtonWidget(1, this.width / 3 - 83 + 210, this.height / 6 + 96, 100, 20, this.noText));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 2) {
            this.copyToClipboard();
            super.buttonClicked((ButtonWidget)this.buttons.get(1));
        } else {
            super.buttonClicked(var1);
        }
    }

    public abstract void copyToClipboard();

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.warning, this.width / 2, 110, 16764108);
    }
}

