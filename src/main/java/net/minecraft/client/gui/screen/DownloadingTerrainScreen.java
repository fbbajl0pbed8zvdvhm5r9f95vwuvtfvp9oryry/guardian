package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;

@Environment(EnvType.CLIENT)
public class DownloadingTerrainScreen extends Screen {
    private final ClientPlayNetworkHandler networkHandler;
    private int ticks;

    public DownloadingTerrainScreen(ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.networkHandler = clientPlayNetworkHandler;
    }

    @Override
    protected void keyPressed(char c, int i) {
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
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingTerrain"), this.width / 2, this.height / 2 - 50, 16777215);
        super.render(i, j, f);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}

