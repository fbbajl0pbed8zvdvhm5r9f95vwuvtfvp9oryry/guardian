import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bzh implements bzk {
    final bwp a;

    bzh(bzf var1, String var2, byg var3) {
        this.d = var1;
        this.b = var2;
        this.c = var3;
        this.a = new bwp(this.b, this.c.a());
    }

    @Override
    public int a() {
        bze var1 = (bze)bzf.a(this.d).a(this.a);
        return var1 == null ? 0 : var1.a();
    }

    public byy b() {
        bze var1 = (bze)bzf.a(this.d).a(this.a);
        return var1 == null ? bzf.a : var1.b();
    }
}

