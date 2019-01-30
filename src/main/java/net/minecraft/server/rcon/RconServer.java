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
import net.minecraft.server.dedicated.DedicatedServerAccess;
import net.minecraft.unmapped.C_41635789;

public class RconServer extends RconBase {
    private final int port;
    private String serverIp;
    private ServerSocket listener;
    private final String password;
    private Map<SocketAddress, RconClient> clients;

    public RconServer(DedicatedServerAccess dedicatedServerAccess) {
        super(dedicatedServerAccess, "RCON Listener");
        C_41635789 c_41635789 = dedicatedServerAccess.m_90008518();
        this.port = c_41635789.f_68320138;
        this.password = c_41635789.f_73377467;
        this.serverIp = dedicatedServerAccess.getIp();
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
                    RconClient rconClient = new RconClient(this.server, this.password, socket);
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
            this.warn("No rcon password set in server.properties, rcon disabled!");
        } else if (0 >= this.port || 65535 < this.port) {
            this.warn("Invalid rcon port " + this.port + " found in server.properties, rcon disabled!");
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

    @Override
    public void m_34716533() {
        super.m_34716533();

        for (Entry<SocketAddress, RconClient> entry : this.clients.entrySet()) {
            entry.getValue().m_34716533();
        }

        this.closeSocket(this.listener);
        this.clearClients();
    }
}

