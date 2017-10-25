package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class FatalErrorScreen extends Screen {
    private final String title;
    private final String description;

    public FatalErrorScreen(String string, String string2) {
        this.title = string;
        this.description = string2;
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, 140, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                FatalErrorScreen.this.minecraft.openScreen(null);
            }
        });
    }

    @Override
    public void render(int i, int j, float f) {
        this.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 90, 16777215);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 110, 16777215);
        super.render(i, j, f);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

