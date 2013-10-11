import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_75791876;

@Environment(EnvType.SERVER)
final class lk extends WindowAdapter {
    lk(C_75791876 var1) {
        this.a = var1;
    }

    @Override
    public void windowClosing(WindowEvent var1) {
        this.a.stop();

        while (!this.a.ae()) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }

        System.exit(0);
    }
}

