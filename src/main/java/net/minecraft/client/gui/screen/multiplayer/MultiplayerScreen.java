package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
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
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen implements ConfirmationListener {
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
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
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
                LOGGER.warn("Unable to start LAN server detection: {}", new Object[]{exception.getMessage()});
            }

            this.serverList = new MultiplayerServerListWidget(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
            this.serverList.setServers(this.servers);
        }

        this.addButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.serverList.handleMouse();
    }

    public void addButtons() {
        this.editButton = this.addButton(new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit")));
        this.deleteButton = this.addButton(new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete")));
        this.joinButton = this.addButton(new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.translate("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.translate("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.translate("gui.cancel")));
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
        Keyboard.enableRepeatEvents(false);
        if (this.lanServerDetector != null) {
            this.lanServerDetector.interrupt();
            this.lanServerDetector = null;
        }

        this.pinger.cancel();
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            EntryListWidget.Entry entry = this.serverList.getCurrentServerIndex() < 0
                ? null
                : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
            if (buttonWidget.id == 2 && entry instanceof ServerListEntryWidget) {
                String string = ((ServerListEntryWidget)entry).fetchServer().name;
                if (string != null) {
                    this.deleteServerConfirmationDialogOpen = true;
                    String string2 = I18n.translate("selectServer.deleteQuestion");
                    String string3 = "'" + string + "' " + I18n.translate("selectServer.deleteWarning");
                    String string4 = I18n.translate("selectServer.deleteButton");
                    String string5 = I18n.translate("gui.cancel");
                    ConfirmScreen confirmScreen = new ConfirmScreen(this, string2, string3, string4, string5, this.serverList.getCurrentServerIndex());
                    this.minecraft.openScreen(confirmScreen);
                }
            } else if (buttonWidget.id == 1) {
                this.connect();
            } else if (buttonWidget.id == 4) {
                this.serverOpen = true;
                this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
                this.minecraft.openScreen(new DirectConnectScreen(this, this.newServer));
            } else if (buttonWidget.id == 3) {
                this.addServerDialogOpen = true;
                this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            } else if (buttonWidget.id == 7 && entry instanceof ServerListEntryWidget) {
                this.editServerDialogOpen = true;
                ServerListEntry serverListEntry = ((ServerListEntryWidget)entry).fetchServer();
                this.newServer = new ServerListEntry(serverListEntry.name, serverListEntry.ip, false);
                this.newServer.set(serverListEntry);
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            } else if (buttonWidget.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 8) {
                this.refresh();
            }
        }
    }

    private void refresh() {
        this.minecraft.openScreen(new MultiplayerScreen(this.parent));
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        EntryListWidget.Entry entry = this.serverList.getCurrentServerIndex() < 0 ? null : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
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
    protected void keyPressed(char c, int i) {
        int j = this.serverList.getCurrentServerIndex();
        EntryListWidget.Entry entry = j < 0 ? null : this.serverList.getEntry(j);
        if (i == 63) {
            this.refresh();
        } else {
            if (j >= 0) {
                if (i == 200) {
                    if (isShiftDown()) {
                        if (j > 0 && entry instanceof ServerListEntryWidget) {
                            this.servers.swap(j, j - 1);
                            this.moveToServer(this.serverList.getCurrentServerIndex() - 1);
                            this.serverList.scroll(-this.serverList.getEntryHeight());
                            this.serverList.setServers(this.servers);
                        }
                    } else if (j > 0) {
                        this.moveToServer(this.serverList.getCurrentServerIndex() - 1);
                        this.serverList.scroll(-this.serverList.getEntryHeight());
                        if (this.serverList.getEntry(this.serverList.getCurrentServerIndex()) instanceof LanScanWidget) {
                            if (this.serverList.getCurrentServerIndex() > 0) {
                                this.moveToServer(this.serverList.size() - 1);
                                this.serverList.scroll(-this.serverList.getEntryHeight());
                            } else {
                                this.moveToServer(-1);
                            }
                        }
                    } else {
                        this.moveToServer(-1);
                    }
                } else if (i == 208) {
                    if (isShiftDown()) {
                        if (j < this.servers.size() - 1) {
                            this.servers.swap(j, j + 1);
                            this.moveToServer(j + 1);
                            this.serverList.scroll(this.serverList.getEntryHeight());
                            this.serverList.setServers(this.servers);
                        }
                    } else if (j < this.serverList.size()) {
                        this.moveToServer(this.serverList.getCurrentServerIndex() + 1);
                        this.serverList.scroll(this.serverList.getEntryHeight());
                        if (this.serverList.getEntry(this.serverList.getCurrentServerIndex()) instanceof LanScanWidget) {
                            if (this.serverList.getCurrentServerIndex() < this.serverList.size() - 1) {
                                this.moveToServer(this.serverList.size() + 1);
                                this.serverList.scroll(this.serverList.getEntryHeight());
                            } else {
                                this.moveToServer(-1);
                            }
                        }
                    } else {
                        this.moveToServer(-1);
                    }
                } else if (i != 28 && i != 156) {
                    super.keyPressed(c, i);
                } else {
                    this.buttonClicked(this.buttons.get(2));
                }
            } else {
                super.keyPressed(c, i);
            }
        }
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
        EntryListWidget.Entry entry = this.serverList.getCurrentServerIndex() < 0 ? null : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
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
        EntryListWidget.Entry entry = i < 0 ? null : this.serverList.getEntry(i);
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

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.serverList.mouseClicked(i, j, k);
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        super.mouseReleased(i, j, k);
        this.serverList.mouseReleased(i, j, k);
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

