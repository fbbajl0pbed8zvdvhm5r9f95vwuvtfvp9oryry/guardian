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
    private final RealmsScreen parent;
    private volatile boolean f_67914025;
    private Connection f_38654614;

    public RealmsConnect(RealmsScreen realmsScreen) {
        this.parent = realmsScreen;
    }

    public void m_77061342(final String string, final int i) {
        Realms.setConnectedToRealms(true);
        Realms.m_58352341(Realms.m_59894250("mco.connect.success"));
        (new Thread("Realms-connect-task") {
                @Override
                public void run() {
                    InetAddress inetAddress = null;

                    try {
                        inetAddress = InetAddress.getByName(string);
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.this.f_38654614 = Connection.connect(inetAddress, i, Minecraft.getInstance().options.shouldUseNativeTransport());
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.this.f_38654614
                            .setListener(
                                new ClientLoginNetworkHandler(
                                    RealmsConnect.this.f_38654614, Minecraft.getInstance(), RealmsConnect.this.parent.getWrapped(), text -> {}
                                )
                            );
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.this.f_38654614.send(new HandshakeC2SPacket(string, i, NetworkProtocol.LOGIN));
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.this.f_38654614.send(new HelloC2SPacket(Minecraft.getInstance().getSession().getProfile()));
                    } catch (UnknownHostException unknownHostException) {
                        Realms.removeServerPack();
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.LOGGER.error("Couldn't connect to world", unknownHostException);
                        Realms.setScreen(
                            new DisconnectedRealmsScreen(
                                RealmsConnect.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host '" + string + "'")
                            )
                        );
                    } catch (Exception exception) {
                        Realms.removeServerPack();
                        if (RealmsConnect.this.f_67914025) {
                            return;
                        }

                        RealmsConnect.LOGGER.error("Couldn't connect to world", exception);
                        String stringx = exception.toString();
                        if (inetAddress != null) {
                            String string2 = inetAddress + ":" + i;
                            stringx = stringx.replaceAll(string2, "");
                        }

                        Realms.setScreen(
                            new DisconnectedRealmsScreen(RealmsConnect.this.parent, "connect.failed", new TranslatableText("disconnect.genericReason", stringx))
                        );
                    }
                }
            })
            .start();
    }

    public void m_36474219() {
        this.f_67914025 = true;
        if (this.f_38654614 != null && this.f_38654614.isConnected()) {
            this.f_38654614.disconnect(new TranslatableText("disconnect.genericReason"));
            this.f_38654614.handleDisconnection();
        }
    }

    public void m_10117575() {
        if (this.f_38654614 != null) {
            if (this.f_38654614.isConnected()) {
                this.f_38654614.tick();
            } else {
                this.f_38654614.handleDisconnection();
            }
        }
    }
}

