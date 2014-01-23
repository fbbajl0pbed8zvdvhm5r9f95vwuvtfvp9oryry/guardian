import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class ms extends WindowAdapter {
    ms(mm var1) {
        this.a = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.a.r();

        while (!this.a.af()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

