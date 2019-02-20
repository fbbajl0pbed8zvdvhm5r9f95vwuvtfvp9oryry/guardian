package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.AddServerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerEntry;
import net.minecraft.client.network.LanServerQueryManager;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MultiplayerServerListPinger pinger = new MultiplayerServerListPinger();
    private final Screen parent;
    private MultiplayerServerListWidget serverList;
    private ServerList servers;
    private ButtonWidget editButton;
    private ButtonWidget joinButton;
    private ButtonWidget deleteButton;
    private boolean deleteServerConfirmationDialogOpen;
    private boolean addServerDialogOpen;
    private boolean editServerDialogOpen;
    private boolean serverOpen;
    private String tooltip;
    private ServerListEntry newServer;
    private LanServerQueryManager.LanServerList lanServerList;
    private LanServerQueryManager.LanServerDetector lanServerDetector;
    private boolean initialized;

    public MultiplayerScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    public GuiEventListener getFocused() {
        return this.serverList;
    }

    @Override
    protected void init() {
        super.init();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        if (this.initialized) {
            this.serverList.setBounds(this.width, this.height, 32, this.height - 64);
        } else {
            this.initialized = true;
            this.servers = new ServerList(this.minecraft);
            this.servers.load();
            this.lanServerList = new LanServerQueryManager.LanServerList();

            try {
                this.lanServerDetector = new LanServerQueryManager.LanServerDetector(this.lanServerList);
                this.lanServerDetector.start();
            } catch (Exception exception) {
                LOGGER.warn("Unable to start LAN server detection: {}", exception.getMessage());
            }

            this.serverList = new MultiplayerServerListWidget(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
            this.serverList.setServers(this.servers);
        }

        this.addButtons();
    }

    public void addButtons() {
        this.editButton = this.addButton(
            new ButtonWidget(this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit")) {
                @Override
                public void click(double d, double e) {
                    EntryListWidget.Entry<?> entry = MultiplayerScreen.this.serverList.getCurrentServerIndex() < 0
                        ? null
                        : MultiplayerScreen.this.serverList.getChildren().get(MultiplayerScreen.this.serverList.getCurrentServerIndex());
                    MultiplayerScreen.this.editServerDialogOpen = true;
                    if (entry instanceof ServerListEntryWidget) {
                        ServerListEntry serverListEntry = ((ServerListEntryWidget)entry).fetchServer();
                        MultiplayerScreen.this.newServer = new ServerListEntry(serverListEntry.name, serverListEntry.ip, false);
                        MultiplayerScreen.this.newServer.set(serverListEntry);
                        MultiplayerScreen.this.minecraft.openScreen(new AddServerScreen(MultiplayerScreen.this, MultiplayerScreen.this.newServer));
                    }
                }
            }
        );
        this.deleteButton = this.addButton(
            new ButtonWidget(this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete")) {
                @Override
                public void click(double d, double e) {
                    EntryListWidget.Entry<?> entry = MultiplayerScreen.this.serverList.getCurrentServerIndex() < 0
                        ? null
                        : MultiplayerScreen.this.serverList.getChildren().get(MultiplayerScreen.this.serverList.getCurrentServerIndex());
                    if (entry instanceof ServerListEntryWidget) {
                        String string = ((ServerListEntryWidget)entry).fetchServer().name;
                        if (string != null) {
                            MultiplayerScreen.this.deleteServerConfirmationDialogOpen = true;
                            String string2 = I18n.translate("selectServer.deleteQuestion");
                            String string3 = I18n.translate("selectServer.deleteWarning", string);
                            String string4 = I18n.translate("selectServer.deleteButton");
                            String string5 = I18n.translate("gui.cancel");
                            ConfirmScreen confirmScreen = new ConfirmScreen(
                                MultiplayerScreen.this, string2, string3, string4, string5, MultiplayerScreen.this.serverList.getCurrentServerIndex()
                            );
                            MultiplayerScreen.this.minecraft.openScreen(confirmScreen);
                        }
                    }
                }
            }
        );
        this.joinButton = this.addButton(new ButtonWidget(this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select")) {
            @Override
            public void click(double d, double e) {
                MultiplayerScreen.this.connect();
            }
        });
        this.addButton(new ButtonWidget(this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("selectServer.direct")) {
            @Override
            public void click(double d, double e) {
                MultiplayerScreen.this.serverOpen = true;
                MultiplayerScreen.this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
                MultiplayerScreen.this.minecraft.openScreen(new DirectConnectScreen(MultiplayerScreen.this, MultiplayerScreen.this.newServer));
            }
        });
        this.addButton(new ButtonWidget(this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.translate("selectServer.add")) {
            @Override
            public void click(double d, double e) {
                MultiplayerScreen.this.addServerDialogOpen = true;
                MultiplayerScreen.this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
                MultiplayerScreen.this.minecraft.openScreen(new AddServerScreen(MultiplayerScreen.this, MultiplayerScreen.this.newServer));
            }
        });
        this.addButton(new ButtonWidget(this.width / 2 + 4, this.height - 28, 70, 20, I18n.translate("selectServer.refresh")) {
            @Override
            public void click(double d, double e) {
                MultiplayerScreen.this.refresh();
            }
        });
        this.addButton(new ButtonWidget(this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                MultiplayerScreen.this.minecraft.openScreen(MultiplayerScreen.this.parent);
            }
        });
        this.children.add(this.serverList);
        this.moveToServer(this.serverList.getCurrentServerIndex());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lanServerList.needsUpdate()) {
            List<LanServerEntry> list = this.lanServerList.getServers();
            this.lanServerList.markClean();
            this.serverList.setLanServers(list);
        }

        this.pinger.tick();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        if (this.lanServerDetector != null) {
            this.lanServerDetector.interrupt();
            this.lanServerDetector = null;
        }

        this.pinger.cancel();
    }

    private void refresh() {
        this.minecraft.openScreen(new MultiplayerScreen(this.parent));
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        EntryListWidget.Entry<?> entry = this.serverList.getCurrentServerIndex() < 0
            ? null
            : this.serverList.getChildren().get(this.serverList.getCurrentServerIndex());
        if (this.deleteServerConfirmationDialogOpen) {
            this.deleteServerConfirmationDialogOpen = false;
            if (bl && entry instanceof ServerListEntryWidget) {
                this.servers.remove(this.serverList.getCurrentServerIndex());
                this.servers.save();
                this.serverList.setCurrentServerIndex(-1);
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        } else if (this.serverOpen) {
            this.serverOpen = false;
            if (bl) {
                this.connect(this.newServer);
            } else {
                this.minecraft.openScreen(this);
            }
        } else if (this.addServerDialogOpen) {
            this.addServerDialogOpen = false;
            if (bl) {
                this.servers.add(this.newServer);
                this.servers.save();
                this.serverList.setCurrentServerIndex(-1);
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        } else if (this.editServerDialogOpen) {
            this.editServerDialogOpen = false;
            if (bl && entry instanceof ServerListEntryWidget) {
                ServerListEntry serverListEntry = ((ServerListEntryWidget)entry).fetchServer();
                serverListEntry.name = this.newServer.name;
                serverListEntry.ip = this.newServer.ip;
                serverListEntry.set(this.newServer);
                this.servers.save();
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        int l = this.serverList.getCurrentServerIndex();
        EntryListWidget.Entry<?> entry = l < 0 ? null : this.serverList.getChildren().get(l);
        if (i == 294) {
            this.refresh();
            return true;
        }

        if (l >= 0) {
            if (i == 265) {
                if (isShiftDown()) {
                    if (l > 0 && entry instanceof ServerListEntryWidget) {
                        this.servers.swap(l, l - 1);
                        this.moveToServer(this.serverList.getCurrentServerIndex() - 1);
                        this.serverList.scroll(-this.serverList.getEntryHeight());
                        this.serverList.setServers(this.servers);
                    }
                } else if (l > 0) {
                    this.moveToServer(this.serverList.getCurrentServerIndex() - 1);
                    this.serverList.scroll(-this.serverList.getEntryHeight());
                    if (this.serverList.getChildren().get(this.serverList.getCurrentServerIndex()) instanceof LanScanWidget) {
                        if (this.serverList.getCurrentServerIndex() > 0) {
                            this.moveToServer(this.serverList.getChildren().size() - 1);
                            this.serverList.scroll(-this.serverList.getEntryHeight());
                        } else {
                            this.moveToServer(-1);
                        }
                    }
                } else {
                    this.moveToServer(-1);
                }

                return true;
            }

            if (i == 264) {
                if (isShiftDown()) {
                    if (l < this.servers.size() - 1) {
                        this.servers.swap(l, l + 1);
                        this.moveToServer(l + 1);
                        this.serverList.scroll(this.serverList.getEntryHeight());
                        this.serverList.setServers(this.servers);
                    }
                } else if (l < this.serverList.getChildren().size()) {
                    this.moveToServer(this.serverList.getCurrentServerIndex() + 1);
                    this.serverList.scroll(this.serverList.getEntryHeight());
                    if (this.serverList.getChildren().get(this.serverList.getCurrentServerIndex()) instanceof LanScanWidget) {
                        if (this.serverList.getCurrentServerIndex() < this.serverList.getChildren().size() - 1) {
                            this.moveToServer(this.serverList.getChildren().size() + 1);
                            this.serverList.scroll(this.serverList.getEntryHeight());
                        } else {
                            this.moveToServer(-1);
                        }
                    }
                } else {
                    this.moveToServer(-1);
                }

                return true;
            }

            if (i == 257 || i == 335) {
                this.connect();
                return true;
            }
        }

        return super.keyPressed(i, j, k);
    }

    @Override
    public void render(int i, int j, float f) {
        this.tooltip = null;
        this.renderBackground();
        this.serverList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.title"), this.width / 2, 20, 16777215);
        super.render(i, j, f);
        if (this.tooltip != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltip)), i, j);
        }
    }

    public void connect() {
        EntryListWidget.Entry<?> entry = this.serverList.getCurrentServerIndex() < 0
            ? null
            : this.serverList.getChildren().get(this.serverList.getCurrentServerIndex());
        if (entry instanceof ServerListEntryWidget) {
            this.connect(((ServerListEntryWidget)entry).fetchServer());
        } else if (entry instanceof net.minecraft.client.gui.widget.LanServerEntry) {
            LanServerEntry lanServerEntry = ((net.minecraft.client.gui.widget.LanServerEntry)entry).getLanServerInfo();
            this.connect(new ServerListEntry(lanServerEntry.getMotd(), lanServerEntry.getAddress(), true));
        }
    }

    private void connect(ServerListEntry serverListEntry) {
        this.minecraft.openScreen(new ConnectScreen(this, this.minecraft, serverListEntry));
    }

    public void moveToServer(int i) {
        this.serverList.setCurrentServerIndex(i);
        EntryListWidget.Entry<?> entry = i < 0 ? null : this.serverList.getChildren().get(i);
        this.joinButton.active = false;
        this.editButton.active = false;
        this.deleteButton.active = false;
        if (entry != null && !(entry instanceof LanScanWidget)) {
            this.joinButton.active = true;
            if (entry instanceof ServerListEntryWidget) {
                this.editButton.active = true;
                this.deleteButton.active = true;
            }
        }
    }

    public MultiplayerServerListPinger getServerListPinger() {
        return this.pinger;
    }

    public void setTooltip(String string) {
        this.tooltip = string;
    }

    public ServerList getServerList() {
        return this.servers;
    }

    public boolean canMoveUp(ServerListEntryWidget serverListEntryWidget, int i) {
        return i > 0;
    }

    public boolean canMoveDown(ServerListEntryWidget serverListEntryWidget, int i) {
        return i < this.servers.size() - 1;
    }

    public void moveUp(ServerListEntryWidget serverListEntryWidget, int i, boolean bl) {
        int j = bl ? 0 : i - 1;
        this.servers.swap(i, j);
        if (this.serverList.getCurrentServerIndex() == i) {
            this.moveToServer(j);
        }

        this.serverList.setServers(this.servers);
    }

    public void moveDown(ServerListEntryWidget serverListEntryWidget, int i, boolean bl) {
        int j = bl ? this.servers.size() - 1 : i + 1;
        this.servers.swap(i, j);
        if (this.serverList.getCurrentServerIndex() == i) {
            this.moveToServer(j);
        }

        this.serverList.setServers(this.servers);
    }
}

