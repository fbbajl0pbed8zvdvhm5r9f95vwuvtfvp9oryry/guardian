package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.locale.Language;
import net.minecraft.network.packet.KeepAlivePacket;

@Environment(EnvType.CLIENT)
public class DownloadingTerrainScreen extends Screen {
    private ClientNetworkHandler networkHandler;
    private int ticks = 0;

    public DownloadingTerrainScreen(ClientNetworkHandler var1) {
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
            this.networkHandler.sendPacket(new KeepAlivePacket());
        }

        if (this.networkHandler != null) {
            this.networkHandler.tick();
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.drawBackgroundTexture(0);
        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("multiplayer.downloadingTerrain"), this.width / 2, this.height / 2 - 50, 16777215);
        super.render(var1, var2, var3);
    }
}

