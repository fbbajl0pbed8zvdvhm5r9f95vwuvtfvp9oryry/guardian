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
import net.minecraft.network.Packet;
import net.minecraft.network.ServerAddress;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static int field_1182 = 0;
    private static Object field_1183 = new Object();
    private Screen parent;
    private class_377 field_1185;
    private ServerList serverList;
    private int field_1187 = -1;
    private ButtonWidget editButton;
    private ButtonWidget joinButton;
    private ButtonWidget deleteButton;
    private boolean deleteSelected = false;
    private boolean addSelected = false;
    private boolean editSelected = false;
    private boolean directSelected = false;
    private String tooltipText = null;
    private ServerInfo selectedEntry = null;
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
            this.serverList = new ServerList(this.mc);
            this.serverList.loadFile();
            this.field_1197 = new class_608();

            try {
                this.field_1198 = new class_607(this.field_1197);
                this.field_1198.start();
            } catch (Exception var2) {
                this.mc.getLogManager().warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.field_1185 = new class_377(this);
        } else {
            this.field_1185.updateBounds(this.width, this.height, 32, this.height - 64);
        }

        this.initButtons();
    }

    public void initButtons() {
        Language var1 = Language.getInstance();
        this.buttons.add(this.editButton = new ButtonWidget(7, this.width / 2 - 154, this.height - 28, 70, 20, var1.translate("selectServer.edit")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 74, this.height - 28, 70, 20, var1.translate("selectServer.delete")));
        this.buttons.add(this.joinButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 100, 20, var1.translate("selectServer.select")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 - 50, this.height - 52, 100, 20, var1.translate("selectServer.direct")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, var1.translate("selectServer.add")));
        this.buttons.add(new ButtonWidget(8, this.width / 2 + 4, this.height - 28, 70, 20, var1.translate("selectServer.refresh")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, var1.translate("gui.cancel")));
        boolean var2 = this.field_1187 >= 0 && this.field_1187 < this.field_1185.getEntryCount();
        this.joinButton.active = var2;
        this.editButton.active = var2;
        this.deleteButton.active = var2;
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
                    Language var3 = Language.getInstance();
                    String var4 = var3.translate("selectServer.deleteQuestion");
                    String var5 = "'" + var2 + "' " + var3.translate("selectServer.deleteWarning");
                    String var6 = var3.translate("selectServer.deleteButton");
                    String var7 = var3.translate("gui.cancel");
                    ConfirmScreen var8 = new ConfirmScreen(this, var4, var5, var6, var7, this.field_1187);
                    this.mc.openScreen(var8);
                }
            } else if (var1.id == 1) {
                this.method_998(this.field_1187);
            } else if (var1.id == 4) {
                this.directSelected = true;
                this.mc.openScreen(new DirectConnectScreen(this, this.selectedEntry = new ServerInfo(CommonI18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 3) {
                this.addSelected = true;
                this.mc.openScreen(new AddServerScreen(this, this.selectedEntry = new ServerInfo(CommonI18n.translate("selectServer.defaultName"), "")));
            } else if (var1.id == 7) {
                this.editSelected = true;
                ServerInfo var9 = this.serverList.get(this.field_1187);
                this.selectedEntry = new ServerInfo(var9.name, var9.address);
                this.selectedEntry.method_4280(var9.isLocal());
                this.mc.openScreen(new AddServerScreen(this, this.selectedEntry));
            } else if (var1.id == 0) {
                this.mc.openScreen(this.parent);
            } else if (var1.id == 8) {
                this.mc.openScreen(new MultiplayerScreen(this.parent));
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

            this.mc.openScreen(this);
        } else if (this.directSelected) {
            this.directSelected = false;
            if (var1) {
                this.connect(this.selectedEntry);
            } else {
                this.mc.openScreen(this);
            }
        } else if (this.addSelected) {
            this.addSelected = false;
            if (var1) {
                this.serverList.add(this.selectedEntry);
                this.serverList.saveFile();
                this.field_1187 = -1;
            }

            this.mc.openScreen(this);
        } else if (this.editSelected) {
            this.editSelected = false;
            if (var1) {
                ServerInfo var3 = this.serverList.get(this.field_1187);
                var3.name = this.selectedEntry.name;
                var3.address = this.selectedEntry.address;
                var3.method_4280(this.selectedEntry.isLocal());
                this.serverList.saveFile();
            }

            this.mc.openScreen(this);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        int var3 = this.field_1187;
        if (var2 == 59) {
            this.mc.options.hideServerAddress = !this.mc.options.hideServerAddress;
            this.mc.options.save();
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
                if (var3 < this.serverList.size() - 1) {
                    this.serverList.swapEntries(var3, var3 + 1);
                    this.field_1187++;
                    if (var3 > 0) {
                        this.field_1185.scroll(this.field_1185.entryHeight);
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
        this.tooltipText = null;
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.field_1185.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, var4.translate("multiplayer.title"), this.width / 2, 20, 16777215);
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
        this.mc.openScreen(new ConnectScreen(this, this.mc, var1));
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
            var4.write(254);
            var4.write(1);
            if (var3.read() != 255) {
                throw new IOException("Bad message");
            }

            String var5 = Packet.getString(var3, 256);
            char[] var6 = var5.toCharArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
                if (var6[var7] != 167 && var6[var7] != 0 && SharedConstants.FONT_CHARS.indexOf(var6[var7]) < 0) {
                    var6[var7] = '?';
                }
            }

            var5 = new String(var6);
            if (var5.startsWith("§") && var5.length() > 1) {
                String[] var29 = var5.substring(1).split("\u0000");
                if (MathHelper.parseInt(var29[0], 0) == 1) {
                    var0.label = var29[3];
                    var0.protocolVersion = MathHelper.parseInt(var29[1], var0.protocolVersion);
                    var0.version = var29[2];
                    int var30 = MathHelper.parseInt(var29[4], 0);
                    int var31 = MathHelper.parseInt(var29[5], 0);
                    if (var30 >= 0 && var31 >= 0) {
                        var0.playerCountLabel = Formatting.GRAY + "" + var30 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var31;
                    } else {
                        var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
                    }
                } else {
                    var0.version = "???";
                    var0.label = "" + Formatting.DARK_GRAY + "???";
                    var0.protocolVersion = 61;
                    var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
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

                var0.label = Formatting.GRAY + var27;
                if (var8 >= 0 && var9 > 0) {
                    var0.playerCountLabel = Formatting.GRAY + "" + var8 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var9;
                } else {
                    var0.playerCountLabel = "" + Formatting.DARK_GRAY + "???";
                }

                var0.version = "1.3";
                var0.protocolVersion = 59;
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

