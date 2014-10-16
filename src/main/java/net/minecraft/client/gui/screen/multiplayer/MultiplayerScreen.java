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
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerQueryManager__LanServer;
import net.minecraft.client.network.LanServerQueryManager__LanServerDetector;
import net.minecraft.client.network.LanServerQueryManager__LanServerList;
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
    private Screen parent;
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
    private LanServerQueryManager__LanServerList lanServerList;
    private LanServerQueryManager__LanServerDetector lanServerDetector;
    private boolean initialized;

    public MultiplayerScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        if (!this.initialized) {
            this.initialized = true;
            this.servers = new ServerList(this.minecraft);
            this.servers.load();
            this.lanServerList = new LanServerQueryManager__LanServerList();

            try {
                this.lanServerDetector = new LanServerQueryManager__LanServerDetector(this.lanServerList);
                this.lanServerDetector.start();
            } catch (Exception var2) {
                LOGGER.warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.serverList = new MultiplayerServerListWidget(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
            this.serverList.setServers(this.servers);
        } else {
            this.serverList.setBounds(this.width, this.height, 32, this.height - 64);
        }

        this.addButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.serverList.handleMouse();
    }

    public void addButtons() {
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select")));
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
            List var1 = this.lanServerList.getServers();
            this.lanServerList.markClean();
            this.serverList.setLanServers(var1);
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
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            EntryListWidget__Entry var2 = this.serverList.getCurrentServerIndex() < 0
                ? null
                : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
            if (var1.id == 2 && var2 instanceof ServerListEntryWidget) {
                String var9 = ((ServerListEntryWidget)var2).fetchServer().name;
                if (var9 != null) {
                    this.deleteServerConfirmationDialogOpen = true;
                    String var4 = I18n.translate("selectServer.deleteQuestion");
                    String var5 = "'" + var9 + "' " + I18n.translate("selectServer.deleteWarning");
                    String var6 = I18n.translate("selectServer.deleteButton");
                    String var7 = I18n.translate("gui.cancel");
                    ConfirmScreen var8 = new ConfirmScreen(this, var4, var5, var6, var7, this.serverList.getCurrentServerIndex());
                    this.minecraft.openScreen(var8);
                }
            } else if (var1.id == 1) {
                this.connect();
            } else if (var1.id == 4) {
                this.serverOpen = true;
                this.minecraft
                    .openScreen(new DirectConnectScreen(this, this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false)));
            } else if (var1.id == 3) {
                this.addServerDialogOpen = true;
                this.minecraft
                    .openScreen(new AddServerScreen(this, this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false)));
            } else if (var1.id == 7 && var2 instanceof ServerListEntryWidget) {
                this.editServerDialogOpen = true;
                ServerListEntry var3 = ((ServerListEntryWidget)var2).fetchServer();
                this.newServer = new ServerListEntry(var3.name, var3.ip, false);
                this.newServer.set(var3);
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 8) {
                this.refresh();
            }
        }
    }

    private void refresh() {
        this.minecraft.openScreen(new MultiplayerScreen(this.parent));
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        EntryListWidget__Entry var3 = this.serverList.getCurrentServerIndex() < 0 ? null : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
        if (this.deleteServerConfirmationDialogOpen) {
            this.deleteServerConfirmationDialogOpen = false;
            if (var1 && var3 instanceof ServerListEntryWidget) {
                this.servers.remove(this.serverList.getCurrentServerIndex());
                this.servers.save();
                this.serverList.setCurrentServerIndex(-1);
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        } else if (this.serverOpen) {
            this.serverOpen = false;
            if (var1) {
                this.connect(this.newServer);
            } else {
                this.minecraft.openScreen(this);
            }
        } else if (this.addServerDialogOpen) {
            this.addServerDialogOpen = false;
            if (var1) {
                this.servers.add(this.newServer);
                this.servers.save();
                this.serverList.setCurrentServerIndex(-1);
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        } else if (this.editServerDialogOpen) {
            this.editServerDialogOpen = false;
            if (var1 && var3 instanceof ServerListEntryWidget) {
                ServerListEntry var4 = ((ServerListEntryWidget)var3).fetchServer();
                var4.name = this.newServer.name;
                var4.ip = this.newServer.ip;
                var4.set(this.newServer);
                this.servers.save();
                this.serverList.setServers(this.servers);
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        int var3 = this.serverList.getCurrentServerIndex();
        EntryListWidget__Entry var4 = var3 < 0 ? null : this.serverList.getEntry(var3);
        if (var2 == 63) {
            this.refresh();
        } else {
            if (var3 >= 0) {
                if (var2 == 200) {
                    if (isShiftDown()) {
                        if (var3 > 0 && var4 instanceof ServerListEntryWidget) {
                            this.servers.swap(var3, var3 - 1);
                            this.moveToServer(this.serverList.getCurrentServerIndex() - 1);
                            this.serverList.scroll(-this.serverList.getEntryHeight());
                            this.serverList.setServers(this.servers);
                        }
                    } else if (var3 > 0) {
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
                } else if (var2 == 208) {
                    if (isShiftDown()) {
                        if (var3 < this.servers.size() - 1) {
                            this.servers.swap(var3, var3 + 1);
                            this.moveToServer(var3 + 1);
                            this.serverList.scroll(this.serverList.getEntryHeight());
                            this.serverList.setServers(this.servers);
                        }
                    } else if (var3 < this.serverList.size()) {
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
                } else if (var2 != 28 && var2 != 156) {
                    super.keyPressed(var1, var2);
                } else {
                    this.buttonClicked((ButtonWidget)this.buttons.get(2));
                }
            } else {
                super.keyPressed(var1, var2);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.tooltip = null;
        this.renderBackground();
        this.serverList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
        if (this.tooltip != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltip)), var1, var2);
        }
    }

    public void connect() {
        EntryListWidget__Entry var1 = this.serverList.getCurrentServerIndex() < 0 ? null : this.serverList.getEntry(this.serverList.getCurrentServerIndex());
        if (var1 instanceof ServerListEntryWidget) {
            this.connect(((ServerListEntryWidget)var1).fetchServer());
        } else if (var1 instanceof LanServerEntry) {
            LanServerQueryManager__LanServer var2 = ((LanServerEntry)var1).getLanServerInfo();
            this.connect(new ServerListEntry(var2.getMotd(), var2.getPort(), true));
        }
    }

    private void connect(ServerListEntry var1) {
        this.minecraft.openScreen(new ConnectScreen(this, this.minecraft, var1));
    }

    public void moveToServer(int var1) {
        this.serverList.setCurrentServerIndex(var1);
        EntryListWidget__Entry var2 = var1 < 0 ? null : this.serverList.getEntry(var1);
        this.joinButton.active = false;
        this.editButton.active = false;
        this.deleteButton.active = false;
        if (var2 != null && !(var2 instanceof LanScanWidget)) {
            this.joinButton.active = true;
            if (var2 instanceof ServerListEntryWidget) {
                this.editButton.active = true;
                this.deleteButton.active = true;
            }
        }
    }

    public MultiplayerServerListPinger getServerListPinger() {
        return this.pinger;
    }

    public void setTooltip(String var1) {
        this.tooltip = var1;
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.serverList.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
        this.serverList.mouseReleased(var1, var2, var3);
    }

    public ServerList getServerList() {
        return this.servers;
    }

    public boolean canMoveUp(ServerListEntryWidget var1, int var2) {
        return var2 > 0;
    }

    public boolean canMoveDown(ServerListEntryWidget var1, int var2) {
        return var2 < this.servers.size() - 1;
    }

    public void moveUp(ServerListEntryWidget var1, int var2, boolean var3) {
        int var4 = var3 ? 0 : var2 - 1;
        this.servers.swap(var2, var4);
        if (this.serverList.getCurrentServerIndex() == var2) {
            this.moveToServer(var4);
        }

        this.serverList.setServers(this.servers);
    }

    public void moveDown(ServerListEntryWidget var1, int var2, boolean var3) {
        int var4 = var3 ? this.servers.size() - 1 : var2 + 1;
        this.servers.swap(var2, var4);
        if (this.serverList.getCurrentServerIndex() == var2) {
            this.moveToServer(var4);
        }

        this.serverList.setServers(this.servers);
    }
}

