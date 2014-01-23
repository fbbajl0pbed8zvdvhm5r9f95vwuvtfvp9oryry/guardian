import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class btr implements Callable {
    btr(btp var1, ado var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        return String.valueOf(this.a.k());
    }
}

