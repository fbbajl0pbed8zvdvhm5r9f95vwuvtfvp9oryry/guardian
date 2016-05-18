package net.minecraft.server.rcon;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServerAccess;

@Environment(EnvType.SERVER)
public class RconServer extends RconBase {
    private int port;
    private final int serverPort;
    private String serverIp;
    private ServerSocket listener;
    private final String password;
    private Map<SocketAddress, RconClient> clients;

    public RconServer(DedicatedServerAccess dedicatedServerAccess) {
        super(dedicatedServerAccess, "RCON Listener");
        this.port = dedicatedServerAccess.getIntProperty("rcon.port", 0);
        this.password = dedicatedServerAccess.getStringProperty("rcon.password", "");
        this.serverIp = dedicatedServerAccess.getIp();
        this.serverPort = dedicatedServerAccess.getPort();
        if (0 == this.port) {
            this.port = this.serverPort + 10;
            this.info("Setting default rcon port to " + this.port);
            dedicatedServerAccess.setProperty("rcon.port", this.port);
            if (this.password.isEmpty()) {
                dedicatedServerAccess.setProperty("rcon.password", "");
            }

            dedicatedServerAccess.saveProperties();
        }

        if (this.serverIp.isEmpty()) {
            this.serverIp = "0.0.0.0";
        }

        this.clearClients();
        this.listener = null;
    }

    private void clearClients() {
        this.clients = Maps.newHashMap();
    }

    private void removeStoppedClients() {
        Iterator<Entry<SocketAddress, RconClient>> iterator = this.clients.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<SocketAddress, RconClient> entry = iterator.next();
            if (!entry.getValue().isRunning()) {
                iterator.remove();
            }
        }
    }

    @Override
    public void run() {
        this.info("RCON running on " + this.serverIp + ":" + this.port);

        try {
            while (this.running) {
                try {
                    Socket socket = this.listener.accept();
                    socket.setSoTimeout(500);
                    RconClient rconClient = new RconClient(this.server, socket);
                    rconClient.start();
                    this.clients.put(socket.getRemoteSocketAddress(), rconClient);
                    this.removeStoppedClients();
                } catch (SocketTimeoutException socketTimeoutException) {
                    this.removeStoppedClients();
                } catch (IOException iOException) {
                    if (this.running) {
                        this.info("IO: " + iOException.getMessage());
                    }
                }
            }
        } finally {
            this.closeSocket(this.listener);
        }
    }

    @Override
    public void start() {
        if (this.password.isEmpty()) {
            this.warn("No rcon password set in '" + this.server.getPropertiesFilePath() + "', rcon disabled!");
        } else if (0 >= this.port || 65535 < this.port) {
            this.warn("Invalid rcon port " + this.port + " found in '" + this.server.getPropertiesFilePath() + "', rcon disabled!");
        } else if (!this.running) {
            try {
                this.listener = new ServerSocket(this.port, 0, InetAddress.getByName(this.serverIp));
                this.listener.setSoTimeout(500);
                super.start();
            } catch (IOException iOException) {
                this.warn("Unable to initialise rcon on " + this.serverIp + ":" + this.port + " : " + iOException.getMessage());
            }
        }
    }
}

