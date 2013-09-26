package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.network.LanServerQueryManager__LanServer;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class MultiplayerScreen__ServerListWidget extends ListWidget {
    public MultiplayerScreen__ServerListWidget(MultiplayerScreen var1) {
        super(var1.minecraft, var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_34870526 = var1;
    }

    @Override
    protected int size() {
        return MultiplayerScreen.m_94895465(this.f_34870526).size() + MultiplayerScreen.m_46796723(this.f_34870526).size() + 1;
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        if (var1 < MultiplayerScreen.m_94895465(this.f_34870526).size() + MultiplayerScreen.m_46796723(this.f_34870526).size()) {
            int var5 = MultiplayerScreen.m_44795143(this.f_34870526);
            MultiplayerScreen.m_12236577(this.f_34870526, var1);
            ServerListEntry var6 = MultiplayerScreen.m_94895465(this.f_34870526).size() > var1 ? MultiplayerScreen.m_94895465(this.f_34870526).get(var1) : null;
            boolean var7 = MultiplayerScreen.m_44795143(this.f_34870526) >= 0
                && MultiplayerScreen.m_44795143(this.f_34870526) < this.size()
                && (var6 == null || var6.protocol == 80);
            boolean var8 = MultiplayerScreen.m_44795143(this.f_34870526) < MultiplayerScreen.m_94895465(this.f_34870526).size();
            MultiplayerScreen.m_14867424(this.f_34870526).active = var7;
            MultiplayerScreen.m_49808171(this.f_34870526).active = var8;
            MultiplayerScreen.m_58749863(this.f_34870526).active = var8;
            if (var2 && var7) {
                MultiplayerScreen.m_48509533(this.f_34870526, var1);
            } else if (var8 && Screen.isShiftDown() && var5 >= 0 && var5 < MultiplayerScreen.m_94895465(this.f_34870526).size()) {
                MultiplayerScreen.m_94895465(this.f_34870526).swap(var5, MultiplayerScreen.m_44795143(this.f_34870526));
            }
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == MultiplayerScreen.m_44795143(this.f_34870526);
    }

    @Override
    protected int getHeight() {
        return this.size() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_34870526.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        if (var1 < MultiplayerScreen.m_94895465(this.f_34870526).size()) {
            this.renderServerEntry(var1, var2, var3, var4, var5);
        } else if (var1 < MultiplayerScreen.m_94895465(this.f_34870526).size() + MultiplayerScreen.m_46796723(this.f_34870526).size()) {
            this.renderLanServerEntry(var1, var2, var3, var4, var5);
        } else {
            this.renderLanServerScanningEntry(var1, var2, var3, var4, var5);
        }
    }

    private void renderLanServerEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        LanServerQueryManager__LanServer var6 = (LanServerQueryManager__LanServer)MultiplayerScreen.m_46796723(this.f_34870526)
            .get(var1 - MultiplayerScreen.m_94895465(this.f_34870526).size());
        this.f_34870526.drawString(this.f_34870526.textRenderer, I18n.translate("lanServer.title"), var2 + 2, var3 + 1, 16777215);
        this.f_34870526.drawString(this.f_34870526.textRenderer, var6.getMotd(), var2 + 2, var3 + 12, 8421504);
        if (this.f_34870526.minecraft.options.hideServerAddress) {
            this.f_34870526.drawString(this.f_34870526.textRenderer, I18n.translate("selectServer.hiddenAddress"), var2 + 2, var3 + 12 + 11, 3158064);
        } else {
            this.f_34870526.drawString(this.f_34870526.textRenderer, var6.getPort(), var2 + 2, var3 + 12 + 11, 3158064);
        }
    }

    private void renderLanServerScanningEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        this.f_34870526.drawCenteredString(this.f_34870526.textRenderer, I18n.translate("lanServer.scanning"), this.width / 2, var3 + 1, 16777215);
        String var6;
        switch (MultiplayerScreen.m_80772263(this.f_34870526) / 3 % 4) {
            case 0:
            default:
                var6 = "O o o";
                break;
            case 1:
            case 3:
                var6 = "o O o";
                break;
            case 2:
                var6 = "o o O";
        }

        this.f_34870526.drawCenteredString(this.f_34870526.textRenderer, var6, this.width / 2, var3 + 12, 8421504);
    }

    private void renderServerEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerListEntry var6 = MultiplayerScreen.m_94895465(this.f_34870526).get(var1);
        synchronized (MultiplayerScreen.m_32788995()) {
            if (MultiplayerScreen.m_77841090() < 5 && !var6.loaded) {
                var6.loaded = true;
                var6.ping = -2L;
                var6.motd = "";
                var6.status = "";
                MultiplayerScreen.m_11076677();
                new MultiplayerScreen__ServerListWidget__15868918(this, "Server Pinger #" + MultiplayerScreen.m_54954151().incrementAndGet(), var6).start();
            }
        }

        boolean var7 = var6.protocol > 80;
        boolean var8 = var6.protocol < 80;
        boolean var9 = var7 || var8;
        this.f_34870526.drawString(this.f_34870526.textRenderer, var6.name, var2 + 2, var3 + 1, 16777215);
        this.f_34870526.drawString(this.f_34870526.textRenderer, var6.motd, var2 + 2, var3 + 12, 8421504);
        this.f_34870526
            .drawString(this.f_34870526.textRenderer, var6.status, var2 + 215 - this.f_34870526.textRenderer.getWidth(var6.status), var3 + 12, 8421504);
        if (var9) {
            String var10 = Formatting.DARK_RED + var6.version;
            this.f_34870526.drawString(this.f_34870526.textRenderer, var10, var2 + 200 - this.f_34870526.textRenderer.getWidth(var10), var3 + 1, 8421504);
        }

        if (!this.f_34870526.minecraft.options.hideServerAddress && !var6.hideAddress()) {
            this.f_34870526.drawString(this.f_34870526.textRenderer, var6.ip, var2 + 2, var3 + 12 + 11, 3158064);
        } else {
            this.f_34870526.drawString(this.f_34870526.textRenderer, I18n.translate("selectServer.hiddenAddress"), var2 + 2, var3 + 12 + 11, 3158064);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.f_34870526.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        byte var15 = 0;
        int var11 = 0;
        String var12 = "";
        if (var9) {
            var12 = var7 ? "Client out of date!" : "Server out of date!";
            var11 = 5;
        } else if (var6.loaded && var6.ping != -2L) {
            if (var6.ping < 0L) {
                var11 = 5;
            } else if (var6.ping < 150L) {
                var11 = 0;
            } else if (var6.ping < 300L) {
                var11 = 1;
            } else if (var6.ping < 600L) {
                var11 = 2;
            } else if (var6.ping < 1000L) {
                var11 = 3;
            } else {
                var11 = 4;
            }

            if (var6.ping < 0L) {
                var12 = "(no connection)";
            } else {
                var12 = var6.ping + "ms";
            }
        } else {
            var15 = 1;
            var11 = (int)(Minecraft.getTime() / 100L + var1 * 2 & 7L);
            if (var11 > 4) {
                var11 = 8 - var11;
            }

            var12 = "Polling..";
        }

        this.f_34870526.drawTexture(var2 + 205, var3, 0 + var15 * 10, 176 + var11 * 8, 10, 8);
        byte var13 = 4;
        if (this.mouseX >= var2 + 205 - var13 && this.mouseY >= var3 - var13 && this.mouseX <= var2 + 205 + 10 + var13 && this.mouseY <= var3 + 8 + var13) {
            MultiplayerScreen.m_95458958(this.f_34870526, var12);
        }
    }
}

