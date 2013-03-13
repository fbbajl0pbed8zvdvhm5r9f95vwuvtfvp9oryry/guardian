package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class class_1484 extends Screen {
    private String field_5765;
    private String field_5766;
    private Object[] field_5767;
    private List field_5768;
    private final Screen field_5769;

    public class_1484(Screen var1, String var2, String var3, Object... var4) {
        Language var5 = Language.getInstance();
        this.field_5769 = var1;
        this.field_5765 = var5.translate(var2);
        this.field_5766 = var3;
        this.field_5767 = var4;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.back")));
        if (this.field_5767 != null) {
            this.field_5768 = this.textRenderer.wrapLines(var1.translate(this.field_5766, this.field_5767), this.width - 50);
        } else {
            this.field_5768 = this.textRenderer.wrapLines(var1.translate(this.field_5766), this.width - 50);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.mc.openScreen(this.field_5769);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.field_5765, this.width / 2, this.height / 2 - 50, 11184810);
        int var4 = this.height / 2 - 30;
        if (this.field_5768 != null) {
            for (String var6 : this.field_5768) {
                this.drawCenteredString(this.textRenderer, var6, this.width / 2, var4, 16777215);
                var4 += this.textRenderer.fontHeight;
            }
        }

        super.render(var1, var2, var3);
    }
}

