package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ConfirmChatLinkScreen extends ConfirmScreen {
    private final String warning;
    private final String copy;
    private final String link;
    private boolean drawWarning = true;

    public ConfirmChatLinkScreen(ConfirmationListener confirmationListener, String string, int i, boolean bl) {
        super(confirmationListener, I18n.translate(bl ? "chat.link.confirmTrusted" : "chat.link.confirm"), string, i);
        this.confirmText = I18n.translate(bl ? "chat.link.open" : "gui.yes");
        this.abortText = I18n.translate(bl ? "gui.cancel" : "gui.no");
        this.copy = I18n.translate("chat.copy");
        this.warning = I18n.translate("chat.link.warning");
        this.link = string;
    }

    @Override
    protected void init() {
        super.init();
        this.buttons.clear();
        this.children.clear();
        this.addButton(new ButtonWidget(0, this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.confirmText) {
            @Override
            public void click(double d, double e) {
                ConfirmChatLinkScreen.this.listener.confirmResult(true, ConfirmChatLinkScreen.this.id);
            }
        });
        this.addButton(new ButtonWidget(2, this.width / 2 - 50, this.height / 6 + 96, 100, 20, this.copy) {
            @Override
            public void click(double d, double e) {
                ConfirmChatLinkScreen.this.copyToClipboard();
                ConfirmChatLinkScreen.this.listener.confirmResult(false, ConfirmChatLinkScreen.this.id);
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.abortText) {
            @Override
            public void click(double d, double e) {
                ConfirmChatLinkScreen.this.listener.confirmResult(false, ConfirmChatLinkScreen.this.id);
            }
        });
    }

    public void copyToClipboard() {
        this.minecraft.keyboardHandler.setClipboard(this.link);
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        if (this.drawWarning) {
            this.drawCenteredString(this.textRenderer, this.warning, this.width / 2, 110, 16764108);
        }
    }

    public void noWarning() {
        this.drawWarning = false;
    }
}

