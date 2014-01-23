import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bpj implements Callable {
    bpj(bpi var1) {
        this.a = var1;
    }

    public String a() {
        return bpi.a(this.a).n.getClass().getCanonicalName();
    }
}

