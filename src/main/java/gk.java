import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gk extends gf {
    private int a;
    private int b;
    private int c;
    private int d;
    private int e;

    public gk() {
    }

    public gk(sm var1) {
        this.a = var1.A();
        this.b = py.c(var1.s * 32.0);
        this.c = py.c(var1.t * 32.0);
        this.d = py.c(var1.u * 32.0);
        this.e = var1.e();
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readShort();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeShort(this.e);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("id=%d, value=%d, x=%.2f, y=%.2f, z=%.2f", this.a, this.e, this.b / 32.0F, this.c / 32.0F, this.d / 32.0F);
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
}

