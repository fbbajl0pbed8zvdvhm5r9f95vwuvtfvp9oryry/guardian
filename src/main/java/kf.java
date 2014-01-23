import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kf extends gf {
    private int a;
    private String b;
    private int c;
    private ff d;

    public kf() {
    }

    @Environment(EnvType.CLIENT)
    public kf(int var1, String var2, int var3, ff var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.c(255);
        this.c = var1.readUnsignedShort();
        this.d = ff.a(var1.b());
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.a(this.b);
        var1.writeShort(this.c);
        var1.b(this.d.c());
    }

    public void a(kg var1) {
        var1.a(this);
    }

    @Override
    public boolean a() {
        return true;
    }

    public ff c() {
        return this.d;
    }

    public int d() {
        return this.a;
    }
}

