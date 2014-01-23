import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public final class mb extends Thread {
    public mb(String var1, mm var2) {
        super(var1);
        this.a = var2;
    }

    @Override
    public void run() {
        this.a.o();
    }
}

