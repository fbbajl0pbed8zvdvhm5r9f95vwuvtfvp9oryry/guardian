package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class ConfirmChatLinkScreen extends ConfirmScreen {
    private final String warning;
    private final String copy;
    private final String link;
    private final boolean drawWarning;

    public ConfirmChatLinkScreen(ConfirmationListener confirmationListener, String string, int i, boolean bl) {
        super(confirmationListener, new TranslatableText(bl ? "chat.link.confirmTrusted" : "chat.link.confirm"), new LiteralText(string), i);
        this.confirmText = I18n.translate(bl ? "chat.link.open" : "gui.yes");
        this.abortText = I18n.translate(bl ? "gui.cancel" : "gui.no");
        this.copy = I18n.translate("chat.copy");
        this.warning = I18n.translate("chat.link.warning");
        this.drawWarning = !bl;
        this.link = string;
    }

    @Override
    protected void init() {
        super.init();
        this.buttons.clear();
        this.children.clear();
        this.addButton(
            new C_01559903(this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.confirmText, c_01559903 -> this.listener.confirmResult(true, this.id))
        );
        this.addButton(new C_01559903(this.width / 2 - 50, this.height / 6 + 96, 100, 20, this.copy, c_01559903 -> {
            this.copyToClipboard();
            this.listener.confirmResult(false, this.id);
        }));
        this.addButton(
            new C_01559903(this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.abortText, c_01559903 -> this.listener.confirmResult(false, this.id))
        );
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
}

