package net.minecraft.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.LanServerQueryManager;

@Environment(EnvType.CLIENT)
public class class_607 extends Thread {
    private final class_608 field_2221;
    private final InetAddress field_2222;
    private final MulticastSocket field_2223;

    public class_607(class_608 var1) {
        super("LanServerDetector #" + LanServerQueryManager.method_7084().incrementAndGet());
        this.field_2221 = var1;
        this.setDaemon(true);
        this.field_2223 = new MulticastSocket(4445);
        this.field_2222 = InetAddress.getByName("224.0.2.60");
        this.field_2223.setSoTimeout(5000);
        this.field_2223.joinGroup(this.field_2222);
    }

    @Override
    public void run() {
        byte[] var2 = new byte[1024];

        while (!this.isInterrupted()) {
            DatagramPacket var1 = new DatagramPacket(var2, var2.length);

            try {
                this.field_2223.receive(var1);
            } catch (SocketTimeoutException var5) {
                continue;
            } catch (IOException var6) {
                LanServerQueryManager.method_7085().error("Couldn't ping server", var6);
                break;
            }

            String var3 = new String(var1.getData(), var1.getOffset(), var1.getLength());
            LanServerQueryManager.method_7085().debug(var1.getAddress() + ": " + var3);
            this.field_2221.method_1659(var3, var1.getAddress());
        }

        try {
            this.field_2223.leaveGroup(this.field_2222);
        } catch (IOException var4) {
        }

        this.field_2223.close();
    }
}

