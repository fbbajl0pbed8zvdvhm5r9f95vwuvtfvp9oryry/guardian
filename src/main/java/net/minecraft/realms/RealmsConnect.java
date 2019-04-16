package net.minecraft.realms;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsConnect {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RealmsScreen onlineScreen;
    private volatile boolean aborted;
    private Connection connection;

    public RealmsConnect(RealmsScreen realmsScreen) {
        this.onlineScreen = realmsScreen;
    }

    public void connect(final String string, final int i) {
        Realms.setConnectedToRealms(true);
        Realms.narrateNow(Realms.getLocalizedString("mco.connect.success"));
        (new Thread("Realms-connect-task") {
                @Override
                public void run() {
                    InetAddress inetAddress = null;

                    try {
                        inetAddress = InetAddress.getByName(string);
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.this.connection = Connection.connect(inetAddress, i, Minecraft.getInstance().options.shouldUseNativeTransport());
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.this.connection
                            .setListener(
                                new ClientLoginNetworkHandler(
                                    RealmsConnect.this.connection, Minecraft.getInstance(), RealmsConnect.this.onlineScreen.getProxy(), text -> {}
                                )
                            );
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.this.connection.send(new HandshakeC2SPacket(string, i, NetworkProtocol.LOGIN));
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.this.connection.send(new HelloC2SPacket(Minecraft.getInstance().getSession().getProfile()));
                    } catch (UnknownHostException unknownHostException) {
                        Realms.clearResourcePack();
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.LOGGER.error("Couldn't connect to world", unknownHostException);
                        Realms.setScreen(
                            new DisconnectedRealmsScreen(
                                RealmsConnect.this.onlineScreen,
                                "connect.failed",
                                new TranslatableText("disconnect.genericReason", "Unknown host '" + string + "'")
                            )
                        );
                    } catch (Exception exception) {
                        Realms.clearResourcePack();
                        if (RealmsConnect.this.aborted) {
                            return;
                        }

                        RealmsConnect.LOGGER.error("Couldn't connect to world", exception);
                        String stringx = exception.toString();
                        if (inetAddress != null) {
                            String string2 = inetAddress + ":" + i;
                            stringx = stringx.replaceAll(string2, "");
                        }

                        Realms.setScreen(
                            new DisconnectedRealmsScreen(
                                RealmsConnect.this.onlineScreen, "connect.failed", new TranslatableText("disconnect.genericReason", stringx)
                            )
                        );
                    }
                }
            })
            .start();
    }

    public void abort() {
        this.aborted = true;
        if (this.connection != null && this.connection.isConnected()) {
            this.connection.disconnect(new TranslatableText("disconnect.genericReason"));
            this.connection.handleDisconnection();
        }
    }

    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else {
                this.connection.handleDisconnection();
            }
        }
    }
}

