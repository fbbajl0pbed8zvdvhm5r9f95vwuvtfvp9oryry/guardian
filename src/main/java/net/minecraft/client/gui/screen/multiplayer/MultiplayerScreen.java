package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1803;
import net.minecraft.client.class_607;
import net.minecraft.client.class_608;
import net.minecraft.client.gui.screen.AddServerScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerEntry;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MultiplayerServerListPinger pinger = new MultiplayerServerListPinger();
    private Screen parent;
    private MultiplayerServerListWidget serverListWidget;
    private ServerList serverList;
    private ButtonWidget editButton;
    private ButtonWidget joinButton;
    private ButtonWidget deleteButton;
    private boolean deleteSelected;
    private boolean addSelected;
    private boolean editSelected;
    private boolean directSelected;
    private String tooltipText;
    private ServerInfo selectedEntry;
    private class_608 field_1197;
    private class_607 field_1198;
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
            this.serverList = new ServerList(this.client);
            this.serverList.loadFile();
            this.field_1197 = new class_608();

            try {
                this.field_1198 = new class_607(this.field_1197);
                this.field_1198.start();
            } catch (Exception var2) {
                LOGGER.warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.serverListWidget = new MultiplayerServerListWidget(this, this.client, this.width, this.height, 32, this.height - 64, 36);
            this.serverListWidget.setServers(this.serverList);
        } else {
            this.serverListWidget.updateBounds(this.width, this.height, 32, this.height - 64);
        }

        this.initButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.serverListWidget.handleMouse();
    }

    public void initButtons() {
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.translate("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.translate("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.translate("gui.cancel")));
        this.selectEntry(this.serverListWidget.getSelected());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.field_1197.method_1658()) {
            List var1 = this.field_1197.method_1661();
            this.field_1197.method_1660();
            this.serverListWidget.addServers(var1);
        }

        this.pinger.tick();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        if (this.field_1198 != null) {
            this.field_1198.interrupt();
            this.field_1198 = null;
        }

        this.pinger.cancel();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            class_1803 var2 = this.serverListWidget.getSelected() < 0 ? null : this.serverListWidget.method_6697(this.serverListWidget.getSelected());
            if (var1.id == 2 && var2 instanceof ServerEntry) {
                String var9 = ((ServerEntry)var2).getServer().name;
                if (var9 != null) {
                    this.deleteSelected = true;
                    String var4 = I18n.translate("selectServer.deleteQuestion");
                    String var5 = "'" + var9 + "' " + I18n.translate("selectServer.deleteWarning");
                    String var6 = I18n.translate("selectServer.deleteButton");
                    String var7 = I18n.translate("gui.cancel");
                    ConfirmScreen var8 = new ConfirmScreen(this, var4, var5, var6, var7, this.serverListWidget.getSelected());
                    this.client.setScreen(var8);
                }
            } else if (var1.id == 1) {
                this.connect();
            } else if (var1.id == 4) {
                this.directSelected = true;
                this.client
                    .setScreen(new DirectConnectScreen(this, this.selectedEntry = new ServerInfo(I18n.translate("selectServer.defaultName"), "", false)));
            } else if (var1.id == 3) {
                this.addSelected = true;
                this.client.setScreen(new AddServerScreen(this, this.selectedEntry = new ServerInfo(I18n.translate("selectServer.defaultName"), "", false)));
            } else if (var1.id == 7 && var2 instanceof ServerEntry) {
                this.editSelected = true;
                ServerInfo var3 = ((ServerEntry)var2).getServer();
                this.selectedEntry = new ServerInfo(var3.name, var3.address, false);
                this.selectedEntry.copyFrom(var3);
                this.client.setScreen(new AddServerScreen(this, this.selectedEntry));
            } else if (var1.id == 0) {
                this.client.setScreen(this.parent);
            } else if (var1.id == 8) {
                this.refresh();
            }
        }
    }

    private void refresh() {
        this.client.setScreen(new MultiplayerScreen(this.parent));
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        class_1803 var3 = this.serverListWidget.getSelected() < 0 ? null : this.serverListWidget.method_6697(this.serverListWidget.getSelected());
        if (this.deleteSelected) {
            this.deleteSelected = false;
            if (var1 && var3 instanceof ServerEntry) {
                this.serverList.remove(this.serverListWidget.getSelected());
                this.serverList.saveFile();
                this.serverListWidget.setSelected(-1);
                this.serverListWidget.setServers(this.serverList);
            }

            this.client.setScreen(this);
        } else if (this.directSelected) {
            this.directSelected = false;
            if (var1) {
                this.connect(this.selectedEntry);
            } else {
                this.client.setScreen(this);
            }
        } else if (this.addSelected) {
            this.addSelected = false;
            if (var1) {
                this.serverList.add(this.selectedEntry);
                this.serverList.saveFile();
                this.serverListWidget.setSelected(-1);
                this.serverListWidget.setServers(this.serverList);
            }

            this.client.setScreen(this);
        } else if (this.editSelected) {
            this.editSelected = false;
            if (var1 && var3 instanceof ServerEntry) {
                ServerInfo var4 = ((ServerEntry)var3).getServer();
                var4.name = this.selectedEntry.name;
                var4.address = this.selectedEntry.address;
                var4.copyFrom(this.selectedEntry);
                this.serverList.saveFile();
                this.serverListWidget.setServers(this.serverList);
            }

            this.client.setScreen(this);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        int var3 = this.serverListWidget.getSelected();
        class_1803 var4 = var3 < 0 ? null : this.serverListWidget.method_6697(var3);
        if (var2 == 63) {
            this.refresh();
        } else {
            if (var3 >= 0) {
                if (var2 == 200) {
                    if (hasShiftDown()) {
                        if (var3 > 0 && var4 instanceof ServerEntry) {
                            this.serverList.swapEntries(var3, var3 - 1);
                            this.selectEntry(this.serverListWidget.getSelected() - 1);
                            this.serverListWidget.scroll(-this.serverListWidget.getItemHeight());
                            this.serverListWidget.setServers(this.serverList);
                        }
                    } else if (var3 > 0) {
                        this.selectEntry(this.serverListWidget.getSelected() - 1);
                        this.serverListWidget.scroll(-this.serverListWidget.getItemHeight());
                        if (this.serverListWidget.method_6697(this.serverListWidget.getSelected()) instanceof LanScanWidget) {
                            if (this.serverListWidget.getSelected() > 0) {
                                this.selectEntry(this.serverListWidget.getEntryCount() - 1);
                                this.serverListWidget.scroll(-this.serverListWidget.getItemHeight());
                            } else {
                                this.selectEntry(-1);
                            }
                        }
                    } else {
                        this.selectEntry(-1);
                    }
                } else if (var2 == 208) {
                    if (hasShiftDown()) {
                        if (var3 < this.serverList.size() - 1) {
                            this.serverList.swapEntries(var3, var3 + 1);
                            this.selectEntry(var3 + 1);
                            this.serverListWidget.scroll(this.serverListWidget.getItemHeight());
                            this.serverListWidget.setServers(this.serverList);
                        }
                    } else if (var3 < this.serverListWidget.getEntryCount()) {
                        this.selectEntry(this.serverListWidget.getSelected() + 1);
                        this.serverListWidget.scroll(this.serverListWidget.getItemHeight());
                        if (this.serverListWidget.method_6697(this.serverListWidget.getSelected()) instanceof LanScanWidget) {
                            if (this.serverListWidget.getSelected() < this.serverListWidget.getEntryCount() - 1) {
                                this.selectEntry(this.serverListWidget.getEntryCount() + 1);
                                this.serverListWidget.scroll(this.serverListWidget.getItemHeight());
                            } else {
                                this.selectEntry(-1);
                            }
                        }
                    } else {
                        this.selectEntry(-1);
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
        this.tooltipText = null;
        this.renderBackground();
        this.serverListWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
        if (this.tooltipText != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltipText)), var1, var2);
        }
    }

    public void connect() {
        class_1803 var1 = this.serverListWidget.getSelected() < 0 ? null : this.serverListWidget.method_6697(this.serverListWidget.getSelected());
        if (var1 instanceof ServerEntry) {
            this.connect(((ServerEntry)var1).getServer());
        } else if (var1 instanceof LanServerEntry) {
            net.minecraft.client.network.ServerEntry var2 = ((LanServerEntry)var1).method_6786();
            this.connect(new ServerInfo(var2.getName(), var2.getAddress(), true));
        }
    }

    private void connect(ServerInfo var1) {
        this.client.setScreen(new ConnectScreen(this, this.client, var1));
    }

    public void selectEntry(int var1) {
        this.serverListWidget.setSelected(var1);
        class_1803 var2 = var1 < 0 ? null : this.serverListWidget.method_6697(var1);
        this.joinButton.active = false;
        this.editButton.active = false;
        this.deleteButton.active = false;
        if (var2 != null && !(var2 instanceof LanScanWidget)) {
            this.joinButton.active = true;
            if (var2 instanceof ServerEntry) {
                this.editButton.active = true;
                this.deleteButton.active = true;
            }
        }
    }

    public MultiplayerServerListPinger getServerListPinger() {
        return this.pinger;
    }

    public void setTooltip(String var1) {
        this.tooltipText = var1;
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.serverListWidget.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
        this.serverListWidget.mouseReleased(var1, var2, var3);
    }

    public ServerList getServerList() {
        return this.serverList;
    }

    public boolean canSortUp(ServerEntry var1, int var2) {
        return var2 > 0;
    }

    public boolean canSortDown(ServerEntry var1, int var2) {
        return var2 < this.serverList.size() - 1;
    }

    public void sortUp(ServerEntry var1, int var2, boolean var3) {
        int var4 = var3 ? 0 : var2 - 1;
        this.serverList.swapEntries(var2, var4);
        if (this.serverListWidget.getSelected() == var2) {
            this.selectEntry(var4);
        }

        this.serverListWidget.setServers(this.serverList);
    }

    public void sortDown(ServerEntry var1, int var2, boolean var3) {
        int var4 = var3 ? this.serverList.size() - 1 : var2 + 1;
        this.serverList.swapEntries(var2, var4);
        if (this.serverListWidget.getSelected() == var2) {
            this.selectEntry(var4);
        }

        this.serverListWidget.setServers(this.serverList);
    }
}

