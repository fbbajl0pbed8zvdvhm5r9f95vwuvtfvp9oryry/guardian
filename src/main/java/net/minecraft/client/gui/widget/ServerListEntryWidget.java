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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerListEntryWidget implements EntryListWidget__Entry {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadPoolExecutor EXECUTOR = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private static final Identifier UNKNOWN_SERVER_LOCATION = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier SERVER_SELECTION_LOCATION = new Identifier("textures/gui/server_selection.png");
    private final MultiplayerScreen screen;
    private final Minecraft minecraft;
    private final ServerListEntry entry;
    private final Identifier iconIdentifier;
    private String icon;
    private DynamicTexture iconTexture;
    private long lastMouseClickedTime;

    protected ServerListEntryWidget(MultiplayerScreen var1, ServerListEntry var2) {
        this.screen = var1;
        this.entry = var2;
        this.minecraft = Minecraft.getInstance();
        this.iconIdentifier = new Identifier("servers/" + var2.ip + "/icon");
        this.iconTexture = (DynamicTexture)this.minecraft.getTextureManager().get(this.iconIdentifier);
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
        if (!this.entry.loaded) {
            this.entry.loaded = true;
            this.entry.ping = -2L;
            this.entry.motd = "";
            this.entry.status = "";
            EXECUTOR.submit(new ServerListEntryWidget__23781818(this));
        }

        boolean var9 = this.entry.protocol > 33;
        boolean var10 = this.entry.protocol < 33;
        boolean var11 = var9 || var10;
        this.minecraft.textRenderer.draw(this.entry.name, var2 + 32 + 3, var3 + 1, 16777215);
        List var12 = this.minecraft.textRenderer.split(this.entry.motd, var4 - 32 - 2);

        for (int var13 = 0; var13 < Math.min(var12.size(), 2); var13++) {
            this.minecraft.textRenderer.draw((String)var12.get(var13), var2 + 32 + 3, var3 + 12 + this.minecraft.textRenderer.fontHeight * var13, 8421504);
        }

        String var23 = var11 ? Formatting.DARK_RED + this.entry.version : this.entry.status;
        int var14 = this.minecraft.textRenderer.getWidth(var23);
        this.minecraft.textRenderer.draw(var23, var2 + var4 - var14 - 15 - 2, var3 + 1, 8421504);
        byte var15 = 0;
        String var17 = null;
        int var16;
        String var18;
        if (var11) {
            var16 = 5;
            var18 = var9 ? "Client out of date!" : "Server out of date!";
            var17 = this.entry.onlinePlayers;
        } else if (this.entry.loaded && this.entry.ping != -2L) {
            if (this.entry.ping < 0L) {
                var16 = 5;
            } else if (this.entry.ping < 150L) {
                var16 = 0;
            } else if (this.entry.ping < 300L) {
                var16 = 1;
            } else if (this.entry.ping < 600L) {
                var16 = 2;
            } else if (this.entry.ping < 1000L) {
                var16 = 3;
            } else {
                var16 = 4;
            }

            if (this.entry.ping < 0L) {
                var18 = "(no connection)";
            } else {
                var18 = this.entry.ping + "ms";
                var17 = this.entry.onlinePlayers;
            }
        } else {
            var15 = 1;
            var16 = (int)(Minecraft.getTime() / 100L + var1 * 2 & 7L);
            if (var16 > 4) {
                var16 = 8 - var16;
            }

            var18 = "Pinging...";
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        GuiElement.drawTexture(var2 + var4 - 15, var3, var15 * 10, 176 + var16 * 8, 10, 8, 256.0F, 256.0F);
        if (this.entry.getIcon() != null && !this.entry.getIcon().equals(this.icon)) {
            this.icon = this.entry.getIcon();
            this.loadServerIcon();
            this.screen.getServerList().save();
        }

        if (this.iconTexture != null) {
            this.drawIcon(var2, var3, this.iconIdentifier);
        } else {
            this.drawIcon(var2, var3, UNKNOWN_SERVER_LOCATION);
        }

        int var19 = var6 - var2;
        int var20 = var7 - var3;
        if (var19 >= var4 - 15 && var19 <= var4 - 5 && var20 >= 0 && var20 <= 8) {
            this.screen.setTooltip(var18);
        } else if (var19 >= var4 - var14 - 15 - 2 && var19 <= var4 - 15 - 2 && var20 >= 0 && var20 <= 8) {
            this.screen.setTooltip(var17);
        }

        if (this.minecraft.options.touchscreen || var8) {
            this.minecraft.getTextureManager().bind(SERVER_SELECTION_LOCATION);
            GuiElement.fill(var2, var3, var2 + 32, var3 + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int var21 = var6 - var2;
            int var22 = var7 - var3;
            if (this.m_83024103()) {
                if (var21 < 32 && var21 > 16) {
                    GuiElement.drawTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveUp(this, var1)) {
                if (var21 < 16 && var22 < 16) {
                    GuiElement.drawTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveDown(this, var1)) {
                if (var21 < 16 && var22 > 16) {
                    GuiElement.drawTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }
        }
    }

    protected void drawIcon(int var1, int var2, Identifier var3) {
        this.minecraft.getTextureManager().bind(var3);
        GlStateManager.enableBlend();
        GuiElement.drawTexture(var1, var2, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        GlStateManager.disableBlend();
    }

    private boolean m_83024103() {
        return true;
    }

    private void loadServerIcon() {
        if (this.entry.getIcon() == null) {
            this.minecraft.getTextureManager().close(this.iconIdentifier);
            this.iconTexture = null;
        } else {
            ByteBuf var2 = Unpooled.copiedBuffer(this.entry.getIcon(), Charsets.UTF_8);
            ByteBuf var3 = Base64.decode(var2);

            BufferedImage var1;
            label62: {
                try {
                    var1 = TextureUtil.readImage(new ByteBufInputStream(var3));
                    Validate.validState(var1.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(var1.getHeight() == 64, "Must be 64 pixels high");
                    break label62;
                } catch (Exception var8) {
                    LOGGER.error("Invalid icon for server " + this.entry.name + " (" + this.entry.ip + ")", var8);
                    this.entry.setIcon(null);
                } finally {
                    var2.release();
                    var3.release();
                }

                return;
            }

            if (this.iconTexture == null) {
                this.iconTexture = new DynamicTexture(var1.getWidth(), var1.getHeight());
                this.minecraft.getTextureManager().register(this.iconIdentifier, this.iconTexture);
            }

            var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), this.iconTexture.getPixels(), 0, var1.getWidth());
            this.iconTexture.upload();
        }
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var5 <= 32) {
            if (var5 < 32 && var5 > 16 && this.m_83024103()) {
                this.screen.moveToServer(var1);
                this.screen.connect();
                return true;
            }

            if (var5 < 16 && var6 < 16 && this.screen.canMoveUp(this, var1)) {
                this.screen.moveUp(this, var1, Screen.isShiftDown());
                return true;
            }

            if (var5 < 16 && var6 > 16 && this.screen.canMoveDown(this, var1)) {
                this.screen.moveDown(this, var1, Screen.isShiftDown());
                return true;
            }
        }

        this.screen.moveToServer(var1);
        if (Minecraft.getTime() - this.lastMouseClickedTime < 250L) {
            this.screen.connect();
        }

        this.lastMouseClickedTime = Minecraft.getTime();
        return false;
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public ServerListEntry fetchServer() {
        return this.entry;
    }
}

