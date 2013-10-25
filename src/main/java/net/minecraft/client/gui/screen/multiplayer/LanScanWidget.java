package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanScanWidget implements class_1803 {
    private final MinecraftClient client = MinecraftClient.getInstance();

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
        int var10 = var3 + var5 / 2 - this.client.textRenderer.fontHeight / 2;
        this.client
            .textRenderer
            .draw(
                I18n.translate("lanServer.scanning"),
                this.client.currentScreen.field_22535 / 2 - this.client.textRenderer.getStringWidth(I18n.translate("lanServer.scanning")) / 2,
                var10,
                16777215
            );
        String var11;
        switch ((int)(MinecraftClient.getTime() / 300L % 4L)) {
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

        this.client
            .textRenderer
            .draw(
                var11,
                this.client.currentScreen.field_22535 / 2 - this.client.textRenderer.getStringWidth(var11) / 2,
                var10 + this.client.textRenderer.fontHeight,
                8421504
            );
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

