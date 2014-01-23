import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bvu implements Callable {
    bvu(bvr var1, bvv var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        return this.a.k() + " frames";
    }
}

