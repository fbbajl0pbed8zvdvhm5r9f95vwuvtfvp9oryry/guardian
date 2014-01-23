import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bpq implements Callable {
    bpq(bpp var1, double var2, double var4, double var6) {
        this.d = var1;
        this.a = var2;
        this.b = var4;
        this.c = var6;
    }

    public String a() {
        return j.a(this.a, this.b, this.c);
    }
}

