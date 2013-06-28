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
import net.minecraft.client.class_377;
import net.minecraft.client.class_607;
import net.minecraft.client.class_608;
import net.minecraft.client.gui.screen.AddServerScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.Packet;
import net.minecraft.network.ServerAddress;
import net.minecraft.network.packet.s2c.EmptyS2CPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static int field_1182;
    private static Object field_1183 = new Object();
    private Screen parent;
    private class_377 field_1185;
    private ServerList serverList;
    private int field_1187 = -1;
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
    private int field_1199;
    private boolean initialized;
    private List field_1181 = Collections.emptyList();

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
                this.client.getLogManager().warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.field_1185 = new class_377(this);
        } else {
            this.field_1185.updateBounds(this.width, this.height, 32, this.height - 64);
        }

        this.initButtons();
    }

    public void initButtons() {
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.method_5933("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.method_5933("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.method_5933("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.method_5933("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.method_5933("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.method_5933("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.method_5933("gui.cancel")));
        boolean var1 = this.field_1187 >= 0 && this.field_1187 < this.field_1185.getEntryCount();
        this.joinButton.active = var1;
        this.editButton.active = var1;
        this.deleteButton.active = var1;
    }

    @Override
    public void tick() {
        super.tick();
        this.field_1199++;
        if (this.field_1197.method_1658()) {
            this.field_1181 = this.field_1197.method_1661();
            this.field_1197.method_1660();
        }
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        if (this.field_1198 != null) {
            this.field_1198.interrupt();
            this.field_1198 = null;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                String var2 = this.serverList.get(this.field_1187).name;
                if (var2 != null) {
                    this.deleteSelected = true;
                    String var3 = I18n.method_5933("selectServer.deleteQuestion");
                    String var4 = "'" + var2 + "' " + I18n.method_5933("selectServer.deleteWarning");
                    String var5 = I18n.method_5933("selectServer.deleteButton");
                    String var6 = I18n.method_5933("gui.cancel");
                    ConfirmScreen var7 = new ConfirmScreen(this, var3, var4, var5, var6, this.field_1187);
                    this.client.setScreen(var7);
                }
            } else if (var1.id == 1) {
                this.method_998(this.field_1187);
            } else if (var1.id == 4) {
                this.directSelected = true;
                this.client.setScreen(new DirectConnectScreen(this, this.selectedEntry = new ServerInfo(I18n.method_5933("selectServer.defaultName"), "")));
            } else if (var1.id == 3) {
                this.addSelected = true;
                this.client.setScreen(new AddServerScreen(this, this.selectedEntry = new ServerInfo(I18n.method_5933("selectServer.defaultName"), "")));
            } else if (var1.id == 7) {
                this.editSelected = true;
                ServerInfo var8 = this.serverList.get(this.field_1187);
                this.selectedEntry = new ServerInfo(var8.name, var8.address);
                this.selectedEntry.method_4280(var8.isLocal());
                this.client.setScreen(new AddServerScreen(this, this.selectedEntry));
            } else if (var1.id == 0) {
                this.client.setScreen(this.parent);
            } else if (var1.id == 8) {
                this.client.setScreen(new MultiplayerScreen(this.parent));
            } else {
                this.field_1185.buttonClicked(var1);
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (this.deleteSelected) {
            this.deleteSelected = false;
            if (var1) {
                this.serverList.remove(var2);
                this.serverList.saveFile();
                this.field_1187 = -1;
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
                this.field_1187 = -1;
            }

            this.client.setScreen(this);
        } else if (this.editSelected) {
            this.editSelected = false;
            if (var1) {
                ServerInfo var3 = this.serverList.get(this.field_1187);
                var3.name = this.selectedEntry.name;
                var3.address = this.selectedEntry.address;
                var3.method_4280(this.selectedEntry.isLocal());
                this.serverList.saveFile();
            }

            this.client.setScreen(this);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        int var3 = this.field_1187;
        if (var2 == 59) {
            this.client.options.hideServerAddress = !this.client.options.hideServerAddress;
            this.client.options.save();
        } else {
            if (hasShiftDown() && var2 == 200) {
                if (var3 > 0 && var3 < this.serverList.size()) {
                    this.serverList.swapEntries(var3, var3 - 1);
                    this.field_1187--;
                    if (var3 < this.serverList.size() - 1) {
                        this.field_1185.scroll(-this.field_1185.entryHeight);
                    }
                }
            } else if (hasShiftDown() && var2 == 208) {
                if (var3 >= 0 & var3 < this.serverList.size() - 1) {
                    this.serverList.swapEntries(var3, var3 + 1);
                    this.field_1187++;
                    if (var3 > 0) {
                        this.field_1185.scroll(this.field_1185.entryHeight);
                    }
                }
            } else if (var2 == 28) {
                this.buttonClicked((ButtonWidget)this.buttons.get(2));
            } else {
                super.keyPressed(var1, var2);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.tooltipText = null;
        this.renderBackground();
        this.field_1185.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("multiplayer.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
        if (this.tooltipText != null) {
            this.method_1004(this.tooltipText, var1, var2);
        }
    }

    private void method_998(int var1) {
        if (var1 < this.serverList.size()) {
            this.connect(this.serverList.get(var1));
        } else {
            var1 -= this.serverList.size();
            if (var1 < this.field_1181.size()) {
                ServerEntry var2 = (ServerEntry)this.field_1181.get(var1);
                this.connect(new ServerInfo(var2.getName(), var2.getAddress()));
            }
        }
    }

    private void connect(ServerInfo var1) {
        this.client.setScreen(new ConnectScreen(this, this.client, var1));
    }

    private static void method_1007(ServerInfo var0) {
        ServerAddress var1 = ServerAddress.parse(var0.address);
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
            EmptyS2CPacket var5 = new EmptyS2CPacket(73, var1.getAddress(), var1.getPort());
            var4.writeByte(var5.getPacketId());
            var5.write(var4);
            if (var3.read() != 255) {
                throw new IOException("Bad message");
            }

            String var6 = Packet.readString(var3, 256);
            char[] var7 = var6.toCharArray();

            for (int var8 = 0; var8 < var7.length; var8++) {
                if (var7[var8] != 167 && var7[var8] != 0 && SharedConstants.FONT_CHARS.indexOf(var7[var8]) < 0) {
                    var7[var8] = '?';
                }
            }

            var6 = new String(var7);
            if (var6.startsWith("§") && var6.length() > 1) {
                String[] var30 = var6.substring(1).split("\u0000");
                if (MathHelper.parseInt(var30[0], 0) == 1) {
                    var0.label = var30[3];
                    var0.protocolVersion = MathHelper.parseInt(var30[1], var0.protocolVersion);
                    var0.version = var30[2];
                    int var31 = MathHelper.parseInt(var30[4], 0);
                    int var32 = MathHelper.parseInt(var30[5], 0);
                    if (var31 >= 0 && var32 >= 0) {
                        var0.playerCountLabel = Formatting.GRAY + "" + var31 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var32;
                    } else {
                        var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var0.version = "???";
                    var0.label = "" + Formatting.DARK_GRAY + "???";
                    var0.protocolVersion = 74;
                    var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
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

                var0.label = Formatting.GRAY + var28;
                if (var9 >= 0 && var10 > 0) {
                    var0.playerCountLabel = Formatting.GRAY + "" + var9 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var10;
                } else {
                    var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
                }

                var0.version = "1.3";
                var0.protocolVersion = 72;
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

    protected void method_1004(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.textRenderer.getStringWidth(var1);
            this.fillGradient(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.textRenderer.method_956(var1, var4, var5, -1);
        }
    }
}

