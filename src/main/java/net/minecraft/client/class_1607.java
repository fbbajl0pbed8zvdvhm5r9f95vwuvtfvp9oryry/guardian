package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.CommonI18n;

@Environment(EnvType.CLIENT)
public class class_1607 extends Screen {
    private final Screen field_6332;

    public class_1607(Screen var1) {
        this.field_6332 = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, "Back"));
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        String var4 = CommonI18n.translate("mco.client.outdated.title");
        String var5 = CommonI18n.translate("mco.client.outdated.msg");
        this.drawCenteredString(this.textRenderer, var4, this.width / 2, this.height / 2 - 50, 16711680);
        this.drawCenteredString(this.textRenderer, var5, this.width / 2, this.height / 2 - 30, 16777215);
        super.render(var1, var2, var3);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.client.setScreen(this.field_6332);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 28) {
            this.client.setScreen(this.field_6332);
        }
    }
}

