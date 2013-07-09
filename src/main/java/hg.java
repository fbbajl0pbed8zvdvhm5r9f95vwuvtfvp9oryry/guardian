import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
public final class hg extends Thread {
    public hg(DedicatedServer var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        this.a.shutdown();
    }
}

