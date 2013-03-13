package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class DisconnectedScreen extends Screen {
    private String name;
    private String field_1639;
    private Object[] field_1640;
    private List reasonFormatted;
    private final Screen parent;

    public DisconnectedScreen(Screen var1, String var2, String var3, Object... var4) {
        Language var5 = Language.getInstance();
        this.parent = var1;
        this.name = var5.translate(var2);
        this.field_1639 = var3;
        this.field_1640 = var4;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.toMenu")));
        if (this.field_1640 != null) {
            this.reasonFormatted = this.textRenderer.wrapLines(var1.translate(this.field_1639, this.field_1640), this.width - 50);
        } else {
            this.reasonFormatted = this.textRenderer.wrapLines(var1.translate(this.field_1639), this.width - 50);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.mc.openScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.name, this.width / 2, this.height / 2 - 50, 11184810);
        int var4 = this.height / 2 - 30;
        if (this.reasonFormatted != null) {
            for (String var6 : this.reasonFormatted) {
                this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 16777215);
                var4 += this.textRenderer.fontHeight;
            }
        }

        super.render(var1, var2, var3);
    }
}

