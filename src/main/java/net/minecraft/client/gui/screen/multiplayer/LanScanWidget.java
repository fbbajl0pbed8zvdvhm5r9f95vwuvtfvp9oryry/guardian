package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanScanWidget implements EntryListWidget.Entry {
    private final Minecraft minecraft = Minecraft.getInstance();

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
        int p = k + m / 2 - this.minecraft.textRenderer.fontHeight / 2;
        this.minecraft
            .textRenderer
            .draw(
                I18n.translate("lanServer.scanning"),
                this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(I18n.translate("lanServer.scanning")) / 2,
                p,
                16777215
            );
        String string;
        switch ((int)(Minecraft.getTime() / 300L % 4L)) {
            case 0:
            default:
                string = "O o o";
                break;
            case 1:
            case 3:
                string = "o O o";
                break;
            case 2:
                string = "o o O";
        }

        this.minecraft
            .textRenderer
            .draw(
                string, this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(string) / 2, p + this.minecraft.textRenderer.fontHeight, 8421504
            );
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k, float f) {
    }

    @Override
    public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
        return false;
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }
}

