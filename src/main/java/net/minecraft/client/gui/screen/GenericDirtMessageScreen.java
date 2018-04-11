package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GenericDirtMessageScreen extends Screen {
    private final String message;

    public GenericDirtMessageScreen(String string) {
        this.message = string;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.drawCenteredString(this.textRenderer, this.message, this.width / 2, 70, 16777215);
        super.render(i, j, f);
    }
}

