import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;

public class wb extends azu {
    private ahn a;
    private final List b = Lists.newArrayList();
    private final List c = Lists.newArrayList();
    private final List d = Lists.newArrayList();
    private int e;

    public wb(String var1) {
        super(var1);
    }

    public wb(ahn var1) {
        super(a(var1.s));
        this.a = var1;
        this.c();
    }

    public void a(ahn var1) {
        this.a = var1;

        for (vy var3 : this.d) {
            var3.a(var1);
        }
    }

    public void a(cw var1) {
        if (this.b.size() <= 64) {
            if (!this.e(var1)) {
                this.b.add(var1);
            }
        }
    }

    public void a() {
        this.e++;

        for (vy var2 : this.d) {
            var2.a(this.e);
        }

        this.e();
        this.f();
        this.g();
        if (this.e % 400 == 0) {
            this.c();
        }
    }

    private void e() {
        Iterator var1 = this.d.iterator();

        while (var1.hasNext()) {
            vy var2 = (vy)var1.next();
            if (var2.g()) {
                var1.remove();
                this.c();
            }
        }
    }

    public List b() {
        return this.d;
    }

    public vy a(cw var1, int var2) {
        vy var3 = null;
        double var4 = Float.MAX_VALUE;

        for (vy var7 : this.d) {
            double var8 = var7.a().e(var1);
            if (!(var8 >= var4)) {
                float var10 = var2 + var7.b();
                if (!(var8 > var10 * var10)) {
                    var3 = var7;
                    var4 = var8;
                }
            }
        }

        return var3;
    }

    private void f() {
        if (!this.b.isEmpty()) {
            this.b((cw)this.b.remove(0));
        }
    }

    private void g() {
        for (int var1 = 0; var1 < this.c.size(); var1++) {
            vx var2 = (vx)this.c.get(var1);
            vy var3 = this.a(var2.d(), 32);
            if (var3 == null) {
                var3 = new vy(this.a);
                this.d.add(var3);
                this.c();
            }

            var3.a(var2);
        }

        this.c.clear();
    }

    private void b(cw var1) {
        byte var2 = 16;
        byte var3 = 4;
        byte var4 = 16;

        for (int var5 = -var2; var5 < var2; var5++) {
            for (int var6 = -var3; var6 < var3; var6++) {
                for (int var7 = -var4; var7 < var4; var7++) {
                    cw var8 = var1.a(var5, var6, var7);
                    if (this.f(var8)) {
                        vx var9 = this.c(var8);
                        if (var9 == null) {
                            this.d(var8);
                        } else {
                            var9.a(this.e);
                        }
                    }
                }
            }
        }
    }

    private vx c(cw var1) {
        for (vx var3 : this.c) {
            if (var3.d().n() == var1.n() && var3.d().p() == var1.p() && Math.abs(var3.d().o() - var1.o()) <= 1) {
                return var3;
            }
        }

        for (vy var6 : this.d) {
            vx var4 = var6.e(var1);
            if (var4 != null) {
                return var4;
            }
        }

        return null;
    }

    private void d(cw var1) {
        de var2 = ale.c(ale.e(this.a, var1));
        de var3 = var2.c();
        int var4 = this.a(var1, var2, 5);
        int var5 = this.a(var1, var3, var4 + 1);
        if (var4 != var5) {
            this.c.add(new vx(var1, var4 < var5 ? var2 : var3, this.e));
        }
    }

    private int a(cw var1, de var2, int var3) {
        int var4 = 0;

        for (int var5 = 1; var5 <= 5; var5++) {
            if (this.a.j(var1.a(var2, var5)) && ++var4 >= var3) {
                return var4;
            }
        }

        return var4;
    }

    private boolean e(cw var1) {
        for (cw var3 : this.b) {
            if (var3.equals(var1)) {
                return true;
            }
        }

        return false;
    }

    private boolean f(cw var1) {
        return this.a.c(var1) == ajz.ao;
    }

    @Override
    public void a(ea var1) {
        this.e = var1.f("Tick");
        ei var2 = var1.c("Villages", 10);

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            vy var5 = new vy();
            var5.a(var4);
            this.d.add(var5);
        }
    }

    @Override
    public void b(ea var1) {
        var1.a("Tick", this.e);
        ei var2 = new ei();

        for (vy var4 : this.d) {
            ea var5 = new ea();
            var4.b(var5);
            var2.a(var5);
        }

        var1.a("Villages", var2);
    }

    public static String a(arr var0) {
        return "villages" + var0.m();
    }
}

