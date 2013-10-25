package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayNetworkHandler;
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
    protected void method_21924(char var1, int var2) {
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
    }

    @Override
    public void method_21936() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.networkHandler.sendPacket(new KeepAliveC2SPacket());
        }

        if (this.networkHandler != null) {
            this.networkHandler.tick();
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21937(0);
        this.method_21881(this.field_22540, I18n.translate("multiplayer.downloadingTerrain"), this.field_22535 / 2, this.field_22536 / 2 - 50, 16777215);
        super.method_21925(var1, var2, var3);
    }

    @Override
    public boolean method_21940() {
        return false;
    }
}

