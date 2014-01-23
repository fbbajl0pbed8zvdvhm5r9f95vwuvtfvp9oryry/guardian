import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ix extends gf {
    private int a;
    private int b;

    public ix() {
    }

    public ix(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.b(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.b;
    }
}

