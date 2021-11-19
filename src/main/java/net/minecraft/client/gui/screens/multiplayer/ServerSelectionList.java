package net.minecraft.client.gui.screens.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.server.LanServer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerSelectionList extends ObjectSelectionList<Entry> {
    static final Logger LOGGER = LogManager.getLogger();
    static final ThreadPoolExecutor THREAD_POOL;
    static final ResourceLocation ICON_MISSING;
    static final ResourceLocation ICON_OVERLAY_LOCATION;
    static final Component SCANNING_LABEL;
    static final Component CANT_RESOLVE_TEXT;
    static final Component CANT_CONNECT_TEXT;
    static final Component INCOMPATIBLE_TOOLTIP;
    static final Component NO_CONNECTION_TOOLTIP;
    static final Component PINGING_TOOLTIP;
    private final JoinMultiplayerScreen screen;
    private final List<OnlineServerEntry> onlineServers = Lists.newArrayList();
    private final Entry lanHeader = new LANHeader();
    private final List<NetworkServerEntry> networkServers = Lists.newArrayList();

    public ServerSelectionList(JoinMultiplayerScreen joinMultiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.screen = joinMultiplayerScreen;
    }

    private void refreshEntries() {
        this.clearEntries();
        this.onlineServers.forEach((entry) -> {
            this.addEntry(entry);
        });
        this.addEntry(this.lanHeader);
        this.networkServers.forEach((entry) -> {
            this.addEntry(entry);
        });
    }

    public void setSelected(@Nullable Entry entry) {
        super.setSelected(entry);
        this.screen.onSelectedChange();
    }

    public boolean keyPressed(int i, int j, int k) {
        Entry entry = (Entry)this.getSelected();
        return entry != null && entry.keyPressed(i, j, k) || super.keyPressed(i, j, k);
    }

    protected void moveSelection(AbstractSelectionList.SelectionDirection selectionDirection) {
        this.moveSelection(selectionDirection, (entry) -> {
            return !(entry instanceof LANHeader);
        });
    }

    public void updateOnlineServers(ServerList serverList) {
        this.onlineServers.clear();

        for(int i = 0; i < serverList.size(); ++i) {
            this.onlineServers.add(new OnlineServerEntry(this.screen, serverList.get(i)));
        }

        this.refreshEntries();
    }

    public void updateNetworkServers(List<LanServer> list) {
        this.networkServers.clear();
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            LanServer lanServer = (LanServer)var2.next();
            this.networkServers.add(new NetworkServerEntry(this.screen, lanServer));
        }

        this.refreshEntries();
    }

    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 30;
    }

    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }

    protected boolean isFocused() {
        return this.screen.getFocused() == this;
    }

    static {
        THREAD_POOL = new ScheduledThreadPoolExecutor(5, (new ThreadFactoryBuilder()).setNameFormat("Server Pinger #%d").setDaemon(true).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER)).build());
        ICON_MISSING = new ResourceLocation("textures/misc/unknown_server.png");
        ICON_OVERLAY_LOCATION = new ResourceLocation("textures/gui/server_selection.png");
        SCANNING_LABEL = new TranslatableComponent("lanServer.scanning");
        CANT_RESOLVE_TEXT = (new TranslatableComponent("multiplayer.status.cannot_resolve")).withStyle(ChatFormatting.DARK_RED);
        CANT_CONNECT_TEXT = (new TranslatableComponent("multiplayer.status.cannot_connect")).withStyle(ChatFormatting.DARK_RED);
        INCOMPATIBLE_TOOLTIP = new TranslatableComponent("multiplayer.status.incompatible");
        NO_CONNECTION_TOOLTIP = new TranslatableComponent("multiplayer.status.no_connection");
        PINGING_TOOLTIP = new TranslatableComponent("multiplayer.status.pinging");
    }

    @Environment(EnvType.CLIENT)
    public static class LANHeader extends Entry {
        private final Minecraft minecraft = Minecraft.getInstance();

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            int var10000 = j + m / 2;
            Objects.requireNonNull(this.minecraft.font);
            int p = var10000 - 9 / 2;
            this.minecraft.font.draw(poseStack, ServerSelectionList.SCANNING_LABEL, (float)(this.minecraft.screen.width / 2 - this.minecraft.font.width((FormattedText)ServerSelectionList.SCANNING_LABEL) / 2), (float)p, 16777215);
            String string3;
            switch ((int)(Util.getMillis() / 300L % 4L)) {
                case 0:
                default:
                    string3 = "O o o";
                    break;
                case 1:
                case 3:
                    string3 = "o O o";
                    break;
                case 2:
                    string3 = "o o O";
            }

            Font var13 = this.minecraft.font;
            float var10003 = (float)(this.minecraft.screen.width / 2 - this.minecraft.font.width(string3) / 2);
            Objects.requireNonNull(this.minecraft.font);
            var13.draw(poseStack, string3, var10003, (float)(p + 9), 8421504);
        }

        public Component getNarration() {
            return TextComponent.EMPTY;
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry extends ObjectSelectionList.Entry<Entry> {
    }

    @Environment(EnvType.CLIENT)
    public class OnlineServerEntry extends Entry {
        private static final int ICON_WIDTH = 32;
        private static final int ICON_HEIGHT = 32;
        private static final int ICON_OVERLAY_X_MOVE_RIGHT = 0;
        private static final int ICON_OVERLAY_X_MOVE_LEFT = 32;
        private static final int ICON_OVERLAY_X_MOVE_DOWN = 64;
        private static final int ICON_OVERLAY_X_MOVE_UP = 96;
        private static final int ICON_OVERLAY_Y_UNSELECTED = 0;
        private static final int ICON_OVERLAY_Y_SELECTED = 32;
        private final JoinMultiplayerScreen screen;
        private final Minecraft minecraft;
        private final ServerData serverData;
        private final ResourceLocation iconLocation;
        @Nullable
        private String lastIconB64;
        @Nullable
        private DynamicTexture icon;
        private long lastClickTime;

        protected OnlineServerEntry(JoinMultiplayerScreen joinMultiplayerScreen, ServerData serverData) {
            this.screen = joinMultiplayerScreen;
            this.serverData = serverData;
            this.minecraft = Minecraft.getInstance();
            this.iconLocation = new ResourceLocation("servers/" + Hashing.sha1().hashUnencodedChars(serverData.ip) + "/icon");
            AbstractTexture abstractTexture = this.minecraft.getTextureManager().getTexture(this.iconLocation, MissingTextureAtlasSprite.getTexture());
            if (abstractTexture != MissingTextureAtlasSprite.getTexture() && abstractTexture instanceof DynamicTexture) {
                this.icon = (DynamicTexture)abstractTexture;
            }

        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            if (!this.serverData.pinged) {
                this.serverData.pinged = true;
                this.serverData.ping = -2L;
                this.serverData.motd = TextComponent.EMPTY;
                this.serverData.status = TextComponent.EMPTY;
                ServerSelectionList.THREAD_POOL.submit(() -> {
                    try {
                        this.screen.getPinger().pingServer(this.serverData, () -> {
                            this.minecraft.execute(this::updateServerList);
                        });
                    } catch (UnknownHostException var2) {
                        this.serverData.ping = -1L;
                        this.serverData.motd = ServerSelectionList.CANT_RESOLVE_TEXT;
                    } catch (Exception var3) {
                        this.serverData.ping = -1L;
                        this.serverData.motd = ServerSelectionList.CANT_CONNECT_TEXT;
                    }

                });
            }

            boolean bl2 = this.serverData.protocol != SharedConstants.getCurrentVersion().getProtocolVersion();
            this.minecraft.font.draw(poseStack, this.serverData.name, (float)(k + 32 + 3), (float)(j + 1), 16777215);
            List<FormattedCharSequence> list = this.minecraft.font.split(this.serverData.motd, l - 32 - 2);

            for(int p = 0; p < Math.min(list.size(), 2); ++p) {
                Font var10000 = this.minecraft.font;
                FormattedCharSequence var10002 = (FormattedCharSequence)list.get(p);
                float var10003 = (float)(k + 32 + 3);
                int var10004 = j + 12;
                Objects.requireNonNull(this.minecraft.font);
                var10000.draw(poseStack, var10002, var10003, (float)(var10004 + 9 * p), 8421504);
            }

            Component component = bl2 ? this.serverData.version.copy().withStyle(ChatFormatting.RED) : this.serverData.status;
            int q = this.minecraft.font.width((FormattedText)component);
            this.minecraft.font.draw(poseStack, (Component)component, (float)(k + l - q - 15 - 2), (float)(j + 1), 8421504);
            int r = 0;
            int y;
            List list5;
            Object component5;
            if (bl2) {
                y = 5;
                component5 = ServerSelectionList.INCOMPATIBLE_TOOLTIP;
                list5 = this.serverData.playerList;
            } else if (this.serverData.pinged && this.serverData.ping != -2L) {
                if (this.serverData.ping < 0L) {
                    y = 5;
                } else if (this.serverData.ping < 150L) {
                    y = 0;
                } else if (this.serverData.ping < 300L) {
                    y = 1;
                } else if (this.serverData.ping < 600L) {
                    y = 2;
                } else if (this.serverData.ping < 1000L) {
                    y = 3;
                } else {
                    y = 4;
                }

                if (this.serverData.ping < 0L) {
                    component5 = ServerSelectionList.NO_CONNECTION_TOOLTIP;
                    list5 = Collections.emptyList();
                } else {
                    component5 = new TranslatableComponent("multiplayer.status.ping", new Object[]{this.serverData.ping});
                    list5 = this.serverData.playerList;
                }
            } else {
                r = 1;
                y = (int)(Util.getMillis() / 100L + (long)(i * 2) & 7L);
                if (y > 4) {
                    y = 8 - y;
                }

                component5 = ServerSelectionList.PINGING_TOOLTIP;
                list5 = Collections.emptyList();
            }

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
            GuiComponent.blit(poseStack, k + l - 15, j, (float)(r * 10), (float)(176 + y * 8), 10, 8, 256, 256);
            String string = this.serverData.getIconB64();
            if (!Objects.equals(string, this.lastIconB64)) {
                if (this.uploadServerIcon(string)) {
                    this.lastIconB64 = string;
                } else {
                    this.serverData.setIconB64((String)null);
                    this.updateServerList();
                }
            }

            if (this.icon == null) {
                this.drawIcon(poseStack, k, j, ServerSelectionList.ICON_MISSING);
            } else {
                this.drawIcon(poseStack, k, j, this.iconLocation);
            }

            int ab = n - k;
            int bb = o - j;
            if (ab >= l - 15 && ab <= l - 5 && bb >= 0 && bb <= 8) {
                this.screen.setToolTip(Collections.singletonList(component5));
            } else if (ab >= l - q - 15 - 2 && ab <= l - 15 - 2 && bb >= 0 && bb <= 8) {
                this.screen.setToolTip(list5);
            }

            if (this.minecraft.options.touchscreen || bl) {
                RenderSystem.setShaderTexture(0, ServerSelectionList.ICON_OVERLAY_LOCATION);
                GuiComponent.fill(poseStack, k, j, k + 32, j + 32, -1601138544);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                int cb = n - k;
                int db = o - j;
                if (this.canJoin()) {
                    if (cb < 32 && cb > 16) {
                        GuiComponent.blit(poseStack, k, j, 0.0F, 32.0F, 32, 32, 256, 256);
                    } else {
                        GuiComponent.blit(poseStack, k, j, 0.0F, 0.0F, 32, 32, 256, 256);
                    }
                }

                if (i > 0) {
                    if (cb < 16 && db < 16) {
                        GuiComponent.blit(poseStack, k, j, 96.0F, 32.0F, 32, 32, 256, 256);
                    } else {
                        GuiComponent.blit(poseStack, k, j, 96.0F, 0.0F, 32, 32, 256, 256);
                    }
                }

                if (i < this.screen.getServers().size() - 1) {
                    if (cb < 16 && db > 16) {
                        GuiComponent.blit(poseStack, k, j, 64.0F, 32.0F, 32, 32, 256, 256);
                    } else {
                        GuiComponent.blit(poseStack, k, j, 64.0F, 0.0F, 32, 32, 256, 256);
                    }
                }
            }

        }

        public void updateServerList() {
            this.screen.getServers().save();
        }

        protected void drawIcon(PoseStack poseStack, int i, int j, ResourceLocation resourceLocation) {
            RenderSystem.setShaderTexture(0, resourceLocation);
            RenderSystem.enableBlend();
            GuiComponent.blit(poseStack, i, j, 0.0F, 0.0F, 32, 32, 32, 32);
            RenderSystem.disableBlend();
        }

        private boolean canJoin() {
            return true;
        }

        private boolean uploadServerIcon(@Nullable String string) {
            if (string == null) {
                this.minecraft.getTextureManager().release(this.iconLocation);
                if (this.icon != null && this.icon.getPixels() != null) {
                    this.icon.getPixels().close();
                }

                this.icon = null;
            } else {
                try {
                    NativeImage nativeImage = NativeImage.fromBase64(string);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    if (this.icon == null) {
                        this.icon = new DynamicTexture(nativeImage);
                    } else {
                        this.icon.setPixels(nativeImage);
                        this.icon.upload();
                    }

                    this.minecraft.getTextureManager().register((ResourceLocation)this.iconLocation, (AbstractTexture)this.icon);
                } catch (Throwable var3) {
                    ServerSelectionList.LOGGER.error((String)"Invalid icon for server {} ({})", (Object)this.serverData.name, this.serverData.ip, var3);
                    return false;
                }
            }

            return true;
        }

        public boolean keyPressed(int i, int j, int k) {
            if (Screen.hasShiftDown()) {
                ServerSelectionList serverSelectionList = this.screen.serverSelectionList;
                int l = serverSelectionList.children().indexOf(this);
                if (l == -1) {
                    return true;
                }

                if (i == 264 && l < this.screen.getServers().size() - 1 || i == 265 && l > 0) {
                    this.swap(l, i == 264 ? l + 1 : l - 1);
                    return true;
                }
            }

            return super.keyPressed(i, j, k);
        }

        private void swap(int i, int j) {
            this.screen.getServers().swap(i, j);
            this.screen.serverSelectionList.updateOnlineServers(this.screen.getServers());
            Entry entry = (Entry)this.screen.serverSelectionList.children().get(j);
            this.screen.serverSelectionList.setSelected(entry);
            ServerSelectionList.this.ensureVisible(entry);
        }

        public boolean mouseClicked(double d, double e, int i) {
            double f = d - (double)ServerSelectionList.this.getRowLeft();
            double g = e - (double)ServerSelectionList.this.getRowTop(ServerSelectionList.this.children().indexOf(this));
            if (f <= 32.0) {
                if (f < 32.0 && f > 16.0 && this.canJoin()) {
                    this.screen.setSelected(this);
                    this.screen.joinSelectedServer();
                    return true;
                }

                int j = this.screen.serverSelectionList.children().indexOf(this);
                if (f < 16.0 && g < 16.0 && j > 0) {
                    this.swap(j, j - 1);
                    return true;
                }

                if (f < 16.0 && g > 16.0 && j < this.screen.getServers().size() - 1) {
                    this.swap(j, j + 1);
                    return true;
                }
            }

            this.screen.setSelected(this);
            if (Util.getMillis() - this.lastClickTime < 250L) {
                this.screen.joinSelectedServer();
            }

            this.lastClickTime = Util.getMillis();
            return false;
        }

        public ServerData getServerData() {
            return this.serverData;
        }

        public Component getNarration() {
            return new TranslatableComponent("narrator.select", new Object[]{this.serverData.name});
        }
    }

    @Environment(EnvType.CLIENT)
    public static class NetworkServerEntry extends Entry {
        private static final int ICON_WIDTH = 32;
        private static final Component LAN_SERVER_HEADER = new TranslatableComponent("lanServer.title");
        private static final Component HIDDEN_ADDRESS_TEXT = new TranslatableComponent("selectServer.hiddenAddress");
        private final JoinMultiplayerScreen screen;
        protected final Minecraft minecraft;
        protected final LanServer serverData;
        private long lastClickTime;

        protected NetworkServerEntry(JoinMultiplayerScreen joinMultiplayerScreen, LanServer lanServer) {
            this.screen = joinMultiplayerScreen;
            this.serverData = lanServer;
            this.minecraft = Minecraft.getInstance();
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.minecraft.font.draw(poseStack, LAN_SERVER_HEADER, (float)(k + 32 + 3), (float)(j + 1), 16777215);
            this.minecraft.font.draw(poseStack, this.serverData.getMotd(), (float)(k + 32 + 3), (float)(j + 12), 8421504);
            if (this.minecraft.options.hideServerAddress) {
                this.minecraft.font.draw(poseStack, HIDDEN_ADDRESS_TEXT, (float)(k + 32 + 3), (float)(j + 12 + 11), 3158064);
            } else {
                this.minecraft.font.draw(poseStack, this.serverData.getAddress(), (float)(k + 32 + 3), (float)(j + 12 + 11), 3158064);
            }

        }

        public boolean mouseClicked(double d, double e, int i) {
            this.screen.setSelected(this);
            if (Util.getMillis() - this.lastClickTime < 250L) {
                this.screen.joinSelectedServer();
            }

            this.lastClickTime = Util.getMillis();
            return false;
        }

        public LanServer getServerData() {
            return this.serverData;
        }

        public Component getNarration() {
            return new TranslatableComponent("narrator.select", new Object[]{(new TextComponent("")).append(LAN_SERVER_HEADER).append(" ").append(this.serverData.getMotd())});
        }
    }
}

