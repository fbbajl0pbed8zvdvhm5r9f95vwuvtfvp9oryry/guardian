import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxv implements bxj {
    private final fv a;
    private final int b;

    public bxv(fv var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    public fv a() {
        return this.a;
    }

    public int b() {
        return this.b;
    }
}

