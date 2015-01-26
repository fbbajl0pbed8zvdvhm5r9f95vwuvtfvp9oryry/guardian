package net.minecraft.realms;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.ServerStatus;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerStatusPinger {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

    public void pingServer(final String string, final RealmsServerPing realmsServerPing) throws UnknownHostException {
        if (string != null && !string.startsWith("0.0.0.0") && !string.isEmpty()) {
            RealmsServerAddress realmsServerAddress = RealmsServerAddress.parseString(string);
            final Connection connection = Connection.connect(InetAddress.getByName(realmsServerAddress.getHost()), realmsServerAddress.getPort(), false);
            this.connections.add(connection);
            connection.setListener(
                new ClientQueryPacketHandler() {
                    private boolean f_8915524 = false;

                    @Override
                    public void handleServerStatus(ServerStatusS2CPacket serverStatusS2CPacket) {
                        ServerStatus serverStatus = serverStatusS2CPacket.getServerStatus();
                        if (serverStatus.getPlayers() != null) {
                            realmsServerPing.nrOfPlayers = String.valueOf(serverStatus.getPlayers().getOnline());
                            if (ArrayUtils.isNotEmpty(serverStatus.getPlayers().get())) {
                                StringBuilder stringBuilder = new StringBuilder();

                                for (GameProfile gameProfile : serverStatus.getPlayers().get()) {
                                    if (stringBuilder.length() > 0) {
                                        stringBuilder.append("\n");
                                    }

                                    stringBuilder.append(gameProfile.getName());
                                }

                                if (serverStatus.getPlayers().get().length < serverStatus.getPlayers().getOnline()) {
                                    if (stringBuilder.length() > 0) {
                                        stringBuilder.append("\n");
                                    }

                                    stringBuilder.append("... and ")
                                        .append(serverStatus.getPlayers().getOnline() - serverStatus.getPlayers().get().length)
                                        .append(" more ...");
                                }

                                realmsServerPing.playerList = stringBuilder.toString();
                            }
                        } else {
                            realmsServerPing.playerList = "";
                        }

                        connection.send(new PingC2SPacket(Realms.currentTimeMillis()));
                        this.f_8915524 = true;
                    }

                    @Override
                    public void handlePing(PingS2CPacket pingS2CPacket) {
                        connection.disconnect(new LiteralText("Finished"));
                    }

                    @Override
                    public void onDisconnect(Text text) {
                        if (!this.f_8915524) {
                            RealmsServerStatusPinger.LOGGER.error("Can't ping " + string + ": " + text.getString());
                        }
                    }
                }
            );

            try {
                connection.send(
                    new HandshakeC2SPacket(
                        RealmsSharedConstants.NETWORK_PROTOCOL_VERSION, realmsServerAddress.getHost(), realmsServerAddress.getPort(), NetworkProtocol.STATUS
                    )
                );
                connection.send(new ServerStatusC2SPacket());
            } catch (Throwable throwable) {
                LOGGER.error(throwable);
            }
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();

            while (iterator.hasNext()) {
                Connection connection = iterator.next();
                if (connection.isConnected()) {
                    connection.tick();
                } else {
                    iterator.remove();
                    connection.handleDisconnection();
                }
            }
        }
    }

    public void removeAll() {
        synchronized (this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();

            while (iterator.hasNext()) {
                Connection connection = iterator.next();
                if (connection.isConnected()) {
                    iterator.remove();
                    connection.disconnect(new LiteralText("Cancelled"));
                }
            }
        }
    }
}

