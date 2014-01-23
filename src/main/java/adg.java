import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adg extends adm {
    @Environment(EnvType.CLIENT)
    private qu a;

    public adg() {
        this.f(64);
        this.e(1);
        this.a(ace.i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean g() {
        return true;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (var3.bK != null) {
            int var4 = var3.bK.e();
            var1.a(var4, var3);
            var3.bd();
        } else {
            var2.a((ru)var3, "random.bow", 0.5F, 0.4F / (g.nextFloat() * 0.4F + 0.8F));
            if (!var2.C) {
                var2.d(new xd(var2, var3));
            }

            var3.bd();
        }

        return var1;
    }

    @Override
    public boolean e_(ado var1) {
        return super.e_(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.k = var1.a(this.w() + "_uncast");
        this.a = var1.a(this.w() + "_cast");
    }

    @Environment(EnvType.CLIENT)
    public qu i() {
        return this.a;
    }

    @Override
    public int c() {
        return 1;
    }
}

