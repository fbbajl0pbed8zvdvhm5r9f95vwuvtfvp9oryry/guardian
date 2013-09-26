package net.minecraft.client.gui.screen.multiplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.AddServerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.LanServerQueryManager__LanServer;
import net.minecraft.client.network.LanServerQueryManager__LanServerDetector;
import net.minecraft.client.network.LanServerQueryManager__LanServerList;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PingHostPacket;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static final AtomicInteger f_03751382 = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static int runningAttempts;
    private static Object LOCK = new Object();
    private Screen parent;
    private MultiplayerScreen__ServerListWidget serverList;
    private ServerList servers;
    private int selectedServer = -1;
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
    private int ticks;
    private boolean initialized;
    private List lanServers = Collections.emptyList();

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

            this.serverList = new MultiplayerScreen__ServerListWidget(this);
        } else {
            this.serverList.setBounds(this.width, this.height, 32, this.height - 64);
        }

        this.addButtons();
    }

    public void addButtons() {
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.translate("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.translate("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.translate("gui.cancel")));
        boolean var1 = this.selectedServer >= 0 && this.selectedServer < this.serverList.size();
        boolean var2 = var1 && this.selectedServer < this.servers.size();
        this.joinButton.active = var1;
        this.editButton.active = var2;
        this.deleteButton.active = var2;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
        if (this.lanServerList.needsUpdate()) {
            this.lanServers = this.lanServerList.getServers();
            this.lanServerList.markClean();
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        if (this.lanServerDetector != null) {
            this.lanServerDetector.interrupt();
            this.lanServerDetector = null;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                String var2 = this.servers.get(this.selectedServer).name;
                if (var2 != null) {
                    this.deleteServerConfirmationDialogOpen = true;
                    String var3 = I18n.translate("selectServer.deleteQuestion");
                    String var4 = "'" + var2 + "' " + I18n.translate("selectServer.deleteWarning");
                    String var5 = I18n.translate("selectServer.deleteButton");
                    String var6 = I18n.translate("gui.cancel");
                    ConfirmScreen var7 = new ConfirmScreen(this, var3, var4, var5, var6, this.selectedServer);
                    this.minecraft.openScreen(var7);
                }
            } else if (var1.id == 1) {
                this.selectServer(this.selectedServer);
            } else if (var1.id == 4) {
                this.serverOpen = true;
                this.minecraft.openScreen(new DirectConnectScreen(this, this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 3) {
                this.addServerDialogOpen = true;
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 7) {
                this.editServerDialogOpen = true;
                ServerListEntry var8 = this.servers.get(this.selectedServer);
                this.newServer = new ServerListEntry(var8.name, var8.ip);
                this.newServer.setHideAdress(var8.hideAddress());
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 8) {
                this.refresh();
            } else {
                this.serverList.buttonClicked(var1);
            }
        }
    }

    private void refresh() {
        this.minecraft.openScreen(new MultiplayerScreen(this.parent));
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (this.deleteServerConfirmationDialogOpen) {
            this.deleteServerConfirmationDialogOpen = false;
            if (var1) {
                this.servers.remove(var2);
                this.servers.save();
                this.selectedServer = -1;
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
                this.selectedServer = -1;
            }

            this.minecraft.openScreen(this);
        } else if (this.editServerDialogOpen) {
            this.editServerDialogOpen = false;
            if (var1) {
                ServerListEntry var3 = this.servers.get(this.selectedServer);
                var3.name = this.newServer.name;
                var3.ip = this.newServer.ip;
                var3.setHideAdress(this.newServer.hideAddress());
                this.servers.save();
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        int var3 = this.selectedServer;
        if (var2 == 59) {
            this.minecraft.options.hideServerAddress = !this.minecraft.options.hideServerAddress;
            this.minecraft.options.save();
        } else if (var2 == 63) {
            this.refresh();
        } else if (var2 == 200) {
            if (isShiftDown()) {
                if (var3 > 0 && var3 < this.servers.size()) {
                    this.servers.swap(var3, var3 - 1);
                    this.selectedServer--;
                    if (var3 < this.servers.size() - 1) {
                        this.serverList.scroll(-this.serverList.getEntryHeight());
                    }
                }
            } else {
                this.selectedServer--;
                if (this.selectedServer < 0) {
                    this.selectedServer = this.servers.size() + this.lanServers.size() - 1;
                }

                if (this.selectedServer != -1) {
                    this.serverList.selectEntry(this.selectedServer);
                }
            }
        } else if (var2 == 208) {
            if (isShiftDown()) {
                if (var3 >= 0 & var3 < this.servers.size() - 1) {
                    this.servers.swap(var3, var3 + 1);
                    this.selectedServer++;
                    if (var3 > 0) {
                        this.serverList.scroll(this.serverList.getEntryHeight());
                    }
                }
            } else {
                this.selectedServer++;
                if (this.selectedServer >= this.servers.size() + this.lanServers.size()) {
                    this.selectedServer = this.servers.size() + this.lanServers.size() == 0 ? -1 : 0;
                }

                if (this.selectedServer != -1) {
                    this.serverList.selectEntry(this.selectedServer);
                }
            }
        } else {
            if (var2 != 28 && var2 != 156) {
                super.keyPressed(var1, var2);
            } else {
                this.buttonClicked((ButtonWidget)this.buttons.get(2));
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
            this.drawTooltip(this.tooltip, var1, var2);
        }
    }

    private void selectServer(int var1) {
        if (var1 < this.servers.size()) {
            this.connect(this.servers.get(var1));
        } else {
            var1 -= this.servers.size();
            if (var1 < this.lanServers.size()) {
                LanServerQueryManager__LanServer var2 = (LanServerQueryManager__LanServer)this.lanServers.get(var1);
                this.connect(new ServerListEntry(var2.getMotd(), var2.getPort()));
            }
        }
    }

    private void connect(ServerListEntry var1) {
        this.minecraft.openScreen(new ConnectScreen(this, this.minecraft, var1));
    }

    private static void poll(ServerListEntry var0) {
        ServerAddress var1 = ServerAddress.parse(var0.ip);
        Socket var2 = null;
        DataInputStream var3 = null;
        DataOutputStream var4 = null;

        try {
            var2 = new Socket();
            var2.setSoTimeout(3000);
            var2.setTcpNoDelay(true);
            var2.setTrafficClass(18);
            var2.connect(new InetSocketAddress(var1.getAddress(), var1.getPort()), 3000);
            var3 = new DataInputStream(var2.getInputStream());
            var4 = new DataOutputStream(var2.getOutputStream());
            PingHostPacket var5 = new PingHostPacket(80, var1.getAddress(), var1.getPort());
            var4.writeByte(var5.getId());
            var5.write(var4);
            if (var3.read() != 255) {
                throw new IOException("Bad message");
            }

            String var6 = Packet.readString(var3, 256);
            char[] var7 = var6.toCharArray();

            for (int var8 = 0; var8 < var7.length; var8++) {
                if (var7[var8] != 167 && var7[var8] != 0 && SharedConstants.VALID_CHAT_CHARACTERS.indexOf(var7[var8]) < 0) {
                    var7[var8] = '?';
                }
            }

            var6 = new String(var7);
            if (var6.startsWith("§") && var6.length() > 1) {
                String[] var30 = var6.substring(1).split("\u0000");
                if (MathHelper.parseInt(var30[0], 0) == 1) {
                    var0.motd = var30[3];
                    var0.protocol = MathHelper.parseInt(var30[1], var0.protocol);
                    var0.version = var30[2];
                    int var31 = MathHelper.parseInt(var30[4], 0);
                    int var32 = MathHelper.parseInt(var30[5], 0);
                    if (var31 >= 0 && var32 >= 0) {
                        var0.status = Formatting.GRAY + "" + var31 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var32;
                    } else {
                        var0.status = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var0.version = "???";
                    var0.motd = "" + Formatting.DARK_GRAY + "???";
                    var0.protocol = 81;
                    var0.status = "" + Formatting.DARK_GRAY + "???";
                }
            } else {
                String[] var29 = var6.split("§");
                Serializable var28 = var29[0];
                int var9 = -1;
                int var10 = -1;

                try {
                    var9 = Integer.parseInt(var29[1]);
                    var10 = Integer.parseInt(var29[2]);
                } catch (Exception var25) {
                }

                var0.motd = Formatting.GRAY + var28;
                if (var9 >= 0 && var10 > 0) {
                    var0.status = Formatting.GRAY + "" + var9 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var10;
                } else {
                    var0.status = "" + Formatting.DARK_GRAY + "???";
                }

                var0.version = "1.3";
                var0.protocol = 79;
            }
        } finally {
            try {
                if (var3 != null) {
                    var3.close();
                }
            } catch (Throwable var24) {
            }

            try {
                if (var4 != null) {
                    var4.close();
                }
            } catch (Throwable var23) {
            }

            try {
                if (var2 != null) {
                    var2.close();
                }
            } catch (Throwable var22) {
            }
        }
    }

    protected void drawTooltip(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.textRenderer.getWidth(var1);
            this.fillGradient(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.drawWithShadow(var1, var4, var5, -1);
        }
    }
}

