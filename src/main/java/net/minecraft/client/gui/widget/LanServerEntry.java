package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.LanServerQueryManager;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanServerEntry implements EntryListWidget.Entry {
    private final MultiplayerScreen multiplayerScreen;
    protected final Minecraft minecraft;
    protected final LanServerQueryManager.LanServer lanServerInfo;
    private long time = 0L;

    protected LanServerEntry(MultiplayerScreen multiplayerScreen, LanServerQueryManager.LanServer lanServer) {
        this.multiplayerScreen = multiplayerScreen;
        this.lanServerInfo = lanServer;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl) {
        this.minecraft.textRenderer.draw(I18n.translate("lanServer.title"), j + 32 + 3, k + 1, 16777215);
        this.minecraft.textRenderer.draw(this.lanServerInfo.getMotd(), j + 32 + 3, k + 12, 8421504);
        if (this.minecraft.options.hideServerAddress) {
            this.minecraft.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), j + 32 + 3, k + 12 + 11, 3158064);
        } else {
            this.minecraft.textRenderer.draw(this.lanServerInfo.getPort(), j + 32 + 3, k + 12 + 11, 3158064);
        }
    }

    @Override
    public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
        this.multiplayerScreen.moveToServer(i);
        if (Minecraft.getTime() - this.time < 250L) {
            this.multiplayerScreen.connect();
        }

        this.time = Minecraft.getTime();
        return false;
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k) {
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }

    public LanServerQueryManager.LanServer getLanServerInfo() {
        return this.lanServerInfo;
    }
}

