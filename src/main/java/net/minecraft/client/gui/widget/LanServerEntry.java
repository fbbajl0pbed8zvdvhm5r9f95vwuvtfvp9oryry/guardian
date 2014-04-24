package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.LanServerQueryManager__LanServer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class LanServerEntry implements EntryListWidget__Entry {
    private final MultiplayerScreen multiplayerScreen;
    protected final Minecraft minecraft;
    protected final LanServerQueryManager__LanServer lanServerInfo;
    private long time = 0L;

    protected LanServerEntry(MultiplayerScreen var1, LanServerQueryManager__LanServer var2) {
        this.multiplayerScreen = var1;
        this.lanServerInfo = var2;
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        this.minecraft.textRenderer.draw(I18n.translate("lanServer.title"), var2 + 32 + 3, var3 + 1, 16777215);
        this.minecraft.textRenderer.draw(this.lanServerInfo.getMotd(), var2 + 32 + 3, var3 + 12, 8421504);
        if (this.minecraft.options.hideServerAddress) {
            this.minecraft.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        } else {
            this.minecraft.textRenderer.draw(this.lanServerInfo.getPort(), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        }
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.multiplayerScreen.moveToServer(var1);
        if (Minecraft.getTime() - this.time < 250L) {
            this.multiplayerScreen.connect();
        }

        this.time = Minecraft.getTime();
        return false;
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public LanServerQueryManager__LanServer getLanServerInfo() {
        return this.lanServerInfo;
    }
}

