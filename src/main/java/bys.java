import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bys extends Thread {
    private final byt a;
    private final InetAddress b;
    private final MulticastSocket c;

    public bys(byt var1) {
        super("LanServerDetector #" + byq.a().incrementAndGet());
        this.a = var1;
        this.setDaemon(true);
        this.c = new MulticastSocket(4445);
        this.b = InetAddress.getByName("224.0.2.60");
        this.c.setSoTimeout(5000);
        this.c.joinGroup(this.b);
    }

    @Override
    public void run() {
        byte[] var2 = new byte[1024];

        while (!this.isInterrupted()) {
            DatagramPacket var1 = new DatagramPacket(var2, var2.length);

            try {
                this.c.receive(var1);
            } catch (SocketTimeoutException var5) {
                continue;
            } catch (IOException var6) {
                byq.b().error("Couldn't ping server", var6);
                break;
            }

            String var3 = new String(var1.getData(), var1.getOffset(), var1.getLength());
            byq.b().debug(var1.getAddress() + ": " + var3);
            this.a.a(var3, var1.getAddress());
        }

        try {
            this.c.leaveGroup(this.b);
        } catch (IOException var4) {
        }

        this.c.close();
    }
}

