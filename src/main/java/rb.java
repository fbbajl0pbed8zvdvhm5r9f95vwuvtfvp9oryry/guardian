import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class rb implements qq {
    private String a;
    private int b;
    private ado[] c;
    private List d;
    private boolean e;

    public rb(String var1, boolean var2, int var3) {
        this.a = var1;
        this.e = var2;
        this.b = var3;
        this.c = new ado[var3];
    }

    @Environment(EnvType.CLIENT)
    public rb(fv var1, int var2) {
        this(var1.c(), true, var2);
    }

    public void a(qr var1) {
        if (this.d == null) {
            this.d = Lists.newArrayList();
        }

        this.d.add(var1);
    }

    public void b(qr var1) {
        this.d.remove(var1);
    }

    @Override
    public ado a(int var1) {
        return this.c[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.c[var1] != null) {
            if (this.c[var1].b <= var2) {
                ado var4 = this.c[var1];
                this.c[var1] = null;
                this.f();
                return var4;
            }

            ado var3 = this.c[var1].a(var2);
            if (this.c[var1].b == 0) {
                this.c[var1] = null;
            }

            this.f();
            return var3;
        } else {
            return null;
        }
    }

    public ado a(ado var1) {
        ado var2 = var1.m();

        for (int var3 = 0; var3 < this.b; var3++) {
            ado var4 = this.a(var3);
            if (var4 == null) {
                this.a(var3, var2);
                this.f();
                return null;
            }

            if (ado.c(var4, var2)) {
                int var5 = Math.min(this.e(), var4.e());
                int var6 = Math.min(var2.b, var5 - var4.b);
                if (var6 > 0) {
                    var4.b += var6;
                    var2.b -= var6;
                    if (var2.b <= 0) {
                        this.f();
                        return null;
                    }
                }
            }
        }

        if (var2.b != var1.b) {
            this.f();
        }

        return var2;
    }

    @Override
    public ado b(int var1) {
        if (this.c[var1] != null) {
            ado var2 = this.c[var1];
            this.c[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.c[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }

        this.f();
    }

    @Override
    public int k_() {
        return this.b;
    }

    @Override
    public String b_() {
        return this.a;
    }

    @Override
    public boolean d() {
        return this.e;
    }

    public void a(String var1) {
        this.e = true;
        this.a = var1;
    }

    @Override
    public fv c_() {
        return this.d() ? new gc(this.b_()) : new gd(this.b_());
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public void f() {
        if (this.d != null) {
            for (int var1 = 0; var1 < this.d.size(); var1++) {
                ((qr)this.d.get(var1)).a(this);
            }
        }
    }

    @Override
    public boolean a(zh var1) {
        return true;
    }

    @Override
    public void g() {
    }

    @Override
    public void l_() {
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public int a_(int var1) {
        return 0;
    }

    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public int i() {
        return 0;
    }
}

