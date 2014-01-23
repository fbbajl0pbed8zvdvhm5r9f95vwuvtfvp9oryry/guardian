import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqn extends app {
    private int a;
    private int f;
    private String g = "";

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("SkullType", (byte)(this.a & 0xFF));
        var1.a("Rot", (byte)(this.f & 0xFF));
        var1.a("ExtraType", this.g);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.a = var1.d("SkullType");
        this.f = var1.d("Rot");
        if (var1.b("ExtraType", 8)) {
            this.g = var1.j("ExtraType");
        }
    }

    @Override
    public gf s() {
        ea var1 = new ea();
        this.b(var1);
        return new gs(this.c, 4, var1);
    }

    public void a(int var1, String var2) {
        this.a = var1;
        this.g = var2;
    }

    public int a() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int b() {
        return this.f;
    }

    public void a(int var1) {
        this.f = var1;
    }

    public String c() {
        return this.g;
    }
}

