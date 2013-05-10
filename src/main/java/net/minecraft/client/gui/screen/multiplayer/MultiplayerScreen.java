package net.minecraft.client.gui.screen.multiplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.LanServer;
import net.minecraft.client.LanServerDetector;
import net.minecraft.client.LanServerList;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.AddServerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static int runningAttempts = 0;
    private static Object LOCK = new Object();
    private Screen parent;
    private MultiplayerScreen__ServerListWidget serverList;
    private ServerList servers;
    private int selectedServer = -1;
    private ButtonWidget editButton;
    private ButtonWidget joinButton;
    private ButtonWidget deleteButton;
    private boolean deleteServerConfirmationDialogOpen = false;
    private boolean addServerDialogOpen = false;
    private boolean editServerDialogOpen = false;
    private boolean serverOpen = false;
    private String tooltip = null;
    private ServerListEntry newServer = null;
    private LanServerList lanServerList;
    private LanServerDetector lanServerDetector;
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
            this.lanServerList = new LanServerList();

            try {
                this.lanServerDetector = new LanServerDetector(this.lanServerList);
                this.lanServerDetector.start();
            } catch (Exception var2) {
                this.minecraft.getLogger().warning("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.serverList = new MultiplayerScreen__ServerListWidget(this);
        } else {
            this.serverList.setBounds(this.width, this.height, 32, this.height - 64);
        }

        this.addButtons();
    }

    public void addButtons() {
        Language var1 = Language.getInstance();
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, var1.translate("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, var1.translate("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, var1.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, var1.translate("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, var1.translate("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, var1.translate("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, var1.translate("gui.cancel")));
        boolean var2 = this.selectedServer >= 0 && this.selectedServer < this.serverList.size();
        this.joinButton.active = var2;
        this.editButton.active = var2;
        this.deleteButton.active = var2;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
        if (this.lanServerList.hasServers()) {
            this.lanServers = this.lanServerList.getServers();
            this.lanServerList.refresh();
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
                    Language var3 = Language.getInstance();
                    String var4 = var3.translate("selectServer.deleteQuestion");
                    String var5 = "'" + var2 + "' " + var3.translate("selectServer.deleteWarning");
                    String var6 = var3.translate("selectServer.deleteButton");
                    String var7 = var3.translate("gui.cancel");
                    ConfirmScreen var8 = new ConfirmScreen(this, var4, var5, var6, var7, this.selectedServer);
                    this.minecraft.openScreen(var8);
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
                ServerListEntry var9 = this.servers.get(this.selectedServer);
                this.newServer = new ServerListEntry(var9.name, var9.ip);
                this.newServer.setHideAdress(var9.hideAddress());
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 8) {
                this.minecraft.openScreen(new MultiplayerScreen(this.parent));
            } else {
                this.serverList.buttonClicked(var1);
            }
        }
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
        } else {
            if (isShiftDown() && var2 == 200) {
                if (var3 > 0 && var3 < this.servers.size()) {
                    this.servers.swap(var3, var3 - 1);
                    this.selectedServer--;
                    if (var3 < this.servers.size() - 1) {
                        this.serverList.scroll(-this.serverList.entryHeight);
                    }
                }
            } else if (isShiftDown() && var2 == 208) {
                if (var3 < this.servers.size() - 1) {
                    this.servers.swap(var3, var3 + 1);
                    this.selectedServer++;
                    if (var3 > 0) {
                        this.serverList.scroll(this.serverList.entryHeight);
                    }
                }
            } else if (var1 == '\r') {
                this.buttonClicked((ButtonWidget)this.buttons.get(2));
            } else {
                super.keyPressed(var1, var2);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.tooltip = null;
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.serverList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, var4.translate("multiplayer.title"), this.width / 2, 20, 16777215);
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
                LanServer var2 = (LanServer)this.lanServers.get(var1);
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
            var4.write(254);
            var4.write(1);
            if (var3.read() != 255) {
                throw new IOException("Bad message");
            }

            String var5 = Packet.readString(var3, 256);
            char[] var6 = var5.toCharArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
                if (var6[var7] != 167 && var6[var7] != 0 && SharedConstants.VALID_CHAT_CHARACTERS.indexOf(var6[var7]) < 0) {
                    var6[var7] = '?';
                }
            }

            var5 = new String(var6);
            if (var5.startsWith("§") && var5.length() > 1) {
                String[] var29 = var5.substring(1).split("\u0000");
                if (MathHelper.parseInt(var29[0], 0) == 1) {
                    var0.motd = var29[3];
                    var0.protocol = MathHelper.parseInt(var29[1], var0.protocol);
                    var0.version = var29[2];
                    int var30 = MathHelper.parseInt(var29[4], 0);
                    int var31 = MathHelper.parseInt(var29[5], 0);
                    if (var30 >= 0 && var31 >= 0) {
                        var0.status = Formatting.GRAY + "" + var30 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var31;
                    } else {
                        var0.status = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var0.version = "???";
                    var0.motd = "" + Formatting.DARK_GRAY + "???";
                    var0.protocol = 67;
                    var0.status = "" + Formatting.DARK_GRAY + "???";
                }
            } else {
                String[] var28 = var5.split("§");
                Serializable var27 = var28[0];
                int var8 = -1;
                int var9 = -1;

                try {
                    var8 = Integer.parseInt(var28[1]);
                    var9 = Integer.parseInt(var28[2]);
                } catch (Exception var24) {
                }

                var0.motd = Formatting.GRAY + var27;
                if (var8 >= 0 && var9 > 0) {
                    var0.status = Formatting.GRAY + "" + var8 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var9;
                } else {
                    var0.status = "" + Formatting.DARK_GRAY + "???";
                }

                var0.version = "1.3";
                var0.protocol = 65;
            }
        } finally {
            try {
                if (var3 != null) {
                    var3.close();
                }
            } catch (Throwable var23) {
            }

            try {
                if (var4 != null) {
                    var4.close();
                }
            } catch (Throwable var22) {
            }

            try {
                if (var2 != null) {
                    var2.close();
                }
            } catch (Throwable var21) {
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

