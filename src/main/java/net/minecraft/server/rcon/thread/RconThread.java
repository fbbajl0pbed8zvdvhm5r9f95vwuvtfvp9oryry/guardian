package net.minecraft.server.rcon.thread;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.dedicated.DedicatedServerProperties;

public class RconThread extends GenericThread {
    private final int port;
    private String serverIp;
    private ServerSocket socket;
    private final String rconPassword;
    private Map<SocketAddress, RconClient> clients;

    public RconThread(ServerInterface serverInterface) {
        super(serverInterface, "RCON Listener");
        DedicatedServerProperties dedicatedServerProperties = serverInterface.getProperties();
        this.port = dedicatedServerProperties.rconPort;
        this.rconPassword = dedicatedServerProperties.rconPassword;
        this.serverIp = serverInterface.getServerIp();
        if (this.serverIp.isEmpty()) {
            this.serverIp = "0.0.0.0";
        }

        this.initClients();
        this.socket = null;
    }

    private void initClients() {
        this.clients = Maps.newHashMap();
    }

    private void clearClients() {
        Iterator<Map.Entry<SocketAddress, RconClient>> iterator = this.clients.entrySet().iterator();

        while(iterator.hasNext()) {
            Map.Entry<SocketAddress, RconClient> entry = (Map.Entry)iterator.next();
            if (!((RconClient)entry.getValue()).isRunning()) {
                iterator.remove();
            }
        }

    }

    public void run() {
        this.info("RCON running on " + this.serverIp + ":" + this.port);

        try {
            while(this.running) {
                try {
                    Socket socket = this.socket.accept();
                    socket.setSoTimeout(500);
                    RconClient rconClient = new RconClient(this.serverInterface, this.rconPassword, socket);
                    rconClient.start();
                    this.clients.put(socket.getRemoteSocketAddress(), rconClient);
                    this.clearClients();
                } catch (SocketTimeoutException var7) {
                    this.clearClients();
                } catch (IOException var8) {
                    if (this.running) {
                        this.info("IO: " + var8.getMessage());
                    }
                }
            }
        } finally {
            this.closeSocket(this.socket);
        }

    }

    public void start() {
        if (this.rconPassword.isEmpty()) {
            this.warn("No rcon password set in server.properties, rcon disabled!");
        } else if (0 < this.port && 65535 >= this.port) {
            if (!this.running) {
                try {
                    this.socket = new ServerSocket(this.port, 0, InetAddress.getByName(this.serverIp));
                    this.socket.setSoTimeout(500);
                    super.start();
                } catch (IOException var2) {
                    this.warn("Unable to initialise rcon on " + this.serverIp + ":" + this.port + " : " + var2.getMessage());
                }

            }
        } else {
            this.warn("Invalid rcon port " + this.port + " found in server.properties, rcon disabled!");
        }
    }

    public void stop() {
        super.stop();
        Iterator<Map.Entry<SocketAddress, RconClient>> iterator = this.clients.entrySet().iterator();

        while(iterator.hasNext()) {
            Map.Entry<SocketAddress, RconClient> entry = (Map.Entry)iterator.next();
            ((RconClient)entry.getValue()).stop();
        }

        this.closeSocket(this.socket);
        this.initClients();
    }
}

