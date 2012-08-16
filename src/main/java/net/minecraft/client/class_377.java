package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.network.ServerEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_377 extends ListWidget {
    public class_377(MultiplayerScreen var1) {
        super(var1.mc, var1.width, var1.height, 32, var1.height - 64, 36);
        this.field_1200 = var1;
    }

    @Override
    protected int getEntryCount() {
        return MultiplayerScreen.method_999(this.field_1200).size() + MultiplayerScreen.method_1005(this.field_1200).size() + 1;
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        if (var1 < MultiplayerScreen.method_999(this.field_1200).size() + MultiplayerScreen.method_1005(this.field_1200).size()) {
            int var3 = MultiplayerScreen.method_1008(this.field_1200);
            MultiplayerScreen.method_1000(this.field_1200, var1);
            boolean var4 = MultiplayerScreen.method_1008(this.field_1200) >= 0 && MultiplayerScreen.method_1008(this.field_1200) < this.getEntryCount();
            boolean var5 = MultiplayerScreen.method_1008(this.field_1200) < MultiplayerScreen.method_999(this.field_1200).size();
            MultiplayerScreen.method_1009(this.field_1200).active = var4;
            MultiplayerScreen.method_1010(this.field_1200).active = var5;
            MultiplayerScreen.method_1011(this.field_1200).active = var5;
            if (var2 && var4) {
                MultiplayerScreen.method_1006(this.field_1200, var1);
            } else if (var5 && Screen.hasShiftDown() && var3 >= 0 && var3 < MultiplayerScreen.method_999(this.field_1200).size()) {
                MultiplayerScreen.method_999(this.field_1200).swapEntries(var3, MultiplayerScreen.method_1008(this.field_1200));
            }
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == MultiplayerScreen.method_1008(this.field_1200);
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 36;
    }

    @Override
    protected void renderBackground() {
        this.field_1200.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < MultiplayerScreen.method_999(this.field_1200).size()) {
            this.method_1020(var1, var2, var3, var4, var5);
        } else if (var1 < MultiplayerScreen.method_999(this.field_1200).size() + MultiplayerScreen.method_1005(this.field_1200).size()) {
            this.method_1018(var1, var2, var3, var4, var5);
        } else {
            this.method_1019(var1, var2, var3, var4, var5);
        }
    }

    private void method_1018(int var1, int var2, int var3, int var4, Tessellator var5) {
        ServerEntry var6 = (ServerEntry)MultiplayerScreen.method_1005(this.field_1200).get(var1 - MultiplayerScreen.method_999(this.field_1200).size());
        this.field_1200.drawWithShadow(this.field_1200.textRenderer, CommonI18n.translate("lanServer.title"), var2 + 2, var3 + 1, 16777215);
        this.field_1200.drawWithShadow(this.field_1200.textRenderer, var6.getName(), var2 + 2, var3 + 12, 8421504);
        if (this.field_1200.mc.options.hideServerAddress) {
            this.field_1200.drawWithShadow(this.field_1200.textRenderer, "(Hidden)", var2 + 2, var3 + 12 + 11, 3158064);
        } else {
            this.field_1200.drawWithShadow(this.field_1200.textRenderer, var6.getAddress(), var2 + 2, var3 + 12 + 11, 3158064);
        }
    }

    private void method_1019(int var1, int var2, int var3, int var4, Tessellator var5) {
        this.field_1200
            .drawCenteredString(this.field_1200.textRenderer, CommonI18n.translate("lanServer.scanning"), this.field_1200.width / 2, var3 + 1, 16777215);
        String var6;
        switch (MultiplayerScreen.method_1013(this.field_1200) / 3 % 4) {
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

        this.field_1200.drawCenteredString(this.field_1200.textRenderer, var6, this.field_1200.width / 2, var3 + 12, 8421504);
    }

    private void method_1020(int var1, int var2, int var3, int var4, Tessellator var5) {
        ServerInfo var6 = MultiplayerScreen.method_999(this.field_1200).get(var1);
        synchronized (MultiplayerScreen.method_1014()) {
            if (MultiplayerScreen.method_1015() < 5 && !var6.online) {
                var6.online = true;
                var6.ping = -2L;
                var6.label = "";
                var6.playerCountLabel = "";
                MultiplayerScreen.method_1016();
                new class_378(this, var6).start();
            }
        }

        this.field_1200.drawWithShadow(this.field_1200.textRenderer, var6.name, var2 + 2, var3 + 1, 16777215);
        this.field_1200.drawWithShadow(this.field_1200.textRenderer, var6.label, var2 + 2, var3 + 12, 8421504);
        this.field_1200
            .drawWithShadow(
                this.field_1200.textRenderer,
                var6.playerCountLabel,
                var2 + 215 - this.field_1200.textRenderer.getStringWidth(var6.playerCountLabel),
                var3 + 12,
                8421504
            );
        if (this.field_1200.mc.options.hideServerAddress) {
            this.field_1200.drawWithShadow(this.field_1200.textRenderer, "(Hidden)", var2 + 2, var3 + 12 + 11, 3158064);
        } else {
            this.field_1200.drawWithShadow(this.field_1200.textRenderer, var6.address, var2 + 2, var3 + 12 + 11, 3158064);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_1200.mc.textureManager.bindTexture(this.field_1200.mc.textureManager.getTextureFromPath("/gui/icons.png"));
        String var9 = "";
        byte var7;
        int var8;
        if (var6.online && var6.ping != -2L) {
            var7 = 0;
            boolean var12 = false;
            if (var6.ping < 0L) {
                var8 = 5;
            } else if (var6.ping < 150L) {
                var8 = 0;
            } else if (var6.ping < 300L) {
                var8 = 1;
            } else if (var6.ping < 600L) {
                var8 = 2;
            } else if (var6.ping < 1000L) {
                var8 = 3;
            } else {
                var8 = 4;
            }

            if (var6.ping < 0L) {
                var9 = "(no connection)";
            } else {
                var9 = var6.ping + "ms";
            }
        } else {
            var7 = 1;
            var8 = (int)(Minecraft.getTime() / 100L + var1 * 2 & 7L);
            if (var8 > 4) {
                var8 = 8 - var8;
            }

            var9 = "Polling..";
        }

        this.field_1200.drawTexture(var2 + 205, var3, 0 + var7 * 10, 176 + var8 * 8, 10, 8);
        byte var10 = 4;
        if (this.lastMouseX >= var2 + 205 - var10
            && this.lastMouseY >= var3 - var10
            && this.lastMouseX <= var2 + 205 + 10 + var10
            && this.lastMouseY <= var3 + 8 + var10) {
            MultiplayerScreen.method_1002(this.field_1200, var9);
        }
    }
}

