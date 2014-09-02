package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private String name;
    private Text reason;
    private List reasonFormatted;
    private final Screen parent;
    private int reasonHeight;

    public DisconnectedScreen(Screen var1, String var2, Text var3) {
        this.parent = var1;
        this.name = I18n.translate(var2);
        this.reason = var3;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.reasonFormatted = this.textRenderer.wrapLines(this.reason.asFormattedString(), this.width - 50);
        this.reasonHeight = this.reasonFormatted.size() * this.textRenderer.fontHeight;
        this.buttons
            .add(
                new ButtonWidget(0, this.width / 2 - 100, this.height / 2 + this.reasonHeight / 2 + this.textRenderer.fontHeight, I18n.translate("gui.toMenu"))
            );
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(
            this.textRenderer, this.name, this.width / 2, this.height / 2 - this.reasonHeight / 2 - this.textRenderer.fontHeight * 2, 11184810
        );
        int var4 = this.height / 2 - this.reasonHeight / 2;
        if (this.reasonFormatted != null) {
            for (String var6 : this.reasonFormatted) {
                this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 16777215);
                var4 += this.textRenderer.fontHeight;
            }
        }

        super.render(var1, var2, var3);
    }
}

