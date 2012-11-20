package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private String title;
    private String reason;
    private Object[] reasonArgs;
    private List textLines;

    public DisconnectedScreen(String var1, String var2, Object... var3) {
        Language var4 = Language.getInstance();
        this.title = var4.translate(var1);
        this.reason = var2;
        this.reasonArgs = var3;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.toMenu")));
        if (this.reasonArgs != null) {
            this.textLines = this.textRenderer.split(var1.translate(this.reason, this.reasonArgs), this.width - 50);
        } else {
            this.textLines = this.textRenderer.split(var1.translate(this.reason), this.width - 50);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(new TitleScreen());
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, this.height / 2 - 50, 11184810);
        int var4 = this.height / 2 - 30;
        if (this.textLines != null) {
            for (String var6 : this.textLines) {
                this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 16777215);
                var4 += this.textRenderer.fontHeight;
            }
        }

        super.render(var1, var2, var3);
    }
}

