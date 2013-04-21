package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class ConfirmChatLinkScreen extends ConfirmScreen {
    private String warning;
    private String copy;
    private String link;
    private boolean drawWarning = true;

    public ConfirmChatLinkScreen(Screen var1, String var2, int var3, boolean var4) {
        super(var1, Language.getInstance().translate(var4 ? "chat.link.confirmTrusted" : "chat.link.confirm"), var2, var3);
        Language var5 = Language.getInstance();
        this.confirmText = var5.translate(var4 ? "chat.link.open" : "gui.yes");
        this.abortText = var5.translate(var4 ? "gui.cancel" : "gui.no");
        this.copy = var5.translate("chat.copy");
        this.warning = var5.translate("chat.link.warning");
        this.link = var2;
    }

    @Override
    public void init() {
        this.buttons.add(new ButtonWidget(0, this.width / 3 - 83 + 0, this.height / 6 + 96, 100, 20, this.confirmText));
        this.buttons.add(new ButtonWidget(2, this.width / 3 - 83 + 105, this.height / 6 + 96, 100, 20, this.copy));
        this.buttons.add(new ButtonWidget(1, this.width / 3 - 83 + 210, this.height / 6 + 96, 100, 20, this.abortText));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 2) {
            this.copyToClipboard();
        }

        this.listener.confirmResult(var1.id == 0, this.id);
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

    public void noWarning() {
        this.drawWarning = false;
    }
}

