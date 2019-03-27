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
public class C_01160569 extends EntryListWidget<C_01160569.C_41899503> {
    private static final Logger f_53282539 = LogManager.getLogger();
    private static final ThreadPoolExecutor f_68753843 = new ScheduledThreadPoolExecutor(
        5,
        new ThreadFactoryBuilder()
            .setNameFormat("Server Pinger #%d")
            .setDaemon(true)
            .setUncaughtExceptionHandler(new UncaughtExceptionLogger(f_53282539))
            .build()
    );
    private static final Identifier f_11855942 = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier f_95663739 = new Identifier("textures/gui/server_selection.png");
    private final MultiplayerScreen f_14455116;
    private final List<C_01160569.C_11290404> f_72175200 = Lists.newArrayList();
    private final C_01160569.C_41899503 f_89652585 = new C_01160569.C_02138593();
    private final List<C_01160569.C_27246215> f_08481643 = Lists.newArrayList();

    public C_01160569(MultiplayerScreen multiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.f_14455116 = multiplayerScreen;
    }

    private void m_26514124() {
        this.clear();
        this.f_72175200.forEach(this::add);
        this.add(this.f_89652585);
        this.f_08481643.forEach(this::add);
    }

    public void m_00450059(C_01160569.C_41899503 c_41899503) {
        super.setSelected(c_41899503);
        if (this.getSelected() instanceof C_01160569.C_11290404) {
            NarratorChatListener.INSTANCE
                .m_23498058(new TranslatableText("narrator.select", ((C_01160569.C_11290404)this.getSelected()).f_16177790.name).getString());
        }
    }

    @Override
    protected void m_64376010(int i) {
        int j = this.getChildren().indexOf(this.getSelected());
        int k = MathHelper.clamp(j + i, 0, this.size() - 1);
        C_01160569.C_41899503 c_41899503 = this.getChildren().get(k);
        super.setSelected(c_41899503);
        if (c_41899503 instanceof C_01160569.C_02138593) {
            if (i <= 0 || k != this.size() - 1) {
                if (i >= 0 || k != 0) {
                    this.m_64376010(i);
                }
            }
        } else {
            this.m_20508200(c_41899503);
            this.f_14455116.m_80491012();
        }
    }

    public void m_83535410(ServerList serverList) {
        this.f_72175200.clear();

        for (int i = 0; i < serverList.size(); i++) {
            this.f_72175200.add(new C_01160569.C_11290404(this.f_14455116, serverList.get(i)));
        }

        this.m_26514124();
    }

    public void m_81156435(List<LanServerEntry> list) {
        this.f_08481643.clear();

        for (LanServerEntry lanServerEntry : list) {
            this.f_08481643.add(new C_01160569.C_27246215(this.f_14455116, lanServerEntry));
        }

        this.m_26514124();
    }

    @Override
    protected int m_16236042() {
        return super.m_16236042() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }

    @Override
    protected boolean m_11149223() {
        return this.f_14455116.m_47978329() == this;
    }

    @Environment(EnvType.CLIENT)
    public static class C_02138593 extends C_01160569.C_41899503 {
        private final Minecraft f_09928091 = Minecraft.getInstance();

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            int p = j + m / 2 - 9 / 2;
            this.f_09928091
                .textRenderer
                .draw(
                    I18n.translate("lanServer.scanning"),
                    this.f_09928091.screen.width / 2 - this.f_09928091.textRenderer.getWidth(I18n.translate("lanServer.scanning")) / 2,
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

            this.f_09928091.textRenderer.draw(string, this.f_09928091.screen.width / 2 - this.f_09928091.textRenderer.getWidth(string) / 2, p + 9, 8421504);
        }
    }

    @Environment(EnvType.CLIENT)
    public class C_11290404 extends C_01160569.C_41899503 {
        private final MultiplayerScreen f_67545985;
        private final Minecraft f_41940220;
        private final ServerListEntry f_16177790;
        private final Identifier f_88401633;
        private String f_87964326;
        private DynamicTexture f_91199071;
        private long f_95014073;

        protected C_11290404(MultiplayerScreen multiplayerScreen, ServerListEntry serverListEntry) {
            this.f_67545985 = multiplayerScreen;
            this.f_16177790 = serverListEntry;
            this.f_41940220 = Minecraft.getInstance();
            this.f_88401633 = new Identifier("servers/" + Hashing.sha1().hashUnencodedChars(serverListEntry.ip) + "/icon");
            this.f_91199071 = (DynamicTexture)this.f_41940220.getTextureManager().get(this.f_88401633);
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            if (!this.f_16177790.loaded) {
                this.f_16177790.loaded = true;
                this.f_16177790.ping = -2L;
                this.f_16177790.motd = "";
                this.f_16177790.status = "";
                C_01160569.f_68753843.submit(() -> {
                    try {
                        this.f_67545985.getServerListPinger().add(this.f_16177790);
                    } catch (UnknownHostException unknownHostException) {
                        this.f_16177790.ping = -1L;
                        this.f_16177790.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_resolve");
                    } catch (Exception exception) {
                        this.f_16177790.ping = -1L;
                        this.f_16177790.motd = Formatting.DARK_RED + I18n.translate("multiplayer.status.cannot_connect");
                    }
                });
            }

            boolean bl2 = this.f_16177790.protocol > SharedConstants.m_66841122().getProtocolVersion();
            boolean bl3 = this.f_16177790.protocol < SharedConstants.m_66841122().getProtocolVersion();
            boolean bl4 = bl2 || bl3;
            this.f_41940220.textRenderer.draw(this.f_16177790.name, k + 32 + 3, j + 1, 16777215);
            List<String> list = this.f_41940220.textRenderer.split(this.f_16177790.motd, l - 32 - 2);

            for (int p = 0; p < Math.min(list.size(), 2); p++) {
                this.f_41940220.textRenderer.draw(list.get(p), k + 32 + 3, j + 12 + 9 * p, 8421504);
            }

            String string = bl4 ? Formatting.DARK_RED + this.f_16177790.version : this.f_16177790.status;
            int q = this.f_41940220.textRenderer.getWidth(string);
            this.f_41940220.textRenderer.draw(string, k + l - q - 15 - 2, j + 1, 8421504);
            int r = 0;
            String string2 = null;
            int s;
            String string3;
            if (bl4) {
                s = 5;
                string3 = I18n.translate(bl2 ? "multiplayer.status.client_out_of_date" : "multiplayer.status.server_out_of_date");
                string2 = this.f_16177790.onlinePlayers;
            } else if (this.f_16177790.loaded && this.f_16177790.ping != -2L) {
                if (this.f_16177790.ping < 0L) {
                    s = 5;
                } else if (this.f_16177790.ping < 150L) {
                    s = 0;
                } else if (this.f_16177790.ping < 300L) {
                    s = 1;
                } else if (this.f_16177790.ping < 600L) {
                    s = 2;
                } else if (this.f_16177790.ping < 1000L) {
                    s = 3;
                } else {
                    s = 4;
                }

                if (this.f_16177790.ping < 0L) {
                    string3 = I18n.translate("multiplayer.status.no_connection");
                } else {
                    string3 = this.f_16177790.ping + "ms";
                    string2 = this.f_16177790.onlinePlayers;
                }
            } else {
                r = 1;
                s = (int)(Utils.getTimeMillis() / 100L + i * 2 & 7L);
                if (s > 4) {
                    s = 8 - s;
                }

                string3 = I18n.translate("multiplayer.status.pinging");
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_41940220.getTextureManager().bind(GuiElement.ICONS_LOCATION);
            GuiElement.drawTexture(k + l - 15, j, r * 10, 176 + s * 8, 10, 8, 256.0F, 256.0F);
            if (this.f_16177790.getIcon() != null && !this.f_16177790.getIcon().equals(this.f_87964326)) {
                this.f_87964326 = this.f_16177790.getIcon();
                this.m_29918367();
                this.f_67545985.getServerList().save();
            }

            if (this.f_91199071 != null) {
                this.m_58678899(k, j, this.f_88401633);
            } else {
                this.m_58678899(k, j, C_01160569.f_11855942);
            }

            int ab = n - k;
            int bb = o - j;
            if (ab >= l - 15 && ab <= l - 5 && bb >= 0 && bb <= 8) {
                this.f_67545985.setTooltip(string3);
            } else if (ab >= l - q - 15 - 2 && ab <= l - 15 - 2 && bb >= 0 && bb <= 8) {
                this.f_67545985.setTooltip(string2);
            }

            if (this.f_41940220.options.touchscreen || bl) {
                this.f_41940220.getTextureManager().bind(C_01160569.f_95663739);
                GuiElement.fill(k, j, k + 32, j + 32, -1601138544);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                int cb = n - k;
                int db = o - j;
                if (this.m_90007512()) {
                    if (cb < 32 && cb > 16) {
                        GuiElement.drawTexture(k, j, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(k, j, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (i > 0) {
                    if (cb < 16 && db < 16) {
                        GuiElement.drawTexture(k, j, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(k, j, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }

                if (i < this.f_67545985.getServerList().size() - 1) {
                    if (cb < 16 && db > 16) {
                        GuiElement.drawTexture(k, j, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
                    } else {
                        GuiElement.drawTexture(k, j, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
                    }
                }
            }
        }

        protected void m_58678899(int i, int j, Identifier identifier) {
            this.f_41940220.getTextureManager().bind(identifier);
            GlStateManager.enableBlend();
            GuiElement.drawTexture(i, j, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
            GlStateManager.disableBlend();
        }

        private boolean m_90007512() {
            return true;
        }

        private void m_29918367() {
            String string = this.f_16177790.getIcon();
            if (string == null) {
                this.f_41940220.getTextureManager().close(this.f_88401633);
                if (this.f_91199071 != null && this.f_91199071.getPixels() != null) {
                    this.f_91199071.getPixels().close();
                }

                this.f_91199071 = null;
            } else {
                try {
                    NativeImage nativeImage = NativeImage.decode(string);
                    Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                    if (this.f_91199071 == null) {
                        this.f_91199071 = new DynamicTexture(nativeImage);
                    } else {
                        this.f_91199071.setPixels(nativeImage);
                        this.f_91199071.upload();
                    }

                    this.f_41940220.getTextureManager().register(this.f_88401633, this.f_91199071);
                } catch (Throwable throwable) {
                    C_01160569.f_53282539.error("Invalid icon for server {} ({})", this.f_16177790.name, this.f_16177790.ip, throwable);
                    this.f_16177790.setIcon(null);
                }
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            double f = d - C_01160569.this.m_26712707();
            double g = e - C_01160569.this.m_07834828(C_01160569.this.getChildren().indexOf(this));
            if (f <= 32.0) {
                if (f < 32.0 && f > 16.0 && this.m_90007512()) {
                    this.f_67545985.m_73467345(this);
                    this.f_67545985.connect();
                    return true;
                }

                int j = this.f_67545985.serverList.getChildren().indexOf(this);
                if (f < 16.0 && g < 16.0 && j > 0) {
                    int k = Screen.isShiftDown() ? 0 : j - 1;
                    this.f_67545985.getServerList().swap(j, k);
                    if (this.f_67545985.serverList.getSelected() == this) {
                        this.f_67545985.m_73467345(this);
                    }

                    this.f_67545985.serverList.m_83535410(this.f_67545985.getServerList());
                    return true;
                }

                if (f < 16.0 && g > 16.0 && j < this.f_67545985.getServerList().size() - 1) {
                    ServerList serverList = this.f_67545985.getServerList();
                    int l = Screen.isShiftDown() ? serverList.size() - 1 : j + 1;
                    serverList.swap(j, l);
                    if (this.f_67545985.serverList.getSelected() == this) {
                        this.f_67545985.m_73467345(this);
                    }

                    this.f_67545985.serverList.m_83535410(serverList);
                    return true;
                }
            }

            this.f_67545985.m_73467345(this);
            if (Utils.getTimeMillis() - this.f_95014073 < 250L) {
                this.f_67545985.connect();
            }

            this.f_95014073 = Utils.getTimeMillis();
            return false;
        }

        public ServerListEntry m_03254766() {
            return this.f_16177790;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_27246215 extends C_01160569.C_41899503 {
        private final MultiplayerScreen f_94719183;
        protected final Minecraft f_01437983;
        protected final LanServerEntry f_81970790;
        private long f_25998092;

        protected C_27246215(MultiplayerScreen multiplayerScreen, LanServerEntry lanServerEntry) {
            this.f_94719183 = multiplayerScreen;
            this.f_81970790 = lanServerEntry;
            this.f_01437983 = Minecraft.getInstance();
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.f_01437983.textRenderer.draw(I18n.translate("lanServer.title"), k + 32 + 3, j + 1, 16777215);
            this.f_01437983.textRenderer.draw(this.f_81970790.getMotd(), k + 32 + 3, j + 12, 8421504);
            if (this.f_01437983.options.hideServerAddress) {
                this.f_01437983.textRenderer.draw(I18n.translate("selectServer.hiddenAddress"), k + 32 + 3, j + 12 + 11, 3158064);
            } else {
                this.f_01437983.textRenderer.draw(this.f_81970790.getAddress(), k + 32 + 3, j + 12 + 11, 3158064);
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            this.f_94719183.m_73467345(this);
            if (Utils.getTimeMillis() - this.f_25998092 < 250L) {
                this.f_94719183.connect();
            }

            this.f_25998092 = Utils.getTimeMillis();
            return false;
        }

        public LanServerEntry m_88081439() {
            return this.f_81970790;
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_41899503 extends EntryListWidget.Entry<C_01160569.C_41899503> {
    }
}

