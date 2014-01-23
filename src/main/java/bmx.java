import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bmx implements Callable {
    bmx(bmw var1) {
        this.a = var1;
    }

    public String a() {
        return bmw.a(this.a).size() + " total; " + bmw.a(this.a).toString();
    }
}

