package net.minecraft.server.chase;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.ClosedByInterruptException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.server.commands.ChaseCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChaseServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String serverBindAddress;
    private final int serverPort;
    private final PlayerList playerList;
    private final int broadcastIntervalMs;
    private volatile boolean wantsToRun;
    @Nullable
    private ServerSocket serverSocket;
    private final CopyOnWriteArrayList<Socket> clientSockets = new CopyOnWriteArrayList();

    public ChaseServer(String string, int i, PlayerList playerList, int j) {
        this.serverBindAddress = string;
        this.serverPort = i;
        this.playerList = playerList;
        this.broadcastIntervalMs = j;
    }

    public void start() throws IOException {
        if (this.serverSocket != null && !this.serverSocket.isClosed()) {
            LOGGER.warn("Remote control server was asked to start, but it is already running. Will ignore.");
        } else {
            this.wantsToRun = true;
            this.serverSocket = new ServerSocket(this.serverPort, 50, InetAddress.getByName(this.serverBindAddress));
            Thread thread = new Thread(this::runAcceptor, "chase-server-acceptor");
            thread.setDaemon(true);
            thread.start();
            Thread thread2 = new Thread(this::runSender, "chase-server-sender");
            thread2.setDaemon(true);
            thread2.start();
        }
    }

    private void runSender() {
        PlayerPosition playerPosition = null;

        while(this.wantsToRun) {
            if (!this.clientSockets.isEmpty()) {
                PlayerPosition playerPosition2 = this.getPlayerPosition();
                if (playerPosition2 != null && !playerPosition2.equals(playerPosition)) {
                    playerPosition = playerPosition2;
                    byte[] bs = playerPosition2.format().getBytes(StandardCharsets.US_ASCII);
                    Iterator var4 = this.clientSockets.iterator();

                    while(var4.hasNext()) {
                        Socket socket = (Socket)var4.next();
                        if (!socket.isClosed()) {
                            Util.ioPool().submit(() -> {
                                try {
                                    OutputStream outputStream = socket.getOutputStream();
                                    outputStream.write(bs);
                                    outputStream.flush();
                                } catch (IOException var3) {
                                    LOGGER.info((String)"Remote control client socket got an IO exception and will be closed", (Throwable)var3);
                                    IOUtils.closeQuietly(socket);
                                }

                            });
                        }
                    }
                }

                List<Socket> list = (List)this.clientSockets.stream().filter(Socket::isClosed).collect(Collectors.toList());
                this.clientSockets.removeAll(list);
            }

            if (this.wantsToRun) {
                try {
                    Thread.sleep((long)this.broadcastIntervalMs);
                } catch (InterruptedException var6) {
                }
            }
        }

    }

    public void stop() {
        this.wantsToRun = false;
        IOUtils.closeQuietly(this.serverSocket);
        this.serverSocket = null;
    }

    private void runAcceptor() {
        while(true) {
            try {
                if (this.wantsToRun) {
                    if (this.serverSocket != null) {
                        LOGGER.info((String)"Remote control server is listening for connections on port {}", (Object)this.serverPort);
                        Socket socket = this.serverSocket.accept();
                        LOGGER.info((String)"Remote control server received client connection on port {}", (Object)socket.getPort());
                        this.clientSockets.add(socket);
                    }
                    continue;
                }
            } catch (ClosedByInterruptException var6) {
                if (this.wantsToRun) {
                    LOGGER.info("Remote control server closed by interrupt");
                }
            } catch (IOException var7) {
                if (this.wantsToRun) {
                    LOGGER.error((String)"Remote control server closed because of an IO exception", (Throwable)var7);
                }
            } finally {
                IOUtils.closeQuietly(this.serverSocket);
            }

            LOGGER.info("Remote control server is now stopped");
            this.wantsToRun = false;
            return;
        }
    }

    @Nullable
    private PlayerPosition getPlayerPosition() {
        List<ServerPlayer> list = this.playerList.getPlayers();
        if (list.isEmpty()) {
            return null;
        } else {
            ServerPlayer serverPlayer = (ServerPlayer)list.get(0);
            String string = (String)ChaseCommand.DIMENSION_NAMES.inverse().get(serverPlayer.getLevel().dimension());
            return string == null ? null : new PlayerPosition(string, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), serverPlayer.getYRot(), serverPlayer.getXRot());
        }
    }

    private static record PlayerPosition(String dimensionName, double x, double y, double z, float yRot, float xRot) {
        PlayerPosition(String string, double d, double e, double f, float g, float h) {
            this.dimensionName = string;
            this.x = d;
            this.y = e;
            this.z = f;
            this.yRot = g;
            this.xRot = h;
        }

        String format() {
            return String.format(Locale.ROOT, "t %s %.2f %.2f %.2f %.2f %.2f\n", this.dimensionName, this.x, this.y, this.z, this.yRot, this.xRot);
        }

        public String dimensionName() {
            return this.dimensionName;
        }

        public double x() {
            return this.x;
        }

        public double y() {
            return this.y;
        }

        public double z() {
            return this.z;
        }

        public float yRot() {
            return this.yRot;
        }

        public float xRot() {
            return this.xRot;
        }
    }
}

