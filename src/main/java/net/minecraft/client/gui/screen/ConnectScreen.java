package net.minecraft.client.gui.screen;

import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private static final AtomicInteger connectorThreadsCount = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private Connection connection;
    private boolean aborted;
    private final Screen parent;

    public ConnectScreen(Screen screen, Minecraft minecraft, ServerListEntry serverListEntry) {
        this.minecraft = minecraft;
        this.parent = screen;
        ServerAddress serverAddress = ServerAddress.parse(serverListEntry.ip);
        minecraft.setWorld(null);
        minecraft.setCurrentServerEntry(serverListEntry);
        this.connect(serverAddress.getAddress(), serverAddress.getPort());
    }

    public ConnectScreen(Screen screen, Minecraft minecraft, String string, int i) {
        this.minecraft = minecraft;
        this.parent = screen;
        minecraft.setWorld(null);
        this.connect(string, i);
    }

    private void connect(final String string, final int i) {
        LOGGER.info("Connecting to " + string + ", " + i);
        if (this.minecraft.m_04230098(string)) {
            new Thread(
                    new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Thread.sleep(100L);
                                Exception exception = new SocketException("Network is unreachable");
                                ConnectScreen.LOGGER.error("Couldn't connect to server", exception);
                                ConnectScreen.this.minecraft
                                    .openScreen(
                                        new DisconnectedScreen(
                                            ConnectScreen.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", exception.toString())
                                        )
                                    );
                            } catch (InterruptedException var2) {
                            }
                        }
                    }
                )
                .start();
        } else {
            (new Thread("Server Connector #" + connectorThreadsCount.incrementAndGet()) {
                    @Override
                    public void run() {
                        InetAddress inetAddress = null;

                        try {
                            if (ConnectScreen.this.aborted) {
                                return;
                            }

                            inetAddress = InetAddress.getByName(string);
                            ConnectScreen.this.connection = Connection.connect(inetAddress, i, ConnectScreen.this.minecraft.options.shouldUseNativeTransport());
                            ConnectScreen.this.connection
                                .setListener(
                                    new ClientLoginNetworkHandler(ConnectScreen.this.connection, ConnectScreen.this.minecraft, ConnectScreen.this.parent)
                                );
                            ConnectScreen.this.connection.send(new HandshakeC2SPacket(110, string, i, NetworkProtocol.LOGIN));
                            ConnectScreen.this.connection.send(new HelloC2SPacket(ConnectScreen.this.minecraft.getSession().getProfile()));
                        } catch (UnknownHostException unknownHostException) {
                            if (ConnectScreen.this.aborted) {
                                return;
                            }

                            ConnectScreen.LOGGER.error("Couldn't connect to server", unknownHostException);
                            ConnectScreen.this.minecraft
                                .openScreen(
                                    new DisconnectedScreen(
                                        ConnectScreen.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host")
                                    )
                                );
                        } catch (Exception exception) {
                            if (ConnectScreen.this.aborted) {
                                return;
                            }

                            ConnectScreen.LOGGER.error("Couldn't connect to server", exception);
                            String string = exception.toString();
                            if (inetAddress != null) {
                                String string2 = inetAddress.toString() + ":" + i;
                                string = string.replaceAll(string2, "");
                            }

                            ConnectScreen.this.minecraft
                                .openScreen(
                                    new DisconnectedScreen(
                                        ConnectScreen.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", string)
                                    )
                                );
                        }
                    }
                })
                .start();
        }
    }

    @Override
    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else {
                this.connection.handleDisconnection();
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")));
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 0) {
            this.aborted = true;
            if (this.connection != null) {
                this.connection.disconnect(new LiteralText("Aborted"));
            }

            this.minecraft.openScreen(this.parent);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.connection == null) {
            this.drawCenteredString(this.textRenderer, I18n.translate("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
        } else {
            this.drawCenteredString(this.textRenderer, I18n.translate("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
        }

        super.render(i, j, f);
    }
}

