import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class it extends gf {
    private String a = "";
    private String b = "";
    private int c;
    private int d;

    public it() {
    }

    public it(bbj var1, int var2) {
        this.a = var1.e();
        this.b = var1.d().b();
        this.c = var1.c();
        this.d = var2;
    }

    public it(String var1) {
        this.a = var1;
        this.b = "";
        this.c = 0;
        this.d = 1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(16);
        this.d = var1.readByte();
        if (this.d != 1) {
            this.b = var1.c(16);
            this.c = var1.b();
        }
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeByte(this.d);
        if (this.d != 1) {
            var1.a(this.b);
            var1.b(this.c);
        }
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

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.d;
    }
}

