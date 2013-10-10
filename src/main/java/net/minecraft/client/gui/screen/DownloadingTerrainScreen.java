package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;

@Environment(EnvType.CLIENT)
public class DownloadingTerrainScreen extends Screen {
    private ClientPlayNetworkHandler networkHandler;
    private int ticks;

    public DownloadingTerrainScreen(ClientPlayNetworkHandler var1) {
        this.networkHandler = var1;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.buttons.clear();
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.networkHandler.sendPacket(new KeepAliveC2SPacket());
        }

        if (this.networkHandler != null) {
            this.networkHandler.tick();
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.drawBackgroundTexture(0);
        this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingTerrain"), this.width / 2, this.height / 2 - 50, 16777215);
        super.render(var1, var2, var3);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}

