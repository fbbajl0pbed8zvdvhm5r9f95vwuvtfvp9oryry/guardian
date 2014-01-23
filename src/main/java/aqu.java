import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqu extends app {
    private aju a;
    private int f;
    private de g;
    private boolean h;
    private boolean i;
    private float j;
    private float k;
    private List l = Lists.newArrayList();

    public aqu() {
    }

    public aqu(aju var1, int var2, de var3, boolean var4, boolean var5) {
        this.a = var1;
        this.f = var2;
        this.g = var3;
        this.h = var4;
        this.i = var5;
    }

    public aju a() {
        return this.a;
    }

    @Override
    public int v() {
        return this.f;
    }

    public boolean b() {
        return this.h;
    }

    public de c() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public boolean d() {
        return this.i;
    }

    public float a(float var1) {
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return this.k + (this.j - this.k) * var1;
    }

    private void a(float var1, float var2) {
        if (this.h) {
            var1 = 1.0F - var1;
        } else {
            var1--;
        }

        bbd var3 = ajz.M.a(this.b, this.c, this.a, var1, this.g);
        if (var3 != null) {
            List var4 = this.b.b(null, var3);
            if (!var4.isEmpty()) {
                this.l.addAll(var4);

                for (ru var6 : this.l) {
                    var6.d(var2 * this.g.f(), var2 * this.g.g(), var2 * this.g.h());
                }

                this.l.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float b(float var1) {
        return this.h ? (this.a(var1) - 1.0F) * this.g.f() : (1.0F - this.a(var1)) * this.g.f();
    }

    @Environment(EnvType.CLIENT)
    public float c(float var1) {
        return this.h ? (this.a(var1) - 1.0F) * this.g.g() : (1.0F - this.a(var1)) * this.g.g();
    }

    @Environment(EnvType.CLIENT)
    public float d(float var1) {
        return this.h ? (this.a(var1) - 1.0F) * this.g.h() : (1.0F - this.a(var1)) * this.g.h();
    }

    public void e() {
        if (this.k < 1.0F && this.b != null) {
            this.k = this.j = 1.0F;
            this.b.s(this.c);
            this.z();
            if (this.b.c(this.c) == ajz.M) {
                this.b.d(this.c, this.a, this.f, 3);
                this.b.e(this.c, this.a);
            }
        }
    }

    @Override
    public void n() {
        this.k = this.j;
        if (this.k >= 1.0F) {
            this.a(1.0F, 0.25F);
            this.b.s(this.c);
            this.z();
            if (this.b.c(this.c) == ajz.M) {
                this.b.d(this.c, this.a, this.f, 3);
                this.b.e(this.c, this.a);
            }
        } else {
            this.j += 0.5F;
            if (this.j >= 1.0F) {
                this.j = 1.0F;
            }

            if (this.h) {
                this.a(this.j, this.j - this.k + 0.0625F);
            }
        }
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.a = aju.e(var1.f("blockId"));
        this.f = var1.f("blockData");
        this.g = de.a(var1.f("facing"));
        this.k = this.j = var1.h("progress");
        this.h = var1.n("extending");
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("blockId", aju.b(this.a));
        var1.a("blockData", this.f);
        var1.a("facing", this.g.a());
        var1.a("progress", this.k);
        var1.a("extending", this.h);
    }
}

