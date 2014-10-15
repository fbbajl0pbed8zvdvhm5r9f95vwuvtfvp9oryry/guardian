package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ConfirmChatLinkScreen extends ConfirmScreen {
    private final String warning;
    private final String copy;
    private final String link;
    private boolean drawWarning = true;

    public ConfirmChatLinkScreen(IdentifiableBooleanConsumer var1, String var2, int var3, boolean var4) {
        super(var1, I18n.translate(var4 ? "chat.link.confirmTrusted" : "chat.link.confirm"), var2, var3);
        this.yesText = I18n.translate(var4 ? "chat.link.open" : "gui.yes");
        this.noText = I18n.translate(var4 ? "gui.cancel" : "gui.no");
        this.copy = I18n.translate("chat.copy");
        this.warning = I18n.translate("chat.link.warning");
        this.link = var2;
    }

    @Override
    public void init() {
        super.init();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.yesText));
        this.buttons.add(new ButtonWidget(2, this.width / 2 - 50, this.height / 6 + 96, 100, 20, this.copy));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.noText));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 2) {
            this.copyToClipboard();
        }

        this.consumer.confirmResult(var1.id == 0, this.identifier);
    }

    public void copyToClipboard() {
        setClipboard(this.link);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        if (this.drawWarning) {
            this.drawCenteredString(this.textRenderer, this.warning, this.width / 2, 110, 16764108);
        }
    }

    public void disableWarning() {
        this.drawWarning = false;
    }
}

