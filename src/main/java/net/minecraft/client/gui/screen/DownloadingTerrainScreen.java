package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class DownloadingTerrainScreen extends Screen {
    private ClientLoopbackPlayNetworkHandler field_1682;
    private int ticks = 0;

    public DownloadingTerrainScreen(ClientLoopbackPlayNetworkHandler var1) {
        this.field_1682 = var1;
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
            this.field_1682.sendPacket(new KeepAliveS2CPacket());
        }

        if (this.field_1682 != null) {
            this.field_1682.method_1203();
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderDirtBackground(0);
        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("multiplayer.downloadingTerrain"), this.width / 2, this.height / 2 - 50, 16777215);
        super.render(var1, var2, var3);
    }
}

