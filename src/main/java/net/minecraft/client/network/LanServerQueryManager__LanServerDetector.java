package net.minecraft.client.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanServerQueryManager__LanServerDetector extends Thread {
    private final LanServerQueryManager__LanServerList serverList;
    private final InetAddress address;
    private final MulticastSocket socket;

    public LanServerQueryManager__LanServerDetector(LanServerQueryManager__LanServerList var1) {
        super("LanServerDetector #" + LanServerQueryManager.getThreadId().incrementAndGet());
        this.serverList = var1;
        this.setDaemon(true);
        this.socket = new MulticastSocket(4445);
        this.address = InetAddress.getByName("224.0.2.60");
        this.socket.setSoTimeout(5000);
        this.socket.joinGroup(this.address);
    }

    @Override
    public void run() {
        byte[] var2 = new byte[1024];

        while (!this.isInterrupted()) {
            DatagramPacket var1 = new DatagramPacket(var2, var2.length);

            try {
                this.socket.receive(var1);
            } catch (SocketTimeoutException var5) {
                continue;
            } catch (IOException var6) {
                LanServerQueryManager.getLogger().error("Couldn't ping server", var6);
                break;
            }

            String var3 = new String(var1.getData(), var1.getOffset(), var1.getLength());
            LanServerQueryManager.getLogger().debug(var1.getAddress() + ": " + var3);
            this.serverList.addServer(var3, var1.getAddress());
        }

        try {
            this.socket.leaveGroup(this.address);
        } catch (IOException var4) {
        }

        this.socket.close();
    }
}

