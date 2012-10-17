package net.minecraft.client.gui.screen.multiplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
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
                System.out.println("Unable to start LAN server detection: " + var2.getMessage());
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
        this.minecraft.openScreen(new ConnectScreen(this.minecraft, var1));
    }

    private void poll(ServerListEntry var1) {
        ServerAddress var2 = ServerAddress.parse(var1.ip);
        Socket var3 = null;
        DataInputStream var4 = null;
        DataOutputStream var5 = null;

        try {
            var3 = new Socket();
            var3.setSoTimeout(3000);
            var3.setTcpNoDelay(true);
            var3.setTrafficClass(18);
            var3.connect(new InetSocketAddress(var2.getAddress(), var2.getPort()), 3000);
            var4 = new DataInputStream(var3.getInputStream());
            var5 = new DataOutputStream(var3.getOutputStream());
            var5.write(254);
            if (var4.read() != 255) {
                throw new IOException("Bad message");
            }

            String var6 = Packet.readString(var4, 256);
            char[] var7 = var6.toCharArray();

            for (int var8 = 0; var8 < var7.length; var8++) {
                if (var7[var8] != 167 && SharedConstants.VALID_CHAT_CHARACTERS.indexOf(var7[var8]) < 0) {
                    var7[var8] = '?';
                }
            }

            var6 = new String(var7);
            String[] var29 = var6.split("§");
            var6 = var29[0];
            int var9 = -1;
            int var10 = -1;

            try {
                var9 = Integer.parseInt(var29[1]);
                var10 = Integer.parseInt(var29[2]);
            } catch (Exception var25) {
            }

            var1.motd = "§7" + var6;
            if (var9 >= 0 && var10 > 0) {
                var1.status = "§7" + var9 + "§8/§7" + var10;
            } else {
                var1.status = "§8???";
            }
        } finally {
            try {
                if (var4 != null) {
                    var4.close();
                }
            } catch (Throwable var24) {
            }

            try {
                if (var5 != null) {
                    var5.close();
                }
            } catch (Throwable var23) {
            }

            try {
                if (var3 != null) {
                    var3.close();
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

