package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class LanServerEntry extends MultiplayerServerListWidget.C_41899503 {
    private final MultiplayerScreen multiplayerScreen;
    protected final Minecraft minecraft;
    protected final net.minecraft.client.network.LanServerEntry lanServerInfo;
    private long time;

    protected LanServerEntry(MultiplayerScreen multiplayerScreen, net.minecraft.client.network.LanServerEntry lanServerEntry) {
        this.multiplayerScreen = multiplayerScreen;
        this.lanServerInfo = lanServerEntry;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int i, int j, int k, int l, boolean bl, float f) {
        int m = this.getX();
        int n = this.getY();
        this.minecraft.textRenderer.draw(I18n.translate("lanServer.title"), m + 32 + 3, n + 1, 16777215);
        this.minecraft.textRenderer.draw(this.lanServerInfo.getMotd(), m + 32 + 3, n + 12, 8421504);
        if (this.minecraft.options.hideServerAddress) {
            this.minecraft.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), m + 32 + 3, n + 12 + 11, 3158064);
        } else {
            this.minecraft.textRenderer.draw(this.lanServerInfo.getAddress(), m + 32 + 3, n + 12 + 11, 3158064);
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.multiplayerScreen.moveToServer(this.getIndex());
        if (Utils.getTimeMillis() - this.time < 250L) {
            this.multiplayerScreen.connect();
        }

        this.time = Utils.getTimeMillis();
        return false;
    }

    public net.minecraft.client.network.LanServerEntry getLanServerInfo() {
        return this.lanServerInfo;
    }
}

