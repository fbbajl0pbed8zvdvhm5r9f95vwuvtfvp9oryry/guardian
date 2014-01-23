import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class bkl extends Thread {
    public bkl(String var1) {
        super(var1);
    }

    @Override
    public void run() {
        bby.I();
    }
}

