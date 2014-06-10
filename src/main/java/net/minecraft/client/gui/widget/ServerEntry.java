package net.minecraft.client.gui.widget;

import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.class_1826;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ServerEntry implements class_1803 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadPoolExecutor SERVER_PINGER_THREAD_POOL = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private final MultiplayerScreen parent;
    private final MinecraftClient client;
    private final ServerInfo serverInfo;
    private long time;
    private String iconUri;
    private NativeImageBackedTexture icon;
    private Identifier iconTextureId;

    protected ServerEntry(MultiplayerScreen var1, ServerInfo var2) {
        this.parent = var1;
        this.serverInfo = var2;
        this.client = MinecraftClient.getInstance();
        this.iconTextureId = new Identifier("servers/" + var2.address + "/icon");
        this.icon = (NativeImageBackedTexture)this.client.getTextureManager().getTexture(this.iconTextureId);
    }

    @Override
    public void method_6700(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
        if (!this.serverInfo.online) {
            this.serverInfo.online = true;
            this.serverInfo.ping = -2L;
            this.serverInfo.label = "";
            this.serverInfo.playerCountLabel = "";
            SERVER_PINGER_THREAD_POOL.submit(new class_1826(this));
        }

        boolean var10 = this.serverInfo.protocolVersion > 5;
        boolean var11 = this.serverInfo.protocolVersion < 5;
        boolean var12 = var10 || var11;
        this.client.textRenderer.draw(this.serverInfo.name, var2 + 32 + 3, var3 + 1, 16777215);
        List var13 = this.client.textRenderer.wrapLines(this.serverInfo.label, var4 - 32 - 2);

        for (int var14 = 0; var14 < Math.min(var13.size(), 2); var14++) {
            this.client.textRenderer.draw((String)var13.get(var14), var2 + 32 + 3, var3 + 12 + this.client.textRenderer.fontHeight * var14, 8421504);
        }

        String var22 = var12 ? Formatting.DARK_RED + this.serverInfo.version : this.serverInfo.playerCountLabel;
        int var15 = this.client.textRenderer.getStringWidth(var22);
        this.client.textRenderer.draw(var22, var2 + var4 - var15 - 15 - 2, var3 + 1, 8421504);
        byte var16 = 0;
        String var18 = null;
        int var17;
        String var19;
        if (var12) {
            var17 = 5;
            var19 = var10 ? "Client out of date!" : "Server out of date!";
            var18 = this.serverInfo.playerListSummary;
        } else if (this.serverInfo.online && this.serverInfo.ping != -2L) {
            if (this.serverInfo.ping < 0L) {
                var17 = 5;
            } else if (this.serverInfo.ping < 150L) {
                var17 = 0;
            } else if (this.serverInfo.ping < 300L) {
                var17 = 1;
            } else if (this.serverInfo.ping < 600L) {
                var17 = 2;
            } else if (this.serverInfo.ping < 1000L) {
                var17 = 3;
            } else {
                var17 = 4;
            }

            if (this.serverInfo.ping < 0L) {
                var19 = "(no connection)";
            } else {
                var19 = this.serverInfo.ping + "ms";
                var18 = this.serverInfo.playerListSummary;
            }
        } else {
            var16 = 1;
            var17 = (int)(MinecraftClient.getTime() / 100L + var1 * 2 & 7L);
            if (var17 > 4) {
                var17 = 8 - var17;
            }

            var19 = "Pinging...";
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
        DrawableHelper.drawTexture(var2 + var4 - 15, var3, var16 * 10, 176 + var17 * 8, 10, 8, 256.0F, 256.0F);
        if (this.serverInfo.getIcon() != null && !this.serverInfo.getIcon().equals(this.iconUri)) {
            this.iconUri = this.serverInfo.getIcon();
            this.checkServerIcon();
            this.parent.getServerList().saveFile();
        }

        if (this.icon != null) {
            this.client.getTextureManager().bindTexture(this.iconTextureId);
            DrawableHelper.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        }

        int var20 = var7 - var2;
        int var21 = var8 - var3;
        if (var20 >= var4 - 15 && var20 <= var4 - 5 && var21 >= 0 && var21 <= 8) {
            this.parent.setTooltip(var19);
        } else if (var20 >= var4 - var15 - 15 - 2 && var20 <= var4 - 15 - 2 && var21 >= 0 && var21 <= 8) {
            this.parent.setTooltip(var18);
        }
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
                    var1 = ImageIO.read(new ByteBufInputStream(var3));
                    Validate.validState(var1.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(var1.getHeight() == 64, "Must be 64 pixels high");
                    break label62;
                } catch (Exception var8) {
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
        this.parent.selectEntry(var1);
        if (MinecraftClient.getTime() - this.time < 250L) {
            this.parent.connect();
        }

        this.time = MinecraftClient.getTime();
        return false;
    }

    @Override
    public void method_6701(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public ServerInfo getServer() {
        return this.serverInfo;
    }
}

