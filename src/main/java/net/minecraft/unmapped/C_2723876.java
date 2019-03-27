package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.network.LanServerEntry;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_2723876 extends EntryListWidget<C_2723876.C_6890414> {
    private static final Logger f_2632500 = LogManager.getLogger();
    private static final ThreadPoolExecutor f_5418024 = new ScheduledThreadPoolExecutor(
        5,
        new ThreadFactoryBuilder()
            .setNameFormat("Server Pinger #%d")
            .setDaemon(true)
            .setUncaughtExceptionHandler(new UncaughtExceptionLogger(f_2632500))
            .build()
    );
    private static final Identifier f_3811193 = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier f_6941516 = new Identifier("textures/gui/server_selection.png");
    private final MultiplayerScreen f_7700102;
    private final List<C_2723876.C_2487019> f_6182767 = Lists.newArrayList();
    private final C_2723876.C_6890414 f_6057218 = new C_2723876.C_1787236();
    private final List<C_2723876.C_3087773> f_4636855 = Lists.newArrayList();

    public C_2723876(MultiplayerScreen multiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.f_7700102 = multiplayerScreen;
    }

    private void m_3477920() {
        this.clear();
        this.f_6182767.forEach(this::add);
        this.add(this.f_6057218);
        this.f_4636855.forEach(this::add);
    }

    public void setSelected(C_2723876.C_6890414 c_6890414) {
        super.setSelected(c_6890414);
        if (this.getSelected() instanceof C_2723876.C_2487019) {
            NarratorChatListener.INSTANCE
                .m_5113231(new TranslatableText("narrator.select", ((C_2723876.C_2487019)this.getSelected()).f_8118176.name).getString());
        }
    }

    @Override
    protected void m_5530595(int i) {
        int j = this.children().indexOf(this.getSelected());
        int k = MathHelper.clamp(j + i, 0, this.size() - 1);
        C_2723876.C_6890414 c_6890414 = this.children().get(k);
        super.setSelected(c_6890414);
        if (c_6890414 instanceof C_2723876.C_1787236) {
            if (i <= 0 || k != this.size() - 1) {
                if (i >= 0 || k != 0) {
                    this.m_5530595(i);
                }
            }
        } else {
            this.m_6323419(c_6890414);
            this.f_7700102.m_8725601();
        }
    }

    public void m_2947999(ServerList serverList) {
        this.f_6182767.clear();

        for (int i = 0; i < serverList.size(); i++) {
            this.f_6182767.add(new C_2723876.C_2487019(this.f_7700102, serverList.get(i)));
        }

        this.m_3477920();
    }

    public void m_9890065(List<LanServerEntry> list) {
        this.f_4636855.clear();

        for (LanServerEntry lanServerEntry : list) {
            this.f_4636855.add(new C_2723876.C_3087773(this.f_7700102, lanServerEntry));
        }

        this.m_3477920();
    }

    @Override
    protected int m_2063474() {
        return super.m_2063474() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }

    @Override
    protected boolean m_8025042() {
        return this.f_7700102.getFocused() == this;
    }

    @Environment(EnvType.CLIENT)
    public static class C_1787236 extends C_2723876.C_6890414 {
        private final Minecraft f_7960139 = Minecraft.getInstance();

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            int p = j + m / 2 - 9 / 2;
            this.f_7960139
                .textRenderer
                .draw(
                    I18n.translate("lanServer.scanning"),
                    this.f_7960139.screen.width / 2 - this.f_7960139.textRenderer.getWidth(I18n.translate("lanServer.scanning")) / 2,
                    p,
                    16777215
                );
            String string;
            switch ((int)(Utils.getTimeMillis() / 300L % 4L)) {
                case 0:
                default:
                    string = "O o o";
                    break;
                case 1:
                case 3:
                    string = "o O o";
                    break;
                case 2:
                    string = "o o O";
            }

            this.f_7960139.textRenderer.draw(string, this.f_7960139.screen.width / 2 - this.f_7960139.textRenderer.getWidth(string) / 2, p + 9, 8421504);
        }
    }

    @Environment(EnvType.CLIENT)
    public class C_2487019 extends C_2723876.C_6890414 {
        private final MultiplayerScreen f_2552083;
        private final Minecraft f_0134611;
        private final ServerListEntry f_8118176;
        private final Identifier f_8004795;
        private String f_8395959;
        private DynamicTexture f_9246956;
        private long f_0225084;

        protected C_2487019(MultiplayerScreen multiplayerScreen, ServerListEntry serverListEntry) {
            this.f_2552083 = multiplayerScreen;
            this.f_8118176 = serverListEntry;
            this.f_0134611 = Minecraft.getInstance();
            this.f_8004795 = new Identifier("servers/" + Hashing.sha1().hashUnencodedChars(serverListEntry.ip) + "/icon");
            this.f_9246956 = (DynamicTexture)this.f_0134611.getTextureManager().get(this.f_8004795);
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            if (!this.f_8118176.loaded) {
                this.f_8118176.loaded = true;
                this.f_8118176.ping = -2L;
                this.f_8118176.motd = "";
                this.f_8118176.status = "";
                C_2723876.f_5418024.submit(() -> {
                    try {
                        this.f_2552083.getServerListPinger().add(this.f_8118176);
                    } catch (UnknownHostException unknownHostException) {
                        this.f_8118176.ping = -1L;
                        this.f_8118176.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_resolve");
                    } catch (Exception exception) {
                        this.f_8118176.ping = -1L;
                        this.f_8118176.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_connect");
                    }
                });
            }

            boolean bl2 = this.f_8118176.protocol > SharedConstants.m_0171173().getProtocolVersion();
            boolean bl3 = this.f_8118176.protocol < SharedConstants.m_0171173().getProtocolVersion();
            boolean bl4 = bl2 || bl3;
            this.f_0134611.textRenderer.draw(this.f_8118176.name, k + 32 + 3, j + 1, 16777215);
            List<String> list = this.f_0134611.textRenderer.split(this.f_8118176.motd, l - 32 - 2);

            for (int p = 0; p < Math.min(list.size(), 2); p++) {
                this.f_0134611.textRenderer.draw(list.get(p), k + 32 + 3, j + 12 + 9 * p, 8421504);
            }

            String string = bl4 ? Formatting.DARK_RED + this.f_8118176.version : this.f_8118176.status;
            int q = this.f_0134611.textRenderer.getWidth(string);
            this.f_0134611.textRenderer.draw(string, k + l - q - 15 - 2, j + 1, 8421504);
            int r = 0;
            String string2 = null;
            int s;
            String string3;
            if (bl4) {
                s = 5;
                string3 = I18n.translate(bl2 ? "multiplayer.status.client_out_of_date" : "multiplayer.status.server_out_of_date");
                string2 = this.f_8118176.onlinePlayers;
            } else if (this.f_8118176.loaded && this.f_8118176.ping != -2L) {
                if (this.f_8118176.ping < 0L) {
                    s = 5;
                } else if (this.f_8118176.ping < 150L) {
                    s = 0;
                } else if (this.f_8118176.ping < 300L) {
                    s = 1;
                } else if (this.f_8118176.ping < 600L) {
                    s = 2;
                } else if (this.f_8118176.ping < 1000L) {
                    s = 3;
                } else {
                    s = 4;
                }

                if (this.f_8118176.ping < 0L) {
                    string3 = I18n.translate("multiplayer.status.no_connection");
                } else {
                    string3 = this.f_8118176.ping + "ms";
                    string2 = this.f_8118176.onlinePlayers;
                }
            } else {
                r = 1;
                s = (int)(Utils.getTimeMillis() / 100L + i * 2 & 7L);
                if (s > 4) {
                    s = 8 - s;
                }

                string3 = I18n.translate("multiplayer.status.pinging");
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_0134611.getTextureManager().bind(GuiElement.GUI_ICONS_LOCATION);
            GuiElement.blit(k + l - 15, j, r * 10, 176 + s * 8, 10, 8, 256.0F, 256.0F);
            if (this.f_8118176.getIcon() != null && !this.f_8118176.getIcon().equals(this.f_8395959)) {
                this.f_8395959 = this.f_8118176.getIcon();
                this.m_0543195();
                this.f_2552083.getServerList().save();
            }

            if (this.f_9246956 != null) {
                this.m_1281588(k, j, this.f_8004795);
            } else {
                this.m_1281588(k, j, C_2723876.f_3811193);
            }

            int ab = n - k;
            int bb = o - j;
            if (ab >= l - 15 && ab <= l - 5 && bb >= 0 && bb <= 8) {
                this.f_2552083.setTooltip(string3);
            } else if (ab >= l - q - 15 - 2 && ab <= l - 15 - 2 && bb >= 0 && bb <= 8) {
                this.f_2552083.setTooltip(string2);
            }

            if (this.f_0134611.options.touchscreen || bl) {
                this.f_0134611.getTextureManager().bind(C_2723876.f_6941516);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                int cb = n - k;
                int db = o - j;
                if (this.m_3061506()) {
                    if (cb < 32 && cb > 16) {
                        GuiElement.blit(k, j, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.blit(k, j, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (i > 0) {
                    if (cb < 16 && db < 16) {
                        GuiElement.blit(k, j, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.blit(k, j, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (i < this.f_2552083.getServerList().size() - 1) {
                    if (cb < 16 && db > 16) {
                        GuiElement.blit(k, j, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.blit(k, j, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        protected void m_1281588(int i, int j, Identifier identifier) {
            this.f_0134611.getTextureManager().bind(identifier);
            GlStateManager.enableBlend();
            GuiElement.blit(i, j, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
            GlStateManager.disableBlend();
        }

        private boolean m_3061506() {
            return true;
        }

        private void m_0543195() {
            String string = this.f_8118176.getIcon();
            if (string == null) {
                this.f_0134611.getTextureManager().close(this.f_8004795);
                if (this.f_9246956 != null && this.f_9246956.getPixels() != null) {
                    this.f_9246956.getPixels().close();
                }

                this.f_9246956 = null;
            } else {
                try {
                    NativeImage nativeImage = NativeImage.decode(string);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    if (this.f_9246956 == null) {
                        this.f_9246956 = new DynamicTexture(nativeImage);
                    } else {
                        this.f_9246956.setPixels(nativeImage);
                        this.f_9246956.upload();
                    }

                    this.f_0134611.getTextureManager().register(this.f_8004795, this.f_9246956);
                } catch (Throwable throwable) {
                    C_2723876.f_2632500.error("Invalid icon for server {} ({})", this.f_8118176.name, this.f_8118176.ip, throwable);
                    this.f_8118176.setIcon(null);
                }
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            double f = d - C_2723876.this.m_6865243();
            double g = e - C_2723876.this.m_8041804(C_2723876.this.children().indexOf(this));
            if (f <= 32.0) {
                if (f < 32.0 && f > 16.0 && this.m_3061506()) {
                    this.f_2552083.m_3316350(this);
                    this.f_2552083.connect();
                    return true;
                }

                int j = this.f_2552083.serverList.children().indexOf(this);
                if (f < 16.0 && g < 16.0 && j > 0) {
                    int k = Screen.hasShiftDown() ? 0 : j - 1;
                    this.f_2552083.getServerList().swap(j, k);
                    if (this.f_2552083.serverList.getSelected() == this) {
                        this.f_2552083.m_3316350(this);
                    }

                    this.f_2552083.serverList.m_2947999(this.f_2552083.getServerList());
                    return true;
                }

                if (f < 16.0 && g > 16.0 && j < this.f_2552083.getServerList().size() - 1) {
                    ServerList serverList = this.f_2552083.getServerList();
                    int l = Screen.hasShiftDown() ? serverList.size() - 1 : j + 1;
                    serverList.swap(j, l);
                    if (this.f_2552083.serverList.getSelected() == this) {
                        this.f_2552083.m_3316350(this);
                    }

                    this.f_2552083.serverList.m_2947999(serverList);
                    return true;
                }
            }

            this.f_2552083.m_3316350(this);
            if (Utils.getTimeMillis() - this.f_0225084 < 250L) {
                this.f_2552083.connect();
            }

            this.f_0225084 = Utils.getTimeMillis();
            return false;
        }

        public ServerListEntry m_3064978() {
            return this.f_8118176;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_3087773 extends C_2723876.C_6890414 {
        private final MultiplayerScreen f_7115205;
        protected final Minecraft f_5280334;
        protected final LanServerEntry f_1357349;
        private long f_4372219;

        protected C_3087773(MultiplayerScreen multiplayerScreen, LanServerEntry lanServerEntry) {
            this.f_7115205 = multiplayerScreen;
            this.f_1357349 = lanServerEntry;
            this.f_5280334 = Minecraft.getInstance();
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.f_5280334.textRenderer.draw(I18n.translate("lanServer.title"), k + 32 + 3, j + 1, 16777215);
            this.f_5280334.textRenderer.draw(this.f_1357349.getMotd(), k + 32 + 3, j + 12, 8421504);
            if (this.f_5280334.options.hideServerAddress) {
                this.f_5280334.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), k + 32 + 3, j + 12 + 11, 3158064);
            } else {
                this.f_5280334.textRenderer.draw(this.f_1357349.getAddress(), k + 32 + 3, j + 12 + 11, 3158064);
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            this.f_7115205.m_3316350(this);
            if (Utils.getTimeMillis() - this.f_4372219 < 250L) {
                this.f_7115205.connect();
            }

            this.f_4372219 = Utils.getTimeMillis();
            return false;
        }

        public LanServerEntry m_9742900() {
            return this.f_1357349;
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_6890414 extends EntryListWidget.Entry<C_2723876.C_6890414> {
    }
}

