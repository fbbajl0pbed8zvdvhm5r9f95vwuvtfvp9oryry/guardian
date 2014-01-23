import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class nc {
    private final int a;
    private final cw b;
    private int c;
    private int d;

    public nc(int var1, cw var2) {
        this.a = var1;
        this.b = var2;
    }

    public cw b() {
        return this.b;
    }

    public void a(int var1) {
        if (var1 > 10) {
            var1 = 10;
        }

        this.c = var1;
    }

    public int c() {
        return this.c;
    }

    public void b(int var1) {
        this.d = var1;
    }

    public int d() {
        return this.d;
    }
}

