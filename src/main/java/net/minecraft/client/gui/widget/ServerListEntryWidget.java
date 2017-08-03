package net.minecraft.client.gui.widget;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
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
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerListEntryWidget implements EntryListWidget.Entry {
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

    protected ServerListEntryWidget(MultiplayerScreen multiplayerScreen, ServerListEntry serverListEntry) {
        this.screen = multiplayerScreen;
        this.entry = serverListEntry;
        this.minecraft = Minecraft.getInstance();
        this.iconIdentifier = new Identifier("servers/" + serverListEntry.ip + "/icon");
        this.iconTexture = (DynamicTexture)this.minecraft.getTextureManager().get(this.iconIdentifier);
    }

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
        if (!this.entry.loaded) {
            this.entry.loaded = true;
            this.entry.ping = -2L;
            this.entry.motd = "";
            this.entry.status = "";
            EXECUTOR.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        ServerListEntryWidget.this.screen.getServerListPinger().add(ServerListEntryWidget.this.entry);
                    } catch (UnknownHostException unknownHostException) {
                        ServerListEntryWidget.this.entry.ping = -1L;
                        ServerListEntryWidget.this.entry.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_resolve");
                    } catch (Exception exception) {
                        ServerListEntryWidget.this.entry.ping = -1L;
                        ServerListEntryWidget.this.entry.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_connect");
                    }
                }
            });
        }

        boolean bl2 = this.entry.protocol > 338;
        boolean bl3 = this.entry.protocol < 338;
        boolean bl4 = bl2 || bl3;
        this.minecraft.textRenderer.draw(this.entry.name, j + 32 + 3, k + 1, 16777215);
        List<String> list = this.minecraft.textRenderer.split(this.entry.motd, l - 32 - 2);

        for (int p = 0; p < Math.min(list.size(), 2); p++) {
            this.minecraft.textRenderer.draw(list.get(p), j + 32 + 3, k + 12 + this.minecraft.textRenderer.fontHeight * p, 8421504);
        }

        String string = bl4 ? Formatting.DARK_RED + this.entry.version : this.entry.status;
        int q = this.minecraft.textRenderer.getWidth(string);
        this.minecraft.textRenderer.draw(string, j + l - q - 15 - 2, k + 1, 8421504);
        int r = 0;
        String string2 = null;
        int s;
        String string3;
        if (bl4) {
            s = 5;
            string3 = I18n.translate(bl2 ? "multiplayer.status.client_out_of_date" : "multiplayer.status.server_out_of_date");
            string2 = this.entry.onlinePlayers;
        } else if (this.entry.loaded && this.entry.ping != -2L) {
            if (this.entry.ping < 0L) {
                s = 5;
            } else if (this.entry.ping < 150L) {
                s = 0;
            } else if (this.entry.ping < 300L) {
                s = 1;
            } else if (this.entry.ping < 600L) {
                s = 2;
            } else if (this.entry.ping < 1000L) {
                s = 3;
            } else {
                s = 4;
            }

            if (this.entry.ping < 0L) {
                string3 = I18n.translate("multiplayer.status.no_connection");
            } else {
                string3 = this.entry.ping + "ms";
                string2 = this.entry.onlinePlayers;
            }
        } else {
            r = 1;
            s = (int)(Minecraft.getTime() / 100L + i * 2 & 7L);
            if (s > 4) {
                s = 8 - s;
            }

            string3 = I18n.translate("multiplayer.status.pinging");
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        GuiElement.drawTexture(j + l - 15, k, r * 10, 176 + s * 8, 10, 8, 256.0F, 256.0F);
        if (this.entry.getIcon() != null && !this.entry.getIcon().equals(this.icon)) {
            this.icon = this.entry.getIcon();
            this.loadServerIcon();
            this.screen.getServerList().save();
        }

        if (this.iconTexture != null) {
            this.drawIcon(j, k, this.iconIdentifier);
        } else {
            this.drawIcon(j, k, UNKNOWN_SERVER_LOCATION);
        }

        int ab = n - j;
        int bb = o - k;
        if (ab >= l - 15 && ab <= l - 5 && bb >= 0 && bb <= 8) {
            this.screen.setTooltip(string3);
        } else if (ab >= l - q - 15 - 2 && ab <= l - 15 - 2 && bb >= 0 && bb <= 8) {
            this.screen.setTooltip(string2);
        }

        if (this.minecraft.options.touchscreen || bl) {
            this.minecraft.getTextureManager().bind(SERVER_SELECTION_LOCATION);
            GuiElement.fill(j, k, j + 32, k + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int cb = n - j;
            int db = o - k;
            if (this.m_83024103()) {
                if (cb < 32 && cb > 16) {
                    GuiElement.drawTexture(j, k, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveUp(this, i)) {
                if (cb < 16 && db < 16) {
                    GuiElement.drawTexture(j, k, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(j, k, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveDown(this, i)) {
                if (cb < 16 && db > 16) {
                    GuiElement.drawTexture(j, k, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(j, k, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }
        }
    }

    protected void drawIcon(int i, int j, Identifier identifier) {
        this.minecraft.getTextureManager().bind(identifier);
        GlStateManager.enableBlend();
        GuiElement.drawTexture(i, j, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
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
            ByteBuf byteBuf = Unpooled.copiedBuffer(this.entry.getIcon(), StandardCharsets.UTF_8);
            ByteBuf byteBuf2 = null;

            BufferedImage bufferedImage;
            label80: {
                try {
                    byteBuf2 = Base64.decode(byteBuf);
                    bufferedImage = TextureUtil.readImage(new ByteBufInputStream(byteBuf2));
                    Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
                    break label80;
                } catch (Throwable throwable) {
                    LOGGER.error("Invalid icon for server {} ({})", this.entry.name, this.entry.ip, throwable);
                    this.entry.setIcon(null);
                } finally {
                    byteBuf.release();
                    if (byteBuf2 != null) {
                        byteBuf2.release();
                    }
                }

                return;
            }

            if (this.iconTexture == null) {
                this.iconTexture = new DynamicTexture(bufferedImage.getWidth(), bufferedImage.getHeight());
                this.minecraft.getTextureManager().register(this.iconIdentifier, this.iconTexture);
            }

            bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.iconTexture.getPixels(), 0, bufferedImage.getWidth());
            this.iconTexture.upload();
        }
    }

    @Override
    public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
        if (m <= 32) {
            if (m < 32 && m > 16 && this.m_83024103()) {
                this.screen.moveToServer(i);
                this.screen.connect();
                return true;
            }

            if (m < 16 && n < 16 && this.screen.canMoveUp(this, i)) {
                this.screen.moveUp(this, i, Screen.isShiftDown());
                return true;
            }

            if (m < 16 && n > 16 && this.screen.canMoveDown(this, i)) {
                this.screen.moveDown(this, i, Screen.isShiftDown());
                return true;
            }
        }

        this.screen.moveToServer(i);
        if (Minecraft.getTime() - this.lastMouseClickedTime < 250L) {
            this.screen.connect();
        }

        this.lastMouseClickedTime = Minecraft.getTime();
        return false;
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k, float f) {
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }

    public ServerListEntry fetchServer() {
        return this.entry;
    }
}

