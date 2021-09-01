package net.minecraft.server.chase;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.channels.ClosedByInterruptException;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChaseServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final int serverPort;
    private final PlayerList playerList;
    private final int broadcastIntervalMs;
    private boolean wantsToRun = false;
    private ServerSocket serverSocket;

    public ChaseServer(int i, PlayerList playerList, int j) {
        this.serverPort = i;
        this.playerList = playerList;
        this.broadcastIntervalMs = j;
    }

    public void start() throws IOException {
        if (this.serverSocket != null && !this.serverSocket.isClosed()) {
            LOGGER.warn("Remote control server was asked to start, but it is already running. Will ignore.");
        } else {
            this.wantsToRun = true;
            this.serverSocket = new ServerSocket(this.serverPort);
            new Thread(this::runServer).start();
        }
    }

    public void stop() {
        this.wantsToRun = false;
        if (this.serverSocket != null) {
            try {
                this.serverSocket.close();
            } catch (IOException iOException) {
                LOGGER.error("Failed to close remote control server socket", iOException);
            }

            this.serverSocket = null;
        }
    }

    public void runServer() {
        try {
            while (this.wantsToRun) {
                LOGGER.info("Remote control server is listening for connections on port " + this.serverPort);
                Socket socket = this.serverSocket.accept();
                LOGGER.info("Remote control server received client connection on port " + socket.getPort());
                new Thread(() -> this.runClientHandler(socket)).start();
            }
        } catch (ClosedByInterruptException closedByInterruptException) {
            if (this.wantsToRun) {
                LOGGER.info("Remote control server closed by interrupt");
            }
        } catch (IOException iOException3) {
            if (this.wantsToRun) {
                LOGGER.error("Remote control server closed because of an IO exception", iOException3);
            }
        } finally {
            if (this.serverSocket != null && !this.serverSocket.isClosed()) {
                try {
                    this.serverSocket.close();
                } catch (IOException iOException5) {
                    LOGGER.warn("Failed to close remote control server socket", iOException5);
                }
            }
        }

        LOGGER.info("Remote control server is now stopped");
        this.wantsToRun = false;
    }

    private void runClientHandler(Socket socket) {
        try {
            DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream());

            while (this.wantsToRun) {
                Thread.sleep(this.broadcastIntervalMs);
                this.sendPlayerPosition(dataOutputStream);
            }
        } catch (InterruptedException interruptedException) {
            LOGGER.info("Remote control client broadcast socket was interrupted and will be closed");
        } catch (IOException iOException3) {
            LOGGER.info("Remote control client broadcast socket got an IO exception and will be closed", iOException3);
        } finally {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException iOException5) {
                LOGGER.warn("Failed to close remote control client socket", iOException5);
            }
        }

        LOGGER.info("Closed connection to remote control client");
    }

    private void sendPlayerPosition(DataOutputStream dataOutputStream) throws IOException {
        List<ServerPlayer> list = this.playerList.getPlayers();
        if (!list.isEmpty()) {
            ServerPlayer serverPlayer = list.get(0);
            String string = String.format(
                Locale.ROOT,
                "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f",
                serverPlayer.level.dimension().location(),
                serverPlayer.getX(),
                serverPlayer.getY(),
                serverPlayer.getZ(),
                serverPlayer.getYRot(),
                serverPlayer.getXRot()
            );
            dataOutputStream.writeUTF(string);
        }
    }
}

