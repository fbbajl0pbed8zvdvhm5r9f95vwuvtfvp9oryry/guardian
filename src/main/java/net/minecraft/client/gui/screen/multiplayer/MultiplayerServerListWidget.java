package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.WorldIcon;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.LoadingWidget;
import net.minecraft.client.input.KeyCodes;
import net.minecraft.client.network.LanServerInfo;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.text.Texts;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends AlwaysSelectedEntryListWidget<MultiplayerServerListWidget.Entry> {
    static final Identifier INCOMPATIBLE_TEXTURE = Identifier.ofVanilla("server_list/incompatible");
    static final Identifier UNREACHABLE_TEXTURE = Identifier.ofVanilla("server_list/unreachable");
    static final Identifier PING_1_TEXTURE = Identifier.ofVanilla("server_list/ping_1");
    static final Identifier PING_2_TEXTURE = Identifier.ofVanilla("server_list/ping_2");
    static final Identifier PING_3_TEXTURE = Identifier.ofVanilla("server_list/ping_3");
    static final Identifier PING_4_TEXTURE = Identifier.ofVanilla("server_list/ping_4");
    static final Identifier PING_5_TEXTURE = Identifier.ofVanilla("server_list/ping_5");
    static final Identifier PINGING_1_TEXTURE = Identifier.ofVanilla("server_list/pinging_1");
    static final Identifier PINGING_2_TEXTURE = Identifier.ofVanilla("server_list/pinging_2");
    static final Identifier PINGING_3_TEXTURE = Identifier.ofVanilla("server_list/pinging_3");
    static final Identifier PINGING_4_TEXTURE = Identifier.ofVanilla("server_list/pinging_4");
    static final Identifier PINGING_5_TEXTURE = Identifier.ofVanilla("server_list/pinging_5");
    static final Identifier JOIN_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("server_list/join_highlighted");
    static final Identifier JOIN_TEXTURE = Identifier.ofVanilla("server_list/join");
    static final Identifier MOVE_UP_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("server_list/move_up_highlighted");
    static final Identifier MOVE_UP_TEXTURE = Identifier.ofVanilla("server_list/move_up");
    static final Identifier MOVE_DOWN_HIGHLIGHTED_TEXTURE = Identifier.ofVanilla("server_list/move_down_highlighted");
    static final Identifier MOVE_DOWN_TEXTURE = Identifier.ofVanilla("server_list/move_down");
    static final Logger LOGGER = LogUtils.getLogger();
    static final ThreadPoolExecutor SERVER_PINGER_THREAD_POOL = new ScheduledThreadPoolExecutor(
        5,
        new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER)).build()
    );
    static final Text LAN_SCANNING_TEXT = Text.translatable("lanServer.scanning");
    static final Text CANNOT_RESOLVE_TEXT = Text.translatable("multiplayer.status.cannot_resolve").withColor(Colors.RED);
    static final Text CANNOT_CONNECT_TEXT = Text.translatable("multiplayer.status.cannot_connect").withColor(Colors.RED);
    static final Text INCOMPATIBLE_TEXT = Text.translatable("multiplayer.status.incompatible");
    static final Text NO_CONNECTION_TEXT = Text.translatable("multiplayer.status.no_connection");
    static final Text PINGING_TEXT = Text.translatable("multiplayer.status.pinging");
    static final Text ONLINE_TEXT = Text.translatable("multiplayer.status.online");
    private final MultiplayerScreen screen;
    private final List<MultiplayerServerListWidget.ServerEntry> servers = Lists.newArrayList();
    private final MultiplayerServerListWidget.Entry scanningEntry = new MultiplayerServerListWidget.ScanningEntry();
    private final List<MultiplayerServerListWidget.LanServerEntry> lanServers = Lists.newArrayList();

    public MultiplayerServerListWidget(MultiplayerScreen screen, MinecraftClient client, int width, int height, int top, int bottom) {
        super(client, width, height, top, bottom);
        this.screen = screen;
    }

    private void updateEntries() {
        MultiplayerServerListWidget.Entry entry = this.getSelectedOrNull();
        List<MultiplayerServerListWidget.Entry> list = new ArrayList<>(this.servers);
        list.add(this.scanningEntry);
        list.addAll(this.lanServers);
        this.replaceEntries(list);
        if (entry != null) {
            for (MultiplayerServerListWidget.Entry entry2 : list) {
                if (entry2.method_73436(entry)) {
                    this.setSelected(entry2);
                    break;
                }
            }
        }
    }

    public void setSelected(@Nullable MultiplayerServerListWidget.Entry entry) {
        super.setSelected(entry);
        this.screen.updateButtonActivationStates();
    }

    public void setServers(ServerList servers) {
        this.servers.clear();

        for (int i = 0; i < servers.size(); i++) {
            this.servers.add(new MultiplayerServerListWidget.ServerEntry(this.screen, servers.get(i)));
        }

        this.updateEntries();
    }

    public void setLanServers(List<LanServerInfo> lanServers) {
        int i = lanServers.size() - this.lanServers.size();
        this.lanServers.clear();

        for (LanServerInfo lanServerInfo : lanServers) {
            this.lanServers.add(new MultiplayerServerListWidget.LanServerEntry(this.screen, lanServerInfo));
        }

        this.updateEntries();

        for (int j = this.lanServers.size() - i; j < this.lanServers.size(); j++) {
            MultiplayerServerListWidget.LanServerEntry lanServerEntry = this.lanServers.get(j);
            int k = j - this.lanServers.size() + this.children().size();
            int l = this.getRowTop(k);
            int m = this.getRowBottom(k);
            if (m >= this.getY() && l <= this.getBottom()) {
                this.client.getNarratorManager().narrateSystemMessage(Text.translatable("multiplayer.lan.server_found", lanServerEntry.getMotdNarration()));
            }
        }
    }

    @Override
    public int getRowWidth() {
        return 305;
    }

    public void onRemoved() {
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry extends AlwaysSelectedEntryListWidget.Entry<MultiplayerServerListWidget.Entry> implements AutoCloseable {
        @Override
        public void close() {
        }

        abstract boolean method_73436(MultiplayerServerListWidget.Entry entry);

        public abstract void method_74043();
    }

    @Environment(EnvType.CLIENT)
    public static class LanServerEntry extends MultiplayerServerListWidget.Entry {
        private static final int field_32386 = 32;
        private static final Text TITLE_TEXT = Text.translatable("lanServer.title");
        private static final Text HIDDEN_ADDRESS_TEXT = Text.translatable("selectServer.hiddenAddress");
        private final MultiplayerScreen screen;
        protected final MinecraftClient client;
        protected final LanServerInfo server;

        protected LanServerEntry(MultiplayerScreen screen, LanServerInfo server) {
            this.screen = screen;
            this.server = server;
            this.client = MinecraftClient.getInstance();
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            context.drawTextWithShadow(this.client.textRenderer, TITLE_TEXT, this.getContentX() + 32 + 3, this.getContentY() + 1, Colors.WHITE);
            context.drawTextWithShadow(this.client.textRenderer, this.server.getMotd(), this.getContentX() + 32 + 3, this.getContentY() + 12, Colors.GRAY);
            if (this.client.options.hideServerAddress) {
                context.drawTextWithShadow(
                    this.client.textRenderer, HIDDEN_ADDRESS_TEXT, this.getContentX() + 32 + 3, this.getContentY() + 12 + 11, Colors.GRAY
                );
            } else {
                context.drawTextWithShadow(
                    this.client.textRenderer, this.server.getAddressPort(), this.getContentX() + 32 + 3, this.getContentY() + 12 + 11, Colors.GRAY
                );
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button, boolean doubleClick) {
            if (doubleClick) {
                this.method_74043();
            }

            return super.mouseClicked(mouseX, mouseY, button, doubleClick);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (KeyCodes.isToggle(keyCode)) {
                this.method_74043();
                return true;
            } else {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }

        @Override
        public void method_74043() {
            this.screen.connect(new ServerInfo(this.server.getMotd(), this.server.getAddressPort(), ServerInfo.ServerType.LAN));
        }

        @Override
        public Text getNarration() {
            return Text.translatable("narrator.select", this.getMotdNarration());
        }

        public Text getMotdNarration() {
            return Text.empty().append(TITLE_TEXT).append(ScreenTexts.SPACE).append(this.server.getMotd());
        }

        @Override
        boolean method_73436(MultiplayerServerListWidget.Entry entry) {
            return entry instanceof MultiplayerServerListWidget.LanServerEntry lanServerEntry && lanServerEntry.server == this.server;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ScanningEntry extends MultiplayerServerListWidget.Entry {
        private final MinecraftClient client = MinecraftClient.getInstance();
        private final LoadingWidget field_62477 = new LoadingWidget(this.client.textRenderer, MultiplayerServerListWidget.LAN_SCANNING_TEXT);

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            this.field_62477
                .setPosition(
                    this.getContentMiddleX() - this.client.textRenderer.getWidth(MultiplayerServerListWidget.LAN_SCANNING_TEXT) / 2, this.getContentY()
                );
            this.field_62477.render(context, mouseX, mouseY, deltaTicks);
        }

        @Override
        public Text getNarration() {
            return MultiplayerServerListWidget.LAN_SCANNING_TEXT;
        }

        @Override
        boolean method_73436(MultiplayerServerListWidget.Entry entry) {
            return entry instanceof MultiplayerServerListWidget.ScanningEntry;
        }

        @Override
        public void method_74043() {
        }
    }

    @Environment(EnvType.CLIENT)
    public class ServerEntry extends MultiplayerServerListWidget.Entry {
        private static final int field_32387 = 32;
        private static final int field_32388 = 32;
        private static final int field_47852 = 5;
        private static final int field_47853 = 10;
        private static final int field_47854 = 8;
        private final MultiplayerScreen screen;
        private final MinecraftClient client;
        private final ServerInfo server;
        private final WorldIcon icon;
        @Nullable
        private byte[] favicon;
        @Nullable
        private List<Text> playerListSummary;
        @Nullable
        private Identifier statusIconTexture;
        @Nullable
        private Text statusTooltipText;

        protected ServerEntry(final MultiplayerScreen screen, final ServerInfo server) {
            this.screen = screen;
            this.server = server;
            this.client = MinecraftClient.getInstance();
            this.icon = WorldIcon.forServer(this.client.getTextureManager(), server.address);
            this.update();
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            if (this.server.getStatus() == ServerInfo.Status.INITIAL) {
                this.server.setStatus(ServerInfo.Status.PINGING);
                this.server.label = ScreenTexts.EMPTY;
                this.server.playerCountLabel = ScreenTexts.EMPTY;
                MultiplayerServerListWidget.SERVER_PINGER_THREAD_POOL
                    .submit(
                        () -> {
                            try {
                                this.screen
                                    .getServerListPinger()
                                    .add(
                                        this.server,
                                        () -> this.client.execute(this::saveFile),
                                        () -> {
                                            this.server
                                                .setStatus(
                                                    this.server.protocolVersion == SharedConstants.getGameVersion().protocolVersion()
                                                        ? ServerInfo.Status.SUCCESSFUL
                                                        : ServerInfo.Status.INCOMPATIBLE
                                                );
                                            this.client.execute(this::update);
                                        }
                                    );
                            } catch (UnknownHostException unknownHostException) {
                                this.server.setStatus(ServerInfo.Status.UNREACHABLE);
                                this.server.label = MultiplayerServerListWidget.CANNOT_RESOLVE_TEXT;
                                this.client.execute(this::update);
                            } catch (Exception exception) {
                                this.server.setStatus(ServerInfo.Status.UNREACHABLE);
                                this.server.label = MultiplayerServerListWidget.CANNOT_CONNECT_TEXT;
                                this.client.execute(this::update);
                            }
                        }
                    );
            }

            context.drawTextWithShadow(this.client.textRenderer, this.server.name, this.getContentX() + 32 + 3, this.getContentY() + 1, Colors.WHITE);
            List<OrderedText> list = this.client.textRenderer.wrapLines(this.server.label, this.getContentWidth() - 32 - 2);

            for (int i = 0; i < Math.min(list.size(), 2); i++) {
                context.drawTextWithShadow(this.client.textRenderer, list.get(i), this.getContentX() + 32 + 3, this.getContentY() + 12 + 9 * i, -8355712);
            }

            this.draw(context, this.getContentX(), this.getContentY(), this.icon.getTextureId());
            int j = MultiplayerServerListWidget.this.children().indexOf(this);
            if (this.server.getStatus() == ServerInfo.Status.PINGING) {
                int k = (int)(Util.getMeasuringTimeMs() / 100L + j * 2 & 7L);
                if (k > 4) {
                    k = 8 - k;
                }
                this.statusIconTexture = switch (k) {
                    case 1 -> MultiplayerServerListWidget.PINGING_2_TEXTURE;
                    case 2 -> MultiplayerServerListWidget.PINGING_3_TEXTURE;
                    case 3 -> MultiplayerServerListWidget.PINGING_4_TEXTURE;
                    case 4 -> MultiplayerServerListWidget.PINGING_5_TEXTURE;
                    default -> MultiplayerServerListWidget.PINGING_1_TEXTURE;
                };
            }

            int l = this.getContentRightEnd() - 10 - 5;
            if (this.statusIconTexture != null) {
                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, this.statusIconTexture, l, this.getContentY(), 10, 8);
            }

            byte[] bs = this.server.getFavicon();
            if (!Arrays.equals(bs, this.favicon)) {
                if (this.uploadFavicon(bs)) {
                    this.favicon = bs;
                } else {
                    this.server.setFavicon(null);
                    this.saveFile();
                }
            }

            Text text = this.server.getStatus() == ServerInfo.Status.INCOMPATIBLE
                ? this.server.version.copy().formatted(Formatting.RED)
                : this.server.playerCountLabel;
            int m = this.client.textRenderer.getWidth(text);
            int n = l - m - 5;
            context.drawTextWithShadow(this.client.textRenderer, text, n, this.getContentY() + 1, Colors.GRAY);
            if (this.statusTooltipText != null && mouseX >= l && mouseX <= l + 10 && mouseY >= this.getContentY() && mouseY <= this.getContentY() + 8) {
                context.drawTooltip(this.statusTooltipText, mouseX, mouseY);
            } else if (this.playerListSummary != null && mouseX >= n && mouseX <= n + m && mouseY >= this.getContentY() && mouseY <= this.getContentY() - 1 + 9
                )
             {
                context.drawTooltip(Lists.transform(this.playerListSummary, Text::asOrderedText), mouseX, mouseY);
            }

            if (this.client.options.getTouchscreen().getValue() || hovered) {
                context.fill(this.getContentX(), this.getContentY(), this.getContentX() + 32, this.getContentY() + 32, -1601138544);
                int o = mouseX - this.getContentX();
                int p = mouseY - this.getContentY();
                if (this.canConnect()) {
                    if (o < 32 && o > 16) {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, MultiplayerServerListWidget.JOIN_HIGHLIGHTED_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                        );
                    } else {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, MultiplayerServerListWidget.JOIN_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                        );
                    }
                }

                if (j > 0) {
                    if (o < 16 && p < 16) {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED,
                            MultiplayerServerListWidget.MOVE_UP_HIGHLIGHTED_TEXTURE,
                            this.getContentX(),
                            this.getContentY(),
                            32,
                            32
                        );
                    } else {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, MultiplayerServerListWidget.MOVE_UP_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                        );
                    }
                }

                if (j < this.screen.getServerList().size() - 1) {
                    if (o < 16 && p > 16) {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED,
                            MultiplayerServerListWidget.MOVE_DOWN_HIGHLIGHTED_TEXTURE,
                            this.getContentX(),
                            this.getContentY(),
                            32,
                            32
                        );
                    } else {
                        context.drawGuiTexture(
                            RenderPipelines.GUI_TEXTURED, MultiplayerServerListWidget.MOVE_DOWN_TEXTURE, this.getContentX(), this.getContentY(), 32, 32
                        );
                    }
                }
            }
        }

        private void update() {
            this.playerListSummary = null;
            switch (this.server.getStatus()) {
                case INITIAL:
                case PINGING:
                    this.statusIconTexture = MultiplayerServerListWidget.PING_1_TEXTURE;
                    this.statusTooltipText = MultiplayerServerListWidget.PINGING_TEXT;
                    break;
                case INCOMPATIBLE:
                    this.statusIconTexture = MultiplayerServerListWidget.INCOMPATIBLE_TEXTURE;
                    this.statusTooltipText = MultiplayerServerListWidget.INCOMPATIBLE_TEXT;
                    this.playerListSummary = this.server.playerListSummary;
                    break;
                case UNREACHABLE:
                    this.statusIconTexture = MultiplayerServerListWidget.UNREACHABLE_TEXTURE;
                    this.statusTooltipText = MultiplayerServerListWidget.NO_CONNECTION_TEXT;
                    break;
                case SUCCESSFUL:
                    if (this.server.ping < 150L) {
                        this.statusIconTexture = MultiplayerServerListWidget.PING_5_TEXTURE;
                    } else if (this.server.ping < 300L) {
                        this.statusIconTexture = MultiplayerServerListWidget.PING_4_TEXTURE;
                    } else if (this.server.ping < 600L) {
                        this.statusIconTexture = MultiplayerServerListWidget.PING_3_TEXTURE;
                    } else if (this.server.ping < 1000L) {
                        this.statusIconTexture = MultiplayerServerListWidget.PING_2_TEXTURE;
                    } else {
                        this.statusIconTexture = MultiplayerServerListWidget.PING_1_TEXTURE;
                    }

                    this.statusTooltipText = Text.translatable("multiplayer.status.ping", this.server.ping);
                    this.playerListSummary = this.server.playerListSummary;
            }
        }

        public void saveFile() {
            this.screen.getServerList().saveFile();
        }

        protected void draw(DrawContext context, int x, int y, Identifier textureId) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, textureId, x, y, 0.0F, 0.0F, 32, 32, 32, 32);
        }

        private boolean canConnect() {
            return true;
        }

        private boolean uploadFavicon(@Nullable byte[] bytes) {
            if (bytes == null) {
                this.icon.destroy();
            } else {
                try {
                    this.icon.load(NativeImage.read(bytes));
                } catch (Throwable throwable) {
                    MultiplayerServerListWidget.LOGGER.error("Invalid icon for server {} ({})", this.server.name, this.server.address, throwable);
                    return false;
                }
            }

            return true;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (KeyCodes.isToggle(keyCode)) {
                this.method_74043();
                return true;
            }

            if (Screen.hasShiftDown()) {
                MultiplayerServerListWidget multiplayerServerListWidget = this.screen.serverListWidget;
                int i = multiplayerServerListWidget.children().indexOf(this);
                if (i == -1) {
                    return true;
                }

                if (keyCode == GLFW.GLFW_KEY_DOWN && i < this.screen.getServerList().size() - 1 || keyCode == GLFW.GLFW_KEY_UP && i > 0) {
                    this.swapEntries(i, keyCode == GLFW.GLFW_KEY_DOWN ? i + 1 : i - 1);
                    return true;
                }
            }

            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void method_74043() {
            this.screen.connect(this.server);
        }

        private void swapEntries(int i, int j) {
            this.screen.getServerList().swapEntries(i, j);
            this.screen.serverListWidget.swapEntriesOnPositions(i, j);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button, boolean doubleClick) {
            double d = mouseX - this.getX();
            double e = mouseY - this.getY();
            if (d <= 32.0) {
                if (d < 32.0 && d > 16.0 && this.canConnect()) {
                    this.method_74043();
                    return true;
                }

                int i = this.screen.serverListWidget.children().indexOf(this);
                if (d < 16.0 && e < 16.0 && i > 0) {
                    this.swapEntries(i, i - 1);
                    return true;
                }

                if (d < 16.0 && e > 16.0 && i < this.screen.getServerList().size() - 1) {
                    this.swapEntries(i, i + 1);
                    return true;
                }
            }

            if (doubleClick) {
                this.method_74043();
            }

            return super.mouseClicked(mouseX, mouseY, button, doubleClick);
        }

        public ServerInfo getServer() {
            return this.server;
        }

        @Override
        public Text getNarration() {
            MutableText mutableText = Text.empty();
            mutableText.append(Text.translatable("narrator.select", this.server.name));
            mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
            switch (this.server.getStatus()) {
                case PINGING:
                    mutableText.append(MultiplayerServerListWidget.PINGING_TEXT);
                    break;
                case INCOMPATIBLE:
                    mutableText.append(MultiplayerServerListWidget.INCOMPATIBLE_TEXT);
                    mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                    mutableText.append(Text.translatable("multiplayer.status.version.narration", this.server.version));
                    mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                    mutableText.append(Text.translatable("multiplayer.status.motd.narration", this.server.label));
                    break;
                case UNREACHABLE:
                    mutableText.append(MultiplayerServerListWidget.NO_CONNECTION_TEXT);
                    break;
                default:
                    mutableText.append(MultiplayerServerListWidget.ONLINE_TEXT);
                    mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                    mutableText.append(Text.translatable("multiplayer.status.ping.narration", this.server.ping));
                    mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                    mutableText.append(Text.translatable("multiplayer.status.motd.narration", this.server.label));
                    if (this.server.players != null) {
                        mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                        mutableText.append(
                            Text.translatable("multiplayer.status.player_count.narration", this.server.players.online(), this.server.players.max())
                        );
                        mutableText.append(ScreenTexts.SENTENCE_SEPARATOR);
                        mutableText.append(Texts.join(this.server.playerListSummary, Text.literal(", ")));
                    }
            }

            return mutableText;
        }

        @Override
        public void close() {
            this.icon.close();
        }

        @Override
        boolean method_73436(MultiplayerServerListWidget.Entry entry) {
            return entry instanceof MultiplayerServerListWidget.ServerEntry serverEntry && serverEntry.server == this.server;
        }
    }
}

