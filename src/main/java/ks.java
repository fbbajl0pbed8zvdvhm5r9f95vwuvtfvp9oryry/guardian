import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_75791876;

@Environment(EnvType.SERVER)
public final class ks extends Thread {
    public ks(String var1, C_75791876 var2) {
        super(var1);
        this.a = var2;
    }

    @Override
    public void run() {
        this.a.shutdown();
    }
}

