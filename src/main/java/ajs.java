import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ajs extends ajo {
    public ajs() {
        super(ayc.s);
        this.c(3.0F);
        this.a(ace.f);
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apo();
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        apo var8 = (apo)var1.r(var2);
        if (var8 != null) {
            var3.a(var8);
        }

        return true;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public int b() {
        return 34;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        super.a(var1, var2, var3, var4);
        if (var4.u()) {
            apo var5 = (apo)var1.r(var2);
            if (var5 != null) {
                var5.a(var4.s());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

