import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bmz implements Callable {
    bmz(bmw var1) {
        this.a = var1;
    }

    public String a() {
        return bmw.c(this.a).h.q();
    }
}

