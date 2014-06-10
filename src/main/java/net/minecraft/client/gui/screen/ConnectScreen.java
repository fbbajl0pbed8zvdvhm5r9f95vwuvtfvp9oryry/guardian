package net.minecraft.client.gui.screen;

import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1812;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.ServerAddress;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private static final AtomicInteger CONNECTOR_THREADS_COUNT = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private ClientConnection connection;
    private boolean connectingCancelled;
    private final Screen parent;

    public ConnectScreen(Screen var1, MinecraftClient var2, ServerInfo var3) {
        this.client = var2;
        this.parent = var1;
        ServerAddress var4 = ServerAddress.parse(var3.address);
        var2.connect(null);
        var2.setCurrentServerEntry(var3);
        this.connect(var4.getAddress(), var4.getPort());
    }

    public ConnectScreen(Screen var1, MinecraftClient var2, String var3, int var4) {
        this.client = var2;
        this.parent = var1;
        var2.connect(null);
        this.connect(var3, var4);
    }

    private void connect(String var1, int var2) {
        LOGGER.info("Connecting to " + var1 + ", " + var2);
        new class_1812(this, "Server Connector #" + CONNECTOR_THREADS_COUNT.incrementAndGet(), var1, var2).start();
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            if (this.connection.isOpen()) {
                this.connection.tick();
            } else if (this.connection.getDisconnectReason() != null) {
                this.connection.getPacketListener().onDisconnected(this.connection.getDisconnectReason());
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 2 + 50, I18n.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.connectingCancelled = true;
            if (this.connection != null) {
                this.connection.disconnect(new LiteralText("Aborted"));
            }

            this.client.setScreen(this.parent);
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

