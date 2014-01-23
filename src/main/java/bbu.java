import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bbu {
    private final int a;
    private final fv b;
    private final int c;

    public bbu(int var1, fv var2, int var3) {
        this.b = var2;
        this.a = var1;
        this.c = var3;
    }

    public fv a() {
        return this.b;
    }

    public int b() {
        return this.a;
    }

    public int c() {
        return this.c;
    }
}

