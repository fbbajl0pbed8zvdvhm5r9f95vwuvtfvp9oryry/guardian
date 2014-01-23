import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxo {
    private final int a;
    private final int b;

    public bxo(int var1) {
        this(var1, -1);
    }

    public bxo(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    public boolean a() {
        return this.b == -1;
    }

    public int b() {
        return this.b;
    }

    public int c() {
        return this.a;
    }
}

