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
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        if (!this.initialized) {
            this.initialized = true;
            this.serverList = new ServerList(this.field_22534);
            this.serverList.loadFile();
            this.field_1197 = new class_608();

            try {
                this.field_1198 = new class_607(this.field_1197);
                this.field_1198.start();
            } catch (Exception var2) {
                LOGGER.warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.serverListWidget = new MultiplayerServerListWidget(this, this.field_22534, this.field_22535, this.field_22536, 32, this.field_22536 - 64, 36);
            this.serverListWidget.setServers(this.serverList);
        } else {
            this.serverListWidget.method_21898(this.field_22535, this.field_22536, 32, this.field_22536 - 64);
        }

        this.initButtons();
    }

    public void initButtons() {
        this.field_22537
            .add(this.editButton = new ButtonWidget(7, this.field_22535 / 2 - 154, this.field_22536 - 28, 70, 20, I18n.translate("selectServer.edit")));
        this.field_22537
            .add(this.deleteButton = new ButtonWidget(2, this.field_22535 / 2 - 74, this.field_22536 - 28, 70, 20, I18n.translate("selectServer.delete")));
        this.field_22537
            .add(this.joinButton = new ButtonWidget(1, this.field_22535 / 2 - 154, this.field_22536 - 52, 100, 20, I18n.translate("selectServer.select")));
        this.field_22537.add(new ButtonWidget(4, this.field_22535 / 2 - 50, this.field_22536 - 52, 100, 20, I18n.translate("selectServer.direct")));
        this.field_22537.add(new ButtonWidget(3, this.field_22535 / 2 + 4 + 50, this.field_22536 - 52, 100, 20, I18n.translate("selectServer.add")));
        this.field_22537.add(new ButtonWidget(8, this.field_22535 / 2 + 4, this.field_22536 - 28, 70, 20, I18n.translate("selectServer.refresh")));
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 + 4 + 76, this.field_22536 - 28, 75, 20, I18n.translate("gui.cancel")));
        this.selectEntry(this.serverListWidget.getSelected());
    }

    @Override
    public void method_21936() {
        super.method_21936();
        if (this.field_1197.method_1658()) {
            List var1 = this.field_1197.method_1661();
            this.field_1197.method_1660();
            this.serverListWidget.addServers(var1);
        }

        this.pinger.tick();
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
        if (this.field_1198 != null) {
            this.field_1198.interrupt();
            this.field_1198 = null;
        }

        this.pinger.cancel();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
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
                    this.field_22534.setScreen(var8);
                }
            } else if (var1.id == 1) {
                this.connect();
            } else if (var1.id == 4) {
                this.directSelected = true;
                this.field_22534.setScreen(new DirectConnectScreen(this, this.selectedEntry = new ServerInfo(I18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 3) {
                this.addSelected = true;
                this.field_22534.setScreen(new AddServerScreen(this, this.selectedEntry = new ServerInfo(I18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 7 && var2 instanceof ServerEntry) {
                this.editSelected = true;
                ServerInfo var3 = ((ServerEntry)var2).getServer();
                this.selectedEntry = new ServerInfo(var3.name, var3.address);
                this.selectedEntry.copyFrom(var3);
                this.field_22534.setScreen(new AddServerScreen(this, this.selectedEntry));
            } else if (var1.id == 0) {
                this.field_22534.setScreen(this.parent);
            } else if (var1.id == 8) {
                this.refresh();
            }
        }
    }

    private void refresh() {
        this.field_22534.setScreen(new MultiplayerScreen(this.parent));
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

            this.field_22534.setScreen(this);
        } else if (this.directSelected) {
            this.directSelected = false;
            if (var1) {
                this.connect(this.selectedEntry);
            } else {
                this.field_22534.setScreen(this);
            }
        } else if (this.addSelected) {
            this.addSelected = false;
            if (var1) {
                this.serverList.add(this.selectedEntry);
                this.serverList.saveFile();
                this.serverListWidget.setSelected(-1);
                this.serverListWidget.setServers(this.serverList);
            }

            this.field_22534.setScreen(this);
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

            this.field_22534.setScreen(this);
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        int var3 = this.serverListWidget.getSelected();
        class_1803 var4 = var3 < 0 ? null : this.serverListWidget.method_6697(var3);
        if (var2 == 63) {
            this.refresh();
        } else {
            if (var3 >= 0) {
                if (var2 == 200) {
                    if (method_21945()) {
                        if (var3 > 0 && var4 instanceof ServerEntry) {
                            this.serverList.swapEntries(var3, var3 - 1);
                            this.selectEntry(this.serverListWidget.getSelected() - 1);
                            this.serverListWidget.method_21917(-this.serverListWidget.method_21921());
                            this.serverListWidget.setServers(this.serverList);
                        }
                    } else if (var3 > 0) {
                        this.selectEntry(this.serverListWidget.getSelected() - 1);
                        this.serverListWidget.method_21917(-this.serverListWidget.method_21921());
                        if (this.serverListWidget.method_6697(this.serverListWidget.getSelected()) instanceof LanScanWidget) {
                            if (this.serverListWidget.getSelected() > 0) {
                                this.selectEntry(this.serverListWidget.method_21905() - 1);
                                this.serverListWidget.method_21917(-this.serverListWidget.method_21921());
                            } else {
                                this.selectEntry(-1);
                            }
                        }
                    } else {
                        this.selectEntry(-1);
                    }
                } else if (var2 == 208) {
                    if (method_21945()) {
                        if (var3 < this.serverList.size() - 1) {
                            this.serverList.swapEntries(var3, var3 + 1);
                            this.selectEntry(var3 + 1);
                            this.serverListWidget.method_21917(this.serverListWidget.method_21921());
                            this.serverListWidget.setServers(this.serverList);
                        }
                    } else if (var3 < this.serverListWidget.method_21905()) {
                        this.selectEntry(this.serverListWidget.getSelected() + 1);
                        this.serverListWidget.method_21917(this.serverListWidget.method_21921());
                        if (this.serverListWidget.method_6697(this.serverListWidget.getSelected()) instanceof LanScanWidget) {
                            if (this.serverListWidget.getSelected() < this.serverListWidget.method_21905() - 1) {
                                this.selectEntry(this.serverListWidget.method_21905() + 1);
                                this.serverListWidget.method_21917(this.serverListWidget.method_21921());
                            } else {
                                this.selectEntry(-1);
                            }
                        }
                    } else {
                        this.selectEntry(-1);
                    }
                } else if (var2 != 28 && var2 != 156) {
                    super.method_21924(var1, var2);
                } else {
                    this.method_21930((ButtonWidget)this.field_22537.get(2));
                }
            } else {
                super.method_21924(var1, var2);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.tooltipText = null;
        this.method_21946();
        this.serverListWidget.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("multiplayer.title"), this.field_22535 / 2, 20, 16777215);
        super.method_21925(var1, var2, var3);
        if (this.tooltipText != null) {
            this.method_21932(Lists.newArrayList(Splitter.on("\n").split(this.tooltipText)), var1, var2);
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
        this.field_22534.setScreen(new ConnectScreen(this, this.field_22534, var1));
    }

    public void selectEntry(int var1) {
        this.serverListWidget.setSelected(var1);
        class_1803 var2 = var1 < 0 ? null : this.serverListWidget.method_6697(var1);
        this.joinButton.field_22511 = false;
        this.editButton.field_22511 = false;
        this.deleteButton.field_22511 = false;
        if (var2 != null && !(var2 instanceof LanScanWidget)) {
            this.joinButton.field_22511 = true;
            if (var2 instanceof ServerEntry) {
                this.editButton.field_22511 = true;
                this.deleteButton.field_22511 = true;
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
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.serverListWidget.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void method_21935(int var1, int var2, int var3) {
        super.method_21935(var1, var2, var3);
        this.serverListWidget.mouseReleased(var1, var2, var3);
    }

    public ServerList getServerList() {
        return this.serverList;
    }
}

