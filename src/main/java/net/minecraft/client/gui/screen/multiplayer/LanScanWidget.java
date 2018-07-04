package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class LanScanWidget extends MultiplayerServerListWidget.C_41899503 {
    private final Minecraft minecraft = Minecraft.getInstance();

    @Override
    public void render(int i, int j, int k, int l, boolean bl, float f) {
        int m = this.getY() + j / 2 - this.minecraft.textRenderer.fontHeight / 2;
        this.minecraft
            .textRenderer
            .draw(
                I18n.translate("lanServer.scanning"),
                this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(I18n.translate("lanServer.scanning")) / 2,
                m,
                16777215
            );
        String string;
        switch ((int)(Utils.getTimeMillis() / 300L % 4L)) {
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
                string, this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(string) / 2, m + this.minecraft.textRenderer.fontHeight, 8421504
            );
    }
}

