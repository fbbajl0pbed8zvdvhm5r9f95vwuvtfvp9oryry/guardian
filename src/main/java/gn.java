import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gn extends gf {
    private int a;
    private int b;
    private int c;
    private int d;
    private int e;
    private String f;

    public gn() {
    }

    public gn(sx var1) {
        this.a = var1.A();
        this.b = var1.b;
        this.c = var1.c;
        this.d = var1.d;
        this.e = var1.a.b();
        this.f = var1.e.B;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.f = var1.c(sy.A);
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readInt();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.a(this.f);
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeInt(this.e);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("id=%d, type=%s, x=%d, y=%d, z=%d", this.a, this.f, this.b, this.c, this.d);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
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

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public String h() {
        return this.f;
    }
}

