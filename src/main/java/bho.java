import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bho implements Runnable {
    bho(bhn var1, cai var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void run() {
        try {
            bhn.a(this.b, this.a.h());
        } catch (cbd var2) {
            bhn.g().error("Could not get stat");
        }
    }
}

