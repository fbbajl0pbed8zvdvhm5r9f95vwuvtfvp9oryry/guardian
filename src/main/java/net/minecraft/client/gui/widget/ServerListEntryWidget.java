package net.minecraft.client.gui.widget;

import com.google.common.hash.Hashing;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.net.UnknownHostException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class ServerListEntryWidget extends MultiplayerServerListWidget.C_41899503 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ThreadPoolExecutor EXECUTOR = new ScheduledThreadPoolExecutor(
        5,
        new ThreadFactoryBuilder()
            .setNameFormat("Server Pinger #%d")
            .setDaemon(true)
            .setUncaughtExceptionHandler((thread, throwable) -> LOGGER.error(throwable))
            .build()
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
        this.iconIdentifier = new Identifier("servers/" + Hashing.sha1().hashUnencodedChars(serverListEntry.ip) + "/icon");
        this.iconTexture = (DynamicTexture)this.minecraft.getTextureManager().get(this.iconIdentifier);
    }

    @Override
    public void render(int i, int j, int k, int l, boolean bl, float f) {
        int m = this.getY();
        int n = this.getX();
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

        boolean bl2 = this.entry.protocol > 351;
        boolean bl3 = this.entry.protocol < 351;
        boolean bl4 = bl2 || bl3;
        this.minecraft.textRenderer.draw(this.entry.name, n + 32 + 3, m + 1, 16777215);
        List<String> list = this.minecraft.textRenderer.split(this.entry.motd, i - 32 - 2);

        for (int o = 0; o < Math.min(list.size(), 2); o++) {
            this.minecraft.textRenderer.draw(list.get(o), n + 32 + 3, m + 12 + this.minecraft.textRenderer.fontHeight * o, 8421504);
        }

        String string = bl4 ? Formatting.DARK_RED + this.entry.version : this.entry.status;
        int p = this.minecraft.textRenderer.getWidth(string);
        this.minecraft.textRenderer.draw(string, n + i - p - 15 - 2, m + 1, 8421504);
        int q = 0;
        String string2 = null;
        int r;
        String string3;
        if (bl4) {
            r = 5;
            string3 = I18n.translate(bl2 ? "multiplayer.status.client_out_of_date" : "multiplayer.status.server_out_of_date");
            string2 = this.entry.onlinePlayers;
        } else if (this.entry.loaded && this.entry.ping != -2L) {
            if (this.entry.ping < 0L) {
                r = 5;
            } else if (this.entry.ping < 150L) {
                r = 0;
            } else if (this.entry.ping < 300L) {
                r = 1;
            } else if (this.entry.ping < 600L) {
                r = 2;
            } else if (this.entry.ping < 1000L) {
                r = 3;
            } else {
                r = 4;
            }

            if (this.entry.ping < 0L) {
                string3 = I18n.translate("multiplayer.status.no_connection");
            } else {
                string3 = this.entry.ping + "ms";
                string2 = this.entry.onlinePlayers;
            }
        } else {
            q = 1;
            r = (int)(Minecraft.getTime() / 100L + this.getIndex() * 2 & 7L);
            if (r > 4) {
                r = 8 - r;
            }

            string3 = I18n.translate("multiplayer.status.pinging");
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        GuiElement.drawTexture(n + i - 15, m, q * 10, 176 + r * 8, 10, 8, 256.0F, 256.0F);
        if (this.entry.getIcon() != null && !this.entry.getIcon().equals(this.icon)) {
            this.icon = this.entry.getIcon();
            this.loadServerIcon();
            this.screen.getServerList().save();
        }

        if (this.iconTexture != null) {
            this.drawIcon(n, m, this.iconIdentifier);
        } else {
            this.drawIcon(n, m, UNKNOWN_SERVER_LOCATION);
        }

        int z = k - n;
        int ab = l - m;
        if (z >= i - 15 && z <= i - 5 && ab >= 0 && ab <= 8) {
            this.screen.setTooltip(string3);
        } else if (z >= i - p - 15 - 2 && z <= i - 15 - 2 && ab >= 0 && ab <= 8) {
            this.screen.setTooltip(string2);
        }

        if (this.minecraft.options.touchscreen || bl) {
            this.minecraft.getTextureManager().bind(SERVER_SELECTION_LOCATION);
            GuiElement.fill(n, m, n + 32, m + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int bb = k - n;
            int cb = l - m;
            if (this.m_83024103()) {
                if (bb < 32 && bb > 16) {
                    GuiElement.drawTexture(n, m, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(n, m, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveUp(this, this.getIndex())) {
                if (bb < 16 && cb < 16) {
                    GuiElement.drawTexture(n, m, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(n, m, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                }
            }

            if (this.screen.canMoveDown(this, this.getIndex())) {
                if (bb < 16 && cb > 16) {
                    GuiElement.drawTexture(n, m, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                } else {
                    GuiElement.drawTexture(n, m, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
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
            this.iconTexture.getPixels().close();
            this.iconTexture = null;
        } else {
            try (MemoryStack memoryStack = MemoryStack.stackPush()) {
                ByteBuffer byteBuffer = memoryStack.UTF8(this.entry.getIcon(), false);
                ByteBuffer byteBuffer2 = Base64.getDecoder().decode(byteBuffer);
                ByteBuffer byteBuffer3 = memoryStack.malloc(byteBuffer2.remaining());
                byteBuffer3.put(byteBuffer2);
                ((Buffer)byteBuffer3).rewind();
                NativeImage nativeImage = NativeImage.read(byteBuffer3);
                Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                if (this.iconTexture == null) {
                    this.iconTexture = new DynamicTexture(nativeImage);
                } else {
                    this.iconTexture.setPixels(nativeImage);
                    this.iconTexture.upload();
                }

                this.minecraft.getTextureManager().register(this.iconIdentifier, this.iconTexture);
            } catch (Throwable throwable) {
                LOGGER.error("Invalid icon for server {} ({})", this.entry.name, this.entry.ip, throwable);
                this.entry.setIcon(null);
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        double f = d - this.getX();
        double g = e - this.getY();
        if (f <= 32.0) {
            if (f < 32.0 && f > 16.0 && this.m_83024103()) {
                this.screen.moveToServer(this.getIndex());
                this.screen.connect();
                return true;
            }

            if (f < 16.0 && g < 16.0 && this.screen.canMoveUp(this, this.getIndex())) {
                this.screen.moveUp(this, this.getIndex(), Screen.isShiftDown());
                return true;
            }

            if (f < 16.0 && g > 16.0 && this.screen.canMoveDown(this, this.getIndex())) {
                this.screen.moveDown(this, this.getIndex(), Screen.isShiftDown());
                return true;
            }
        }

        this.screen.moveToServer(this.getIndex());
        if (Minecraft.getTime() - this.lastMouseClickedTime < 250L) {
            this.screen.connect();
        }

        this.lastMouseClickedTime = Minecraft.getTime();
        return false;
    }

    public ServerListEntry fetchServer() {
        return this.entry;
    }
}

