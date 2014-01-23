import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ade extends adi {
    private final boolean b;

    public ade(boolean var1) {
        super(0, 0.0F, false);
        this.b = var1;
    }

    @Override
    public int g(ado var1) {
        adf var2 = adf.a(var1);
        return this.b && var2.i() ? var2.e() : var2.c();
    }

    @Override
    public float h(ado var1) {
        adf var2 = adf.a(var1);
        return this.b && var2.i() ? var2.f() : var2.d();
    }

    @Override
    public String i(ado var1) {
        return adf.a(var1) == adf.d ? aex.m : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        for (adf var5 : adf.values()) {
            var5.a(var1);
        }
    }

    @Override
    protected void c(ado var1, ahn var2, zh var3) {
        adf var4 = adf.a(var1);
        if (var4 == adf.d) {
            var3.c(new rq(rp.u.H, 1200, 3));
            var3.c(new rq(rp.s.H, 300, 2));
            var3.c(new rq(rp.k.H, 300, 1));
        }

        super.c(var1, var2, var3);
    }

    @Override
    public String a(ado var1) {
        adf var2 = adf.a(var1);
        return this.a() + "." + var2.b() + "." + (this.b && var2.i() ? "cooked" : "raw");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        adf var2 = adf.a(var1);
        return this.b && var2.i() ? var2.h() : var2.g();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (adf var7 : adf.values()) {
            if (!this.b || var7.i()) {
                var3.add(new ado(this, 1, var7.a()));
            }
        }
    }
}

