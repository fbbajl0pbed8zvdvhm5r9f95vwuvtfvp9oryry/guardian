package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class OutdatedVersionScreen extends Screen {
    private final Screen parent;

    public OutdatedVersionScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, "Back"));
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        String var4 = I18n.translate("mco.client.outdated.title");
        String var5 = I18n.translate("mco.client.outdated.msg");
        this.drawCenteredString(this.textRenderer, var4, this.width / 2, this.height / 2 - 50, 16711680);
        this.drawCenteredString(this.textRenderer, var5, this.width / 2, this.height / 2 - 30, 16777215);
        super.render(var1, var2, var3);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 28 || var2 == 156) {
            this.minecraft.openScreen(this.parent);
        }
    }
}

