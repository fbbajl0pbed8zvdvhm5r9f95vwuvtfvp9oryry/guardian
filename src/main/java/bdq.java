import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
enum bdq {
    a(0, 146),
    b(0, 166),
    c(0, 186),
    d(20, 146),
    e(20, 166),
    f(20, 186);

    private final int g;
    private final int h;

    bdq(int var3, int var4) {
        this.g = var3;
        this.h = var4;
    }

    public int a() {
        return this.g;
    }

    public int b() {
        return this.h;
    }
}

