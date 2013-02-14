package net.minecraft.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanServerDetector extends Thread {
    private final LanServerList serverList;
    private final InetAddress address;
    private final MulticastSocket socket;

    public LanServerDetector(LanServerList var1) {
        super("LanServerDetector");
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
                var6.printStackTrace();
                break;
            }

            String var3 = new String(var1.getData(), var1.getOffset(), var1.getLength());
            Minecraft.getInstance().getLogger().fine(var1.getAddress() + ": " + var3);
            this.serverList.add(var3, var1.getAddress());
        }

        try {
            this.socket.leaveGroup(this.address);
        } catch (IOException var4) {
        }

        this.socket.close();
    }
}

