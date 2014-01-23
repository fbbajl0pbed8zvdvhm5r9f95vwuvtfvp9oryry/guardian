import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bcd implements Callable {
    bcd(bby var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.z.a ? this.a.z.c() : "N/A (disabled)";
    }
}

