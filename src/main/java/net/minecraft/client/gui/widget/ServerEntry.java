package net.minecraft.client.gui.widget;

import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.GlStateManager;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4747;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerEntry implements class_1803 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadPoolExecutor SERVER_PINGER_THREAD_POOL = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private static final Identifier UNKNOWN_TEXTURE = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier SORT_BUTTONS_TEXTURE = new Identifier("textures/gui/server_selection.png");
    private final MultiplayerScreen parent;
    private final MinecraftClient client;
    private final ServerInfo serverInfo;
    private final Identifier iconTextureId;
    private String iconUri;
    private NativeImageBackedTexture icon;
    private long time;

    protected ServerEntry(MultiplayerScreen var1, ServerInfo var2) {
        this.parent = var1;
        this.serverInfo = var2;
        this.client = MinecraftClient.getInstance();
        this.iconTextureId = new Identifier("servers/" + var2.address + "/icon");
        this.icon = (NativeImageBackedTexture)this.client.getTextureManager().getTexture(this.iconTextureId);
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        if (!this.serverInfo.online) {
            this.serverInfo.online = true;
            this.serverInfo.ping = -2L;
            this.serverInfo.label = "";
            this.serverInfo.playerCountLabel = "";
            SERVER_PINGER_THREAD_POOL.submit(new class_4747(this));
        }

        boolean var9 = this.serverInfo.protocolVersion > 47;
        boolean var10 = this.serverInfo.protocolVersion < 47;
        boolean var11 = var9 || var10;
        this.client.textRenderer.draw(this.serverInfo.name, var2 + 32 + 3, var3 + 1, 16777215);
        List var12 = this.client.textRenderer.wrapLines(this.serverInfo.label, var4 - 32 - 2);

        for (int var13 = 0; var13 < Math.min(var12.size(), 2); var13++) {
            this.client.textRenderer.draw((String)var12.get(var13), var2 + 32 + 3, var3 + 12 + this.client.textRenderer.fontHeight * var13, 8421504);
        }

        String var23 = var11 ? Formatting.DARK_RED + this.serverInfo.version : this.serverInfo.playerCountLabel;
        int var14 = this.client.textRenderer.getStringWidth(var23);
        this.client.textRenderer.draw(var23, var2 + var4 - var14 - 15 - 2, var3 + 1, 8421504);
        byte var15 = 0;
        String var17 = null;
        int var16;
        String var18;
        if (var11) {
            var16 = 5;
            var18 = var9 ? "Client out of date!" : "Server out of date!";
            var17 = this.serverInfo.playerListSummary;
        } else if (this.serverInfo.online && this.serverInfo.ping != -2L) {
            if (this.serverInfo.ping < 0L) {
                var16 = 5;
            } else if (this.serverInfo.ping < 150L) {
                var16 = 0;
            } else if (this.serverInfo.ping < 300L) {
                var16 = 1;
            } else if (this.serverInfo.ping < 600L) {
                var16 = 2;
            } else if (this.serverInfo.ping < 1000L) {
                var16 = 3;
            } else {
                var16 = 4;
            }

            if (this.serverInfo.ping < 0L) {
                var18 = "(no connection)";
            } else {
                var18 = this.serverInfo.ping + "ms";
                var17 = this.serverInfo.playerListSummary;
            }
        } else {
            var15 = 1;
            var16 = (int)(MinecraftClient.getTime() / 100L + var1 * 2 & 7L);
            if (var16 > 4) {
                var16 = 8 - var16;
            }

            var18 = "Pinging...";
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
        DrawableHelper.drawTexture(var2 + var4 - 15, var3, var15 * 10, 176 + var16 * 8, 10, 8, 256.0F, 256.0F);
        if (this.serverInfo.getIcon() != null && !this.serverInfo.getIcon().equals(this.iconUri)) {
            this.iconUri = this.serverInfo.getIcon();
            this.checkServerIcon();
            this.parent.getServerList().saveFile();
        }

        if (this.icon != null) {
            this.renderIcon(var2, var3, this.iconTextureId);
        } else {
            this.renderIcon(var2, var3, UNKNOWN_TEXTURE);
        }

        int var19 = var6 - var2;
        int var20 = var7 - var3;
        if (var19 >= var4 - 15 && var19 <= var4 - 5 && var20 >= 0 && var20 <= 8) {
            this.parent.setTooltip(var18);
        } else if (var19 >= var4 - var14 - 15 - 2 && var19 <= var4 - 15 - 2 && var20 >= 0 && var20 <= 8) {
            this.parent.setTooltip(var17);
        }

        if (this.client.options.touchscreen || var8) {
            this.client.getTextureManager().bindTexture(SORT_BUTTONS_TEXTURE);
            DrawableHelper.fill(var2, var3, var2 + 32, var3 + 32, -1601138544);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int var21 = var6 - var2;
            int var22 = var7 - var3;
            if (this.isVisible()) {
                if (var21 < 32 && var21 > 16) {
                    DrawableHelper.drawTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    DrawableHelper.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.parent.canSortUp(this, var1)) {
                if (var21 < 16 && var22 < 16) {
                    DrawableHelper.drawTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    DrawableHelper.drawTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.parent.canSortDown(this, var1)) {
                if (var21 < 16 && var22 > 16) {
                    DrawableHelper.drawTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    DrawableHelper.drawTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }
        }
    }

    protected void renderIcon(int var1, int var2, Identifier var3) {
        this.client.getTextureManager().bindTexture(var3);
        GlStateManager.enableBlend();
        DrawableHelper.drawTexture(var1, var2, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        GlStateManager.disableBlend();
    }

    private boolean isVisible() {
        return true;
    }

    private void checkServerIcon() {
        if (this.serverInfo.getIcon() == null) {
            this.client.getTextureManager().close(this.iconTextureId);
            this.icon = null;
        } else {
            ByteBuf var2 = Unpooled.copiedBuffer(this.serverInfo.getIcon(), Charsets.UTF_8);
            ByteBuf var3 = Base64.decode(var2);

            BufferedImage var1;
            label62: {
                try {
                    var1 = TextureUtil.create(new ByteBufInputStream(var3));
                    Validate.validState(var1.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(var1.getHeight() == 64, "Must be 64 pixels high");
                    break label62;
                } catch (Throwable var8) {
                    LOGGER.error("Invalid icon for server " + this.serverInfo.name + " (" + this.serverInfo.address + ")", var8);
                    this.serverInfo.setIcon(null);
                } finally {
                    var2.release();
                    var3.release();
                }

                return;
            }

            if (this.icon == null) {
                this.icon = new NativeImageBackedTexture(var1.getWidth(), var1.getHeight());
                this.client.getTextureManager().loadTexture(this.iconTextureId, this.icon);
            }

            var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), this.icon.getPixels(), 0, var1.getWidth());
            this.icon.upload();
        }
    }

    @Override
    public boolean method_6699(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var5 <= 32) {
            if (var5 < 32 && var5 > 16 && this.isVisible()) {
                this.parent.selectEntry(var1);
                this.parent.connect();
                return true;
            }

            if (var5 < 16 && var6 < 16 && this.parent.canSortUp(this, var1)) {
                this.parent.sortUp(this, var1, Screen.hasShiftDown());
                return true;
            }

            if (var5 < 16 && var6 > 16 && this.parent.canSortDown(this, var1)) {
                this.parent.sortDown(this, var1, Screen.hasShiftDown());
                return true;
            }
        }

        this.parent.selectEntry(var1);
        if (MinecraftClient.getTime() - this.time < 250L) {
            this.parent.connect();
        }

        this.time = MinecraftClient.getTime();
        return false;
    }

    @Override
    public void method_9473(int var1, int var2, int var3) {
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public ServerInfo getServer() {
        return this.serverInfo;
    }
}

