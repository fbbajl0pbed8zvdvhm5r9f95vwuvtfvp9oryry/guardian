import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
final class iz extends WindowAdapter {
    iz(DedicatedServer var1) {
        this.a = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.a.stop();

        while (!this.a.hasStopped()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

