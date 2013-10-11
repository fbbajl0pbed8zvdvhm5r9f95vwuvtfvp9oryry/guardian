import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_75791876;

@Environment(EnvType.SERVER)
class lf extends Thread {
    lf(C_75791876 var1, String var2) {
        super(var2);
        this.a = var1;
        this.setDaemon(true);
        this.start();
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

