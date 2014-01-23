import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bmy implements Callable {
    bmy(bmw var1) {
        this.a = var1;
    }

    public String a() {
        return bmw.b(this.a).size() + " total; " + bmw.b(this.a).toString();
    }
}

