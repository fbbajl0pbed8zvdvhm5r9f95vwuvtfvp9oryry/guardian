import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bbz extends Thread {
    bbz(bby var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        while (this.a.A) {
            try {
                Thread.sleep(2147483647L);
            } catch (InterruptedException var2) {
            }
        }
    }
}

