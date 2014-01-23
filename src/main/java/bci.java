import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bci implements Callable {
    bci(bby var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.n.getClass().getCanonicalName();
    }
}

