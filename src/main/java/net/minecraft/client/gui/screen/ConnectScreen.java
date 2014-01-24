package net.minecraft.client.gui.screen;

import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.Connection;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private static final AtomicInteger connectorThreadsCount = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private Connection connection;
    private boolean aborted;
    private final Screen parent;

    public ConnectScreen(Screen var1, Minecraft var2, ServerListEntry var3) {
        this.minecraft = var2;
        this.parent = var1;
        ServerAddress var4 = ServerAddress.parse(var3.ip);
        var2.setWorld(null);
        var2.setCurrentServerEntry(var3);
        this.connect(var4.getAddress(), var4.getPort());
    }

    public ConnectScreen(Screen var1, Minecraft var2, String var3, int var4) {
        this.minecraft = var2;
        this.parent = var1;
        var2.setWorld(null);
        this.connect(var3, var4);
    }

    private void connect(String var1, int var2) {
        LOGGER.info("Connecting to " + var1 + ", " + var2);
        new ConnectScreen__04471202(this, "Server Connector #" + connectorThreadsCount.incrementAndGet(), var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else if (this.connection.getDisconnectReason() != null) {
                this.connection.getListener().onDisconnect(this.connection.getDisconnectReason());
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.aborted = true;
            if (this.connection != null) {
                this.connection.disconnect(new LiteralText("Aborted"));
            }

            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        if (this.connection == null) {
            this.drawCenteredString(this.textRenderer, I18n.translate("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
        } else {
            this.drawCenteredString(this.textRenderer, I18n.translate("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
        }

        super.render(var1, var2, var3);
    }
}

