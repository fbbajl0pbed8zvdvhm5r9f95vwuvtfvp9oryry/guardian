package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.AddServerScreen;
import net.minecraft.client.network.LanServerEntry;
import net.minecraft.client.network.LanServerQueryManager;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01160569;
import net.minecraft.unmapped.C_01559903;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MultiplayerServerListPinger pinger = new MultiplayerServerListPinger();
    private final Screen parent;
    protected C_01160569 serverList;
    private ServerList servers;
    private C_01559903 editButton;
    private C_01559903 joinButton;
    private C_01559903 deleteButton;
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
        super(new TranslatableText("multiplayer.title"));
        this.parent = screen;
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

            this.serverList = new C_01160569(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
            this.serverList.m_83535410(this.servers);
        }

        this.children.add(this.serverList);
        this.joinButton = this.addButton(
            new C_01559903(this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("selectServer.select"), c_01559903 -> this.connect())
        );
        this.addButton(new C_01559903(this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("selectServer.direct"), c_01559903 -> {
            this.serverOpen = true;
            this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
            this.minecraft.openScreen(new DirectConnectScreen(this, this.newServer));
        }));
        this.addButton(new C_01559903(this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.translate("selectServer.add"), c_01559903 -> {
            this.addServerDialogOpen = true;
            this.newServer = new ServerListEntry(I18n.translate("selectServer.defaultName"), "", false);
            this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
        }));
        this.editButton = this.addButton(new C_01559903(this.width / 2 - 154, this.height - 28, 70, 20, I18n.translate("selectServer.edit"), c_01559903 -> {
            C_01160569.C_41899503 c_41899503 = this.serverList.getSelected();
            this.editServerDialogOpen = true;
            if (c_41899503 instanceof C_01160569.C_11290404) {
                ServerListEntry serverListEntry = ((C_01160569.C_11290404)c_41899503).m_03254766();
                this.newServer = new ServerListEntry(serverListEntry.name, serverListEntry.ip, false);
                this.newServer.set(serverListEntry);
                this.minecraft.openScreen(new AddServerScreen(this, this.newServer));
            }
        }));
        this.deleteButton = this.addButton(new C_01559903(this.width / 2 - 74, this.height - 28, 70, 20, I18n.translate("selectServer.delete"), c_01559903 -> {
            C_01160569.C_41899503 c_41899503 = this.serverList.getSelected();
            if (c_41899503 instanceof C_01160569.C_11290404) {
                String string = ((C_01160569.C_11290404)c_41899503).m_03254766().name;
                if (string != null) {
                    this.deleteServerConfirmationDialogOpen = true;
                    Text text = new TranslatableText("selectServer.deleteQuestion");
                    Text text2 = new TranslatableText("selectServer.deleteWarning", string);
                    String string2 = I18n.translate("selectServer.deleteButton");
                    String string3 = I18n.translate("gui.cancel");
                    this.minecraft.openScreen(new ConfirmScreen(this, text, text2, string2, string3, 0));
                }
            }
        }));
        this.addButton(new C_01559903(this.width / 2 + 4, this.height - 28, 70, 20, I18n.translate("selectServer.refresh"), c_01559903 -> this.refresh()));
        this.addButton(
            new C_01559903(
                this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.translate("gui.cancel"), c_01559903 -> this.minecraft.openScreen(this.parent)
            )
        );
        this.m_80491012();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lanServerList.needsUpdate()) {
            List<LanServerEntry> list = this.lanServerList.getServers();
            this.lanServerList.markClean();
            this.serverList.m_81156435(list);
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
        if (this.deleteServerConfirmationDialogOpen) {
            this.deleteServerConfirmationDialogOpen = false;
            C_01160569.C_41899503 c_41899503 = this.serverList.getSelected();
            if (bl && c_41899503 instanceof C_01160569.C_11290404) {
                this.servers.remove(((C_01160569.C_11290404)c_41899503).m_03254766());
                this.servers.save();
                this.serverList.m_00450059(null);
                this.serverList.m_83535410(this.servers);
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
                this.serverList.m_00450059(null);
                this.serverList.m_83535410(this.servers);
            }

            this.minecraft.openScreen(this);
        } else if (this.editServerDialogOpen) {
            this.editServerDialogOpen = false;
            C_01160569.C_41899503 c_418995032 = this.serverList.getSelected();
            if (bl && c_418995032 instanceof C_01160569.C_11290404) {
                ServerListEntry serverListEntry = ((C_01160569.C_11290404)c_418995032).m_03254766();
                serverListEntry.name = this.newServer.name;
                serverListEntry.ip = this.newServer.ip;
                serverListEntry.set(this.newServer);
                this.servers.save();
                this.serverList.m_83535410(this.servers);
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        }

        if (i == 294) {
            this.refresh();
            return true;
        }

        if (this.serverList.getSelected() == null || i != 257 && i != 335) {
            return false;
        }

        this.connect();
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.tooltip = null;
        this.renderBackground();
        this.serverList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, 16777215);
        super.render(i, j, f);
        if (this.tooltip != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltip)), i, j);
        }
    }

    public void connect() {
        C_01160569.C_41899503 c_41899503 = this.serverList.getSelected();
        if (c_41899503 instanceof C_01160569.C_11290404) {
            this.connect(((C_01160569.C_11290404)c_41899503).m_03254766());
        } else if (c_41899503 instanceof C_01160569.C_27246215) {
            LanServerEntry lanServerEntry = ((C_01160569.C_27246215)c_41899503).m_88081439();
            this.connect(new ServerListEntry(lanServerEntry.getMotd(), lanServerEntry.getAddress(), true));
        }
    }

    private void connect(ServerListEntry serverListEntry) {
        this.minecraft.openScreen(new ConnectScreen(this, this.minecraft, serverListEntry));
    }

    public void m_73467345(C_01160569.C_41899503 c_41899503) {
        this.serverList.m_00450059(c_41899503);
        this.m_80491012();
    }

    protected void m_80491012() {
        this.joinButton.active = false;
        this.editButton.active = false;
        this.deleteButton.active = false;
        C_01160569.C_41899503 c_41899503 = this.serverList.getSelected();
        if (c_41899503 != null && !(c_41899503 instanceof C_01160569.C_02138593)) {
            this.joinButton.active = true;
            if (c_41899503 instanceof C_01160569.C_11290404) {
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
}

