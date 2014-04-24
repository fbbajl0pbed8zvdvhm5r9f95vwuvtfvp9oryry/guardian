package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanScanWidget implements EntryListWidget__Entry {
    private final Minecraft minecraft = Minecraft.getInstance();

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        int var10 = var3 + var5 / 2 - this.minecraft.textRenderer.fontHeight / 2;
        this.minecraft
            .textRenderer
            .draw(
                I18n.translate("lanServer.scanning"),
                this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(I18n.translate("lanServer.scanning")) / 2,
                var10,
                16777215
            );
        String var11;
        switch ((int)(Minecraft.getTime() / 300L % 4L)) {
            case 0:
            default:
                var11 = "O o o";
                break;
            case 1:
            case 3:
                var11 = "o O o";
                break;
            case 2:
                var11 = "o o O";
        }

        this.minecraft
            .textRenderer
            .draw(
                var11,
                this.minecraft.screen.width / 2 - this.minecraft.textRenderer.getWidth(var11) / 2,
                var10 + this.minecraft.textRenderer.fontHeight,
                8421504
            );
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

