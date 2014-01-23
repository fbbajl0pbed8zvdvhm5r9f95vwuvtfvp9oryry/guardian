import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bvt implements Callable {
    bvt(bvr var1, bvv var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        return this.a.a() + " x " + this.a.b();
    }
}

