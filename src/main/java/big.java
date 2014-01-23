import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class big extends bid {
    public big(bie var1) {
        super(bie.b(var1), var1.l, var1.m, 32, var1.m - 64, 36);
        this.a = var1;
    }

    @Override
    protected int a() {
        return bie.c(this.a).size() + 1;
    }

    @Override
    protected void a(int var1, boolean var2) {
        if (var1 < bie.c(this.a).size()) {
            bie.a(this.a, var1);
            bie.a(this.a, (cba)null);
        }
    }

    @Override
    protected boolean a(int var1) {
        if (bie.c(this.a).size() == 0) {
            return false;
        }

        if (var1 >= bie.c(this.a).size()) {
            return false;
        }

        if (bie.d(this.a) != null) {
            boolean var2 = bie.d(this.a).b.equals(((cba)bie.c(this.a).get(var1)).b);
            if (var2) {
                bie.a(this.a, var1);
            }

            return var2;
        } else {
            return var1 == bie.e(this.a);
        }
    }

    @Override
    protected boolean b(int var1) {
        return false;
    }

    @Override
    protected int b() {
        return this.a() * 36;
    }

    @Override
    protected void c() {
        this.a.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5) {
        if (var1 < bie.c(this.a).size()) {
            this.b(var1, var2, var3, var4, var5);
        }
    }

    private void b(int var1, int var2, int var3, int var4, bpw var5) {
        cba var6 = (cba)bie.c(this.a).get(var1);
        this.a.b(bie.f(this.a), var6.b, var2 + 2, var3 + 1, 16777215);
        this.a.b(bie.g(this.a), var6.d, var2 + 2, var3 + 12, 7105644);
        this.a.b(bie.h(this.a), var6.c, var2 + 2 + 207 - bie.i(this.a).a(var6.c), var3 + 1, 5000268);
    }
}

