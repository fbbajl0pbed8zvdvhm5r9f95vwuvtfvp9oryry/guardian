import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ir extends gf {
    private String a;
    private String b;
    private int c;

    public ir() {
    }

    public ir(bbh var1, int var2) {
        this.a = var1.b();
        this.b = var1.d();
        this.c = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(16);
        this.b = var1.c(32);
        this.c = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.a(this.b);
        var1.writeByte(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public String d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }
}

