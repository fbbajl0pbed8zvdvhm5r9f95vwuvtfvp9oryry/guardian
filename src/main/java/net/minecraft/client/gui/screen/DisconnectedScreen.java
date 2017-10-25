package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private final String title;
    private final Text reason;
    private List<String> textLines;
    private final Screen parent;
    private int textHeight;

    public DisconnectedScreen(Screen screen, String string, Text text) {
        this.parent = screen;
        this.title = I18n.translate(string);
        this.reason = text;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        this.textLines = this.textRenderer.split(this.reason.getFormattedString(), this.width - 50);
        this.textHeight = this.textLines.size() * this.textRenderer.fontHeight;
        this.addButton(
            new ButtonWidget(
                0,
                this.width / 2 - 100,
                Math.min(this.height / 2 + this.textHeight / 2 + this.textRenderer.fontHeight, this.height - 30),
                I18n.translate("gui.toMenu")
            ) {
                @Override
                public void click(double d, double e) {
                    DisconnectedScreen.this.minecraft.openScreen(DisconnectedScreen.this.parent);
                }
            }
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(
            this.textRenderer, this.title, this.width / 2, this.height / 2 - this.textHeight / 2 - this.textRenderer.fontHeight * 2, 11184810
        );
        int k = this.height / 2 - this.textHeight / 2;
        if (this.textLines != null) {
            for (String string : this.textLines) {
                this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 16777215);
                k += this.textRenderer.fontHeight;
            }
        }

        super.render(i, j, f);
    }
}

