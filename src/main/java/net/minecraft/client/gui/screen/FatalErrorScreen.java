package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class FatalErrorScreen extends Screen {
    private String title;
    private String description;

    public FatalErrorScreen(String var1, String var2) {
        this.title = var1;
        this.description = var2;
    }

    @Override
    public void init() {
        super.init();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, 140, I18n.translate("gui.cancel")));
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 90, 16777215);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 110, 16777215);
        super.render(var1, var2, var3);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        this.minecraft.openScreen(null);
    }
}

