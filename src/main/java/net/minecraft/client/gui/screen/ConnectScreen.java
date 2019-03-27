package net.minecraft.client.gui.screen;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.Utils;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ConnectScreen extends Screen {
    private static final AtomicInteger connectorThreadsCount = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private Connection connection;
    private boolean aborted;
    private final Screen parent;
    private Text f_5736980 = new TranslatableText("connect.connecting");
    private long f_4095124 = -1L;

    public ConnectScreen(Screen screen, Minecraft minecraft, ServerListEntry serverListEntry) {
        super(NarratorChatListener.f_9799699);
        this.minecraft = minecraft;
        this.parent = screen;
        ServerAddress serverAddress = ServerAddress.parse(serverListEntry.ip);
        minecraft.m_7845933();
        minecraft.setCurrentServerEntry(serverListEntry);
        this.connect(serverAddress.getAddress(), serverAddress.getPort());
    }

    public ConnectScreen(Screen screen, Minecraft minecraft, String string, int i) {
        super(NarratorChatListener.f_9799699);
        this.minecraft = minecraft;
        this.parent = screen;
        minecraft.m_7845933();
        this.connect(string, i);
    }

    private void connect(final String string, final int i) {
        LOGGER.info("Connecting to {}, {}", string, i);
        Thread thread = new Thread("Server Connector #" + connectorThreadsCount.incrementAndGet()) {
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
                            new ClientLoginNetworkHandler(
                                ConnectScreen.this.connection,
                                ConnectScreen.this.minecraft,
                                ConnectScreen.this.parent,
                                text -> ConnectScreen.this.m_0979523(text)
                            )
                        );
                    ConnectScreen.this.connection.send(new HandshakeC2SPacket(string, i, NetworkProtocol.LOGIN));
                    ConnectScreen.this.connection.send(new HelloC2SPacket(ConnectScreen.this.minecraft.getSession().getProfile()));
                } catch (UnknownHostException unknownHostException) {
                    if (ConnectScreen.this.aborted) {
                        return;
                    }

                    ConnectScreen.LOGGER.error("Couldn't connect to server", unknownHostException);
                    ConnectScreen.this.minecraft
                        .execute(
                            () -> ConnectScreen.this.minecraft
                                .openScreen(
                                    new DisconnectedScreen(
                                        ConnectScreen.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host")
                                    )
                                )
                        );
                } catch (Exception exception) {
                    if (ConnectScreen.this.aborted) {
                        return;
                    }

                    ConnectScreen.LOGGER.error("Couldn't connect to server", exception);
                    String stringx = inetAddress == null ? exception.toString() : exception.toString().replaceAll(inetAddress + ":" + i, "");
                    ConnectScreen.this.minecraft
                        .execute(
                            () -> ConnectScreen.this.minecraft
                                .openScreen(
                                    new DisconnectedScreen(
                                        ConnectScreen.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", string)
                                    )
                                )
                        );
                }
            }
        };
        thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        thread.start();
    }

    private void m_0979523(Text text) {
        this.f_5736980 = text;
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
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        this.addButton(new C_0818095(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20, I18n.translate("gui.cancel"), c_0818095 -> {
            this.aborted = true;
            if (this.connection != null) {
                this.connection.disconnect(new TranslatableText("connect.aborted"));
            }

            this.minecraft.openScreen(this.parent);
        }));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        long l = Utils.getTimeMillis();
        if (l - this.f_4095124 > 2000L) {
            this.f_4095124 = l;
            NarratorChatListener.INSTANCE.m_5113231(new TranslatableText("narrator.joining").getString());
        }

        this.drawCenteredString(this.font, this.f_5736980.getFormattedString(), this.width / 2, this.height / 2 - 50, 16777215);
        super.render(i, j, f);
    }
}

