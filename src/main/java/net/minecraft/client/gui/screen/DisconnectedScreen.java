package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private final Text reason;
    private List<String> textLines;
    private final Screen parent;
    private int textHeight;

    public DisconnectedScreen(Screen screen, String string, Text text) {
        super(new TranslatableText(string));
        this.parent = screen;
        this.reason = text;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        this.textLines = this.font.split(this.reason.getFormattedString(), this.width - 50);
        this.textHeight = this.textLines.size() * 9;
        this.addButton(
            new C_0818095(
                this.width / 2 - 100,
                Math.min(this.height / 2 + this.textHeight / 2 + 9, this.height - 30),
                200,
                20,
                I18n.translate("gui.toMenu"),
                c_0818095 -> this.minecraft.openScreen(this.parent)
            )
        );
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, this.height / 2 - this.textHeight / 2 - 9 * 2, 11184810);
        int k = this.height / 2 - this.textHeight / 2;
        if (this.textLines != null) {
            for (String string : this.textLines) {
                this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
                k += 9;
            }
        }

        super.render(i, j, f);
    }
}

