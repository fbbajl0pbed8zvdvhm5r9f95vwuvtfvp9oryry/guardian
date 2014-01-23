import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aer extends adm {
    private float a;
    private final adn b;

    public aer(adn var1) {
        this.b = var1;
        this.h = 1;
        this.f(var1.a());
        this.a(ace.j);
        this.a = 4.0F + var1.c();
    }

    public float i() {
        return this.b.c();
    }

    @Override
    public float a(ado var1, aju var2) {
        if (var2 == ajz.G) {
            return 15.0F;
        }

        ayc var3 = var2.o();
        return var3 != ayc.k && var3 != ayc.l && var3 != ayc.v && var3 != ayc.j && var3 != ayc.C ? 1.0F : 1.5F;
    }

    @Override
    public boolean a(ado var1, sr var2, sr var3) {
        var1.a(1, var3);
        return true;
    }

    @Override
    public boolean a(ado var1, ahn var2, aju var3, cw var4, sr var5) {
        if (var3.e(var2, var4) != 0.0) {
            var1.a(2, var5);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f() {
        return true;
    }

    @Override
    public aes d(ado var1) {
        return aes.d;
    }

    @Override
    public int d_(ado var1) {
        return 72000;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        var3.a(var1, this.d_(var1));
        return var1;
    }

    @Override
    public boolean b(aju var1) {
        return var1 == ajz.G;
    }

    @Override
    public int c() {
        return this.b.e();
    }

    public String j() {
        return this.b.toString();
    }

    @Override
    public boolean a(ado var1, ado var2) {
        return this.b.f() == var2.b() ? true : super.a(var1, var2);
    }

    @Override
    public Multimap k() {
        Multimap var1 = super.k();
        var1.put(yk.e.a(), new tf(f, "Weapon modifier", this.a, 0));
        return var1;
    }
}

