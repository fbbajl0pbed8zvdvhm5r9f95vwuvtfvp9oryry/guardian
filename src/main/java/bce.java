import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bce implements Callable {
    bce(bby var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.u.I == 1 ? "Off (1)" : "On (" + this.a.u.I + ")";
    }
}

