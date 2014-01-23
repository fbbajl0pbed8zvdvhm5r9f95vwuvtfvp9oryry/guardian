import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public abstract class ahn implements ahw {
    protected boolean e;
    public final List f = Lists.newArrayList();
    protected final List g = Lists.newArrayList();
    public final List h = Lists.newArrayList();
    private final List a = Lists.newArrayList();
    private final List b = Lists.newArrayList();
    public final List i = Lists.newArrayList();
    public final List j = Lists.newArrayList();
    protected final pq k = new pq();
    private long c = 16777215L;
    private int d;
    protected int l = new Random().nextInt();
    protected final int m = 1013904223;
    protected float n;
    protected float o;
    protected float p;
    protected float q;
    private int H;
    public final Random r = new Random();
    public final arr s;
    protected List t = Lists.newArrayList();
    protected aqw u;
    protected final bal v;
    protected bab w;
    protected boolean x;
    protected bba y;
    protected wb z;
    public final pz A;
    private final Calendar I = Calendar.getInstance();
    protected bbm B = new bbm();
    public final boolean C;
    protected Set D = Sets.newHashSet();
    private int J = this.r.nextInt(12000);
    protected boolean E = true;
    protected boolean F = true;
    private boolean K;
    int[] G = new int[32768];

    protected ahn(bal var1, bab var2, arr var3, pz var4, boolean var5) {
        this.v = var1;
        this.A = var4;
        this.w = var2;
        this.s = var3;
        this.C = var5;
    }

    public ahn b() {
        return this;
    }

    @Override
    public aif a(cw var1) {
        if (this.e(var1)) {
            aqz var2 = this.f(var1);

            try {
                return var2.a(var1, this.s.n());
            } catch (Throwable var6) {
                b var4 = b.a(var6, "Getting biome");
                j var5 = var4.a("Coordinates of biome request");
                var5.a("Location", new aho(this, var1));
                throw new q(var4);
            }
        } else {
            return this.s.n().a(var1, aif.p);
        }
    }

    public aim v() {
        return this.s.n();
    }

    protected abstract aqw k();

    public void a(ahu var1) {
        this.w.d(true);
    }

    @Environment(EnvType.CLIENT)
    public void g() {
        this.A(new cw(8, 64, 8));
    }

    public aju b(cw var1) {
        cw var2 = new cw(var1.n(), 63, var1.p());

        while (!this.d(var2.a())) {
            var2 = var2.a();
        }

        return this.c(var2);
    }

    private boolean E(cw var1) {
        return var1.n() >= -30000000 && var1.p() >= -30000000 && var1.n() < 30000000 && var1.p() < 30000000 && var1.o() >= 0 && var1.o() < 256;
    }

    @Override
    public aju c(cw var1) {
        if (!this.E(var1)) {
            return ajz.a;
        }

        aqz var2 = null;

        try {
            var2 = this.f(var1);
            return var2.a(var1);
        } catch (Throwable var6) {
            b var4 = b.a(var6, "Exception getting block type in world");
            j var5 = var4.a("Requested block coordinates");
            var5.a("Found chunk", var2 == null);
            var5.a("Location", j.a(var1));
            throw new q(var4);
        }
    }

    @Override
    public boolean d(cw var1) {
        return this.c(var1).o() == ayc.a;
    }

    public boolean e(cw var1) {
        return !this.E(var1) ? false : this.a(var1.n() >> 4, var1.p() >> 4);
    }

    public boolean a(cw var1, int var2) {
        return this.a(var1.n() - var2, var1.o() - var2, var1.p() - var2, var1.n() + var2, var1.o() + var2, var1.p() + var2);
    }

    public boolean a(cw var1, cw var2) {
        return this.a(var1.n(), var1.o(), var1.p(), var2.n(), var2.o(), var2.p());
    }

    public boolean a(atz var1) {
        return this.a(var1.a, var1.b, var1.c, var1.d, var1.e, var1.f);
    }

    private boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var5 >= 0 && var2 < 256) {
            var1 >>= 4;
            var3 >>= 4;
            var4 >>= 4;
            var6 >>= 4;

            for (int var7 = var1; var7 <= var4; var7++) {
                for (int var8 = var3; var8 <= var6; var8++) {
                    if (!this.a(var7, var8)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean a(int var1, int var2) {
        return this.u.a(var1, var2);
    }

    public aqz f(cw var1) {
        return this.b(var1.n() >> 4, var1.p() >> 4);
    }

    public aqz b(int var1, int var2) {
        return this.u.d(var1, var2);
    }

    public boolean d(cw var1, aju var2, int var3, int var4) {
        if (!this.E(var1)) {
            return false;
        }

        aqz var5 = this.f(var1);
        aju var6 = ajz.a;
        if ((var4 & 1) != 0) {
            var6 = var5.a(var1);
        }

        boolean var7 = var5.a(var1, var2, var3);
        this.A.a("checkLight");
        this.w(var1);
        this.A.b();
        if (var7) {
            if ((var4 & 2) != 0 && (!this.C || (var4 & 4) == 0) && var5.i()) {
                this.i(var1);
            }

            if (!this.C && (var4 & 1) != 0) {
                this.c(var1, var6);
                if (var2.M()) {
                    this.f(var1, var2);
                }
            }
        }

        return var7;
    }

    @Override
    public int g(cw var1) {
        if (!this.E(var1)) {
            return 0;
        }

        aqz var2 = this.f(var1);
        return var2.c(var1);
    }

    public boolean a(cw var1, int var2, int var3) {
        if (!this.E(var1)) {
            return false;
        }

        aqz var4 = this.f(var1);
        boolean var5 = var4.a(var1, var2);
        if (var5) {
            aju var6 = var4.a(var1);
            if ((var3 & 2) != 0 && (!this.C || (var3 & 4) == 0) && var4.i()) {
                this.i(var1);
            }

            if (!this.C && (var3 & 1) != 0) {
                this.c(var1, var6);
                if (var6.M()) {
                    this.f(var1, var6);
                }
            }
        }

        return var5;
    }

    public boolean h(cw var1) {
        return this.d(var1, ajz.a, 0, 3);
    }

    public boolean a(cw var1, boolean var2) {
        aju var3 = this.c(var1);
        if (var3.o() == ayc.a) {
            return false;
        }

        int var4 = this.g(var1);
        this.b(2001, var1, aju.b(var3) + (var4 << 12));
        if (var2) {
            var3.b(this, var1, var4, 0);
        }

        return this.d(var1, ajz.a, 0, 3);
    }

    public boolean b(cw var1, aju var2) {
        return this.d(var1, var2, 0, 3);
    }

    public void i(cw var1) {
        for (int var2 = 0; var2 < this.t.size(); var2++) {
            ((aht)this.t.get(var2)).a(var1);
        }
    }

    public void c(cw var1, aju var2) {
        this.d(var1, var2);
    }

    public void a(int var1, int var2, int var3, int var4) {
        if (var3 > var4) {
            int var5 = var4;
            var4 = var3;
            var3 = var5;
        }

        if (!this.s.p()) {
            for (int var6 = var3; var6 <= var4; var6++) {
                this.c(ahy.a, new cw(var1, var6, var2));
            }
        }

        this.b(var1, var3, var2, var1, var4, var2);
    }

    public void b(cw var1, cw var2) {
        this.b(var1.n(), var1.o(), var1.p(), var2.n(), var2.o(), var2.p());
    }

    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < this.t.size(); var7++) {
            ((aht)this.t.get(var7)).a(var1, var2, var3, var4, var5, var6);
        }
    }

    public void d(cw var1, aju var2) {
        this.e(var1.e(), var2);
        this.e(var1.f(), var2);
        this.e(var1.b(), var2);
        this.e(var1.a(), var2);
        this.e(var1.c(), var2);
        this.e(var1.d(), var2);
    }

    public void a(cw var1, aju var2, de var3) {
        if (var3 != de.e) {
            this.e(var1.e(), var2);
        }

        if (var3 != de.f) {
            this.e(var1.f(), var2);
        }

        if (var3 != de.a) {
            this.e(var1.b(), var2);
        }

        if (var3 != de.b) {
            this.e(var1.a(), var2);
        }

        if (var3 != de.c) {
            this.e(var1.c(), var2);
        }

        if (var3 != de.d) {
            this.e(var1.d(), var2);
        }
    }

    public void e(cw var1, aju var2) {
        if (!this.C) {
            aju var3 = this.c(var1);

            try {
                var3.a(this, var1, var2);
            } catch (Throwable var10) {
                b var5 = b.a(var10, "Exception while updating neighbours");
                j var6 = var5.a("Block being updated");

                int var7;
                try {
                    var7 = this.g(var1);
                } catch (Throwable var9) {
                    var7 = -1;
                }

                var6.a("Source block type", new ahp(this, var2));
                j.a(var6, var1, var3, var7);
                throw new q(var5);
            }
        }
    }

    public boolean a(cw var1, aju var2) {
        return false;
    }

    public boolean j(cw var1) {
        return this.f(var1).d(var1);
    }

    public int k(cw var1) {
        if (var1.o() < 0) {
            return 0;
        }

        if (var1.o() >= 256) {
            var1 = new cw(var1.n(), 255, var1.p());
        }

        return this.f(var1).b(var1, this.d);
    }

    public int l(cw var1) {
        return this.b(var1, true);
    }

    public int b(cw var1, boolean var2) {
        if (var1.n() < -30000000 || var1.p() < -30000000 || var1.n() >= 30000000 || var1.p() >= 30000000) {
            return 15;
        }

        if (var2 && this.c(var1).n()) {
            int var8 = this.b(var1.a(), false);
            int var4 = this.b(var1.f(), false);
            int var5 = this.b(var1.e(), false);
            int var6 = this.b(var1.d(), false);
            int var7 = this.b(var1.c(), false);
            if (var4 > var8) {
                var8 = var4;
            }

            if (var5 > var8) {
                var8 = var5;
            }

            if (var6 > var8) {
                var8 = var6;
            }

            if (var7 > var8) {
                var8 = var7;
            }

            return var8;
        } else {
            if (var1.o() < 0) {
                return 0;
            }

            if (var1.o() >= 256) {
                var1 = new cw(var1.n(), 255, var1.p());
            }

            aqz var3 = this.f(var1);
            return var3.b(var1, this.d);
        }
    }

    public cw m(cw var1) {
        int var2;
        if (var1.n() >= -30000000 && var1.p() >= -30000000 && var1.n() < 30000000 && var1.p() < 30000000) {
            if (this.a(var1.n() >> 4, var1.p() >> 4)) {
                var2 = this.b(var1.n() >> 4, var1.p() >> 4).b(var1.n() & 15, var1.p() & 15);
            } else {
                var2 = 0;
            }
        } else {
            var2 = 64;
        }

        return new cw(var1.n(), var2, var1.p());
    }

    public int c(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.a(var1 >> 4, var2 >> 4)) {
                return 0;
            }

            aqz var3 = this.b(var1 >> 4, var2 >> 4);
            return var3.v();
        } else {
            return 64;
        }
    }

    public int b(ahy var1, cw var2) {
        if (var2.o() < 0) {
            var2 = new cw(var2.n(), 0, var2.p());
        }

        if (!this.E(var2)) {
            return var1.c;
        }

        if (!this.e(var2)) {
            return var1.c;
        }

        aqz var3 = this.f(var2);
        return var3.a(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public int a(ahy var1, cw var2) {
        if (this.s.p() && var1 == ahy.a) {
            return 0;
        }

        if (var2.o() < 0) {
            var2 = new cw(var2.n(), 0, var2.p());
        }

        if (!this.E(var2)) {
            return var1.c;
        }

        if (!this.e(var2)) {
            return var1.c;
        }

        if (this.c(var2).n()) {
            int var8 = this.b(var1, var2.a());
            int var4 = this.b(var1, var2.f());
            int var5 = this.b(var1, var2.e());
            int var6 = this.b(var1, var2.d());
            int var7 = this.b(var1, var2.c());
            if (var4 > var8) {
                var8 = var4;
            }

            if (var5 > var8) {
                var8 = var5;
            }

            if (var6 > var8) {
                var8 = var6;
            }

            if (var7 > var8) {
                var8 = var7;
            }

            return var8;
        } else {
            aqz var3 = this.f(var2);
            return var3.a(var1, var2);
        }
    }

    public void a(ahy var1, cw var2, int var3) {
        if (this.E(var2)) {
            if (this.e(var2)) {
                aqz var4 = this.f(var2);
                var4.a(var1, var2, var3);

                for (int var5 = 0; var5 < this.t.size(); var5++) {
                    ((aht)this.t.get(var5)).b(var2);
                }
            }
        }
    }

    public void n(cw var1) {
        for (int var2 = 0; var2 < this.t.size(); var2++) {
            ((aht)this.t.get(var2)).b(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1, int var2) {
        int var3 = this.a(ahy.a, var1);
        int var4 = this.a(ahy.b, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    public float o(cw var1) {
        return this.s.q()[this.l(var1)];
    }

    public boolean w() {
        return this.d < 4;
    }

    public bbe a(bbg var1, bbg var2) {
        return this.a(var1, var2, false, false, false);
    }

    public bbe a(bbg var1, bbg var2, boolean var3) {
        return this.a(var1, var2, var3, false, false);
    }

    public bbe a(bbg var1, bbg var2, boolean var3, boolean var4, boolean var5) {
        if (Double.isNaN(var1.a) || Double.isNaN(var1.b) || Double.isNaN(var1.c)) {
            return null;
        }

        if (!Double.isNaN(var2.a) && !Double.isNaN(var2.b) && !Double.isNaN(var2.c)) {
            int var6 = py.c(var2.a);
            int var7 = py.c(var2.b);
            int var8 = py.c(var2.c);
            int var9 = py.c(var1.a);
            int var10 = py.c(var1.b);
            int var11 = py.c(var1.c);
            cw var12 = new cw(var9, var10, var11);
            new cw(var6, var7, var8);
            aju var14 = this.c(var12);
            int var15 = this.g(var12);
            if ((!var4 || var14.a(this, var12) != null) && var14.a(var15, var3)) {
                bbe var16 = var14.a(this, var12, var1, var2);
                if (var16 != null) {
                    return var16;
                }
            }

            bbe var42 = null;
            var15 = 200;

            while (var15-- >= 0) {
                if (Double.isNaN(var1.a) || Double.isNaN(var1.b) || Double.isNaN(var1.c)) {
                    return null;
                }

                if (var9 == var6 && var10 == var7 && var11 == var8) {
                    return var5 ? var42 : null;
                }

                boolean var44 = true;
                boolean var17 = true;
                boolean var18 = true;
                double var19 = 999.0;
                double var21 = 999.0;
                double var23 = 999.0;
                if (var6 > var9) {
                    var19 = var9 + 1.0;
                } else if (var6 < var9) {
                    var19 = var9 + 0.0;
                } else {
                    var44 = false;
                }

                if (var7 > var10) {
                    var21 = var10 + 1.0;
                } else if (var7 < var10) {
                    var21 = var10 + 0.0;
                } else {
                    var17 = false;
                }

                if (var8 > var11) {
                    var23 = var11 + 1.0;
                } else if (var8 < var11) {
                    var23 = var11 + 0.0;
                } else {
                    var18 = false;
                }

                double var25 = 999.0;
                double var27 = 999.0;
                double var29 = 999.0;
                double var31 = var2.a - var1.a;
                double var33 = var2.b - var1.b;
                double var35 = var2.c - var1.c;
                if (var44) {
                    var25 = (var19 - var1.a) / var31;
                }

                if (var17) {
                    var27 = (var21 - var1.b) / var33;
                }

                if (var18) {
                    var29 = (var23 - var1.c) / var35;
                }

                de var37;
                if (var25 < var27 && var25 < var29) {
                    var37 = var6 > var9 ? de.e : de.f;
                    var1 = new bbg(var19, var1.b + var33 * var25, var1.c + var35 * var25);
                } else if (var27 < var29) {
                    var37 = var7 > var10 ? de.a : de.b;
                    var1 = new bbg(var1.a + var31 * var27, var21, var1.c + var35 * var27);
                } else {
                    var37 = var8 > var11 ? de.c : de.d;
                    var1 = new bbg(var1.a + var31 * var29, var1.b + var33 * var29, var23);
                }

                var9 = py.c(var1.a) - (var37 == de.f ? 1 : 0);
                var10 = py.c(var1.b) - (var37 == de.b ? 1 : 0);
                var11 = py.c(var1.c) - (var37 == de.d ? 1 : 0);
                var12 = new cw(var9, var10, var11);
                aju var38 = this.c(var12);
                int var39 = this.g(var12);
                if (!var4 || var38.a(this, var12) != null) {
                    if (var38.a(var39, var3)) {
                        bbe var40 = var38.a(this, var12, var1, var2);
                        if (var40 != null) {
                            return var40;
                        }
                    } else {
                        var42 = new bbe(bbf.a, var1, var37, var12);
                    }
                }
            }

            return var5 ? var42 : null;
        } else {
            return null;
        }
    }

    public void a(ru var1, String var2, float var3, float var4) {
        for (int var5 = 0; var5 < this.t.size(); var5++) {
            ((aht)this.t.get(var5)).a(var2, var1.s, var1.t - var1.L, var1.u, var3, var4);
        }
    }

    public void a(zh var1, String var2, float var3, float var4) {
        for (int var5 = 0; var5 < this.t.size(); var5++) {
            ((aht)this.t.get(var5)).a(var1, var2, var1.s, var1.t - var1.L, var1.u, var3, var4);
        }
    }

    public void a(double var1, double var3, double var5, String var7, float var8, float var9) {
        for (int var10 = 0; var10 < this.t.size(); var10++) {
            ((aht)this.t.get(var10)).a(var7, var1, var3, var5, var8, var9);
        }
    }

    public void a(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
    }

    public void a(cw var1, String var2) {
        for (int var3 = 0; var3 < this.t.size(); var3++) {
            ((aht)this.t.get(var3)).a(var2, var1);
        }
    }

    public void a(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        for (int var14 = 0; var14 < this.t.size(); var14++) {
            ((aht)this.t.get(var14)).a(var1, var2, var4, var6, var8, var10, var12);
        }
    }

    public boolean c(ru var1) {
        this.j.add(var1);
        return true;
    }

    public boolean d(ru var1) {
        int var2 = py.c(var1.s / 16.0);
        int var3 = py.c(var1.u / 16.0);
        boolean var4 = var1.n;
        if (var1 instanceof zh) {
            var4 = true;
        }

        if (!var4 && !this.a(var2, var3)) {
            return false;
        }

        if (var1 instanceof zh) {
            zh var5 = (zh)var1;
            this.i.add(var5);
            this.d();
        }

        this.b(var2, var3).a(var1);
        this.f.add(var1);
        this.a(var1);
        return true;
    }

    protected void a(ru var1) {
        for (int var2 = 0; var2 < this.t.size(); var2++) {
            ((aht)this.t.get(var2)).a(var1);
        }
    }

    protected void b(ru var1) {
        for (int var2 = 0; var2 < this.t.size(); var2++) {
            ((aht)this.t.get(var2)).b(var1);
        }
    }

    public void e(ru var1) {
        if (var1.l != null) {
            var1.l.a((ru)null);
        }

        if (var1.m != null) {
            var1.a((ru)null);
        }

        var1.E();
        if (var1 instanceof zh) {
            this.i.remove(var1);
            this.d();
        }
    }

    public void f(ru var1) {
        var1.E();
        if (var1 instanceof zh) {
            this.i.remove(var1);
            this.d();
        }

        int var2 = var1.ah;
        int var3 = var1.aj;
        if (var1.ag && this.a(var2, var3)) {
            this.b(var2, var3).b(var1);
        }

        this.f.remove(var1);
        this.b(var1);
    }

    public void a(aht var1) {
        this.t.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public void b(aht var1) {
        this.t.remove(var1);
    }

    public List a(ru var1, bbd var2) {
        ArrayList var3 = Lists.newArrayList();
        int var4 = py.c(var2.a);
        int var5 = py.c(var2.d + 1.0);
        int var6 = py.c(var2.b);
        int var7 = py.c(var2.e + 1.0);
        int var8 = py.c(var2.c);
        int var9 = py.c(var2.f + 1.0);

        for (int var10 = var4; var10 < var5; var10++) {
            for (int var11 = var8; var11 < var9; var11++) {
                if (this.e(new cw(var10, 64, var11))) {
                    for (int var12 = var6 - 1; var12 < var7; var12++) {
                        cw var14 = new cw(var10, var12, var11);
                        aju var13;
                        if (var10 >= -30000000 && var10 < 30000000 && var11 >= -30000000 && var11 < 30000000) {
                            var13 = this.c(var14);
                        } else {
                            var13 = ajz.b;
                        }

                        var13.a(this, var14, var2, var3, var1);
                    }
                }
            }
        }

        double var15 = 0.25;
        List var16 = this.b(var1, var2.b(var15, var15, var15));

        for (int var17 = 0; var17 < var16.size(); var17++) {
            bbd var18 = ((ru)var16.get(var17)).M();
            if (var18 != null && var18.b(var2)) {
                var3.add(var18);
            }

            var18 = var1.h((ru)var16.get(var17));
            if (var18 != null && var18.b(var2)) {
                var3.add(var18);
            }
        }

        return var3;
    }

    public List a(bbd var1) {
        ArrayList var2 = Lists.newArrayList();
        int var3 = py.c(var1.a);
        int var4 = py.c(var1.d + 1.0);
        int var5 = py.c(var1.b);
        int var6 = py.c(var1.e + 1.0);
        int var7 = py.c(var1.c);
        int var8 = py.c(var1.f + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var7; var10 < var8; var10++) {
                if (this.e(new cw(var9, 64, var10))) {
                    for (int var11 = var5 - 1; var11 < var6; var11++) {
                        cw var13 = new cw(var9, var11, var10);
                        aju var12;
                        if (var9 >= -30000000 && var9 < 30000000 && var10 >= -30000000 && var10 < 30000000) {
                            var12 = this.c(var13);
                        } else {
                            var12 = ajz.h;
                        }

                        var12.a(this, var13, var1, var2, null);
                    }
                }
            }
        }

        return var2;
    }

    public int a(float var1) {
        float var2 = this.c(var1);
        float var3 = 1.0F - (py.b(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.j(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.h(var1) * 5.0F / 16.0));
        var3 = 1.0F - var3;
        return (int)(var3 * 11.0F);
    }

    public float c(float var1) {
        return this.s.a(this.w.g(), var1);
    }

    @Environment(EnvType.CLIENT)
    public float b(float var1) {
        float var2 = this.c(var1);
        float var3 = 1.0F - (py.b(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.j(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.h(var1) * 5.0F / 16.0));
        return var3 * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public bbg a(ru var1, float var2) {
        float var3 = this.c(var2);
        float var4 = py.b(var3 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        int var5 = py.c(var1.s);
        int var6 = py.c(var1.t);
        int var7 = py.c(var1.u);
        cw var8 = new cw(var5, var6, var7);
        aif var9 = this.a(var8);
        float var10 = var9.a(var8);
        int var11 = var9.a(var10);
        float var12 = (var11 >> 16 & 0xFF) / 255.0F;
        float var13 = (var11 >> 8 & 0xFF) / 255.0F;
        float var14 = (var11 & 0xFF) / 255.0F;
        var12 *= var4;
        var13 *= var4;
        var14 *= var4;
        float var15 = this.j(var2);
        if (var15 > 0.0F) {
            float var16 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.6F;
            float var17 = 1.0F - var15 * 0.75F;
            var12 = var12 * var17 + var16 * (1.0F - var17);
            var13 = var13 * var17 + var16 * (1.0F - var17);
            var14 = var14 * var17 + var16 * (1.0F - var17);
        }

        float var22 = this.h(var2);
        if (var22 > 0.0F) {
            float var23 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.2F;
            float var18 = 1.0F - var22 * 0.75F;
            var12 = var12 * var18 + var23 * (1.0F - var18);
            var13 = var13 * var18 + var23 * (1.0F - var18);
            var14 = var14 * var18 + var23 * (1.0F - var18);
        }

        if (this.H > 0) {
            float var24 = this.H - var2;
            if (var24 > 1.0F) {
                var24 = 1.0F;
            }

            var24 *= 0.45F;
            var12 = var12 * (1.0F - var24) + 0.8F * var24;
            var13 = var13 * (1.0F - var24) + 0.8F * var24;
            var14 = var14 * (1.0F - var24) + 1.0F * var24;
        }

        return new bbg(var12, var13, var14);
    }

    @Environment(EnvType.CLIENT)
    public int x() {
        return this.s.a(this.w.g());
    }

    public float y() {
        return arr.a[this.s.a(this.w.g())];
    }

    public float d(float var1) {
        float var2 = this.c(var1);
        return var2 * (float) Math.PI * 2.0F;
    }

    @Environment(EnvType.CLIENT)
    public bbg e(float var1) {
        float var2 = this.c(var1);
        float var3 = py.b(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        float var4 = (float)(this.c >> 16 & 255L) / 255.0F;
        float var5 = (float)(this.c >> 8 & 255L) / 255.0F;
        float var6 = (float)(this.c & 255L) / 255.0F;
        float var7 = this.j(var1);
        if (var7 > 0.0F) {
            float var8 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.6F;
            float var9 = 1.0F - var7 * 0.95F;
            var4 = var4 * var9 + var8 * (1.0F - var9);
            var5 = var5 * var9 + var8 * (1.0F - var9);
            var6 = var6 * var9 + var8 * (1.0F - var9);
        }

        var4 *= var3 * 0.9F + 0.1F;
        var5 *= var3 * 0.9F + 0.1F;
        var6 *= var3 * 0.85F + 0.15F;
        float var14 = this.h(var1);
        if (var14 > 0.0F) {
            float var15 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.2F;
            float var10 = 1.0F - var14 * 0.95F;
            var4 = var4 * var10 + var15 * (1.0F - var10);
            var5 = var5 * var10 + var15 * (1.0F - var10);
            var6 = var6 * var10 + var15 * (1.0F - var10);
        }

        return new bbg(var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    public bbg f(float var1) {
        float var2 = this.c(var1);
        return this.s.b(var2, var1);
    }

    public cw p(cw var1) {
        return this.f(var1).h(var1);
    }

    public cw q(cw var1) {
        aqz var2 = this.f(var1);
        cw var3 = new cw(var1.n(), var2.g() + 16, var1.p());

        while (var3.o() >= 0) {
            cw var4 = var3.b();
            ayc var5 = var2.a(var4).o();
            if (var5.c() && var5 != ayc.j) {
                break;
            }

            var3 = var4;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    public float g(float var1) {
        float var2 = this.c(var1);
        float var3 = 1.0F - (py.b(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return var3 * var3 * 0.5F;
    }

    public void a(cw var1, aju var2, int var3) {
    }

    public void a(cw var1, aju var2, int var3, int var4) {
    }

    public void b(cw var1, aju var2, int var3, int var4) {
    }

    public void i() {
        this.A.a("entities");
        this.A.a("global");

        for (int var1 = 0; var1 < this.j.size(); var1++) {
            ru var2 = (ru)this.j.get(var1);

            try {
                var2.aa++;
                var2.m_();
            } catch (Throwable var8) {
                b var4 = b.a(var8, "Ticking entity");
                j var5 = var4.a("Entity being ticked");
                if (var2 == null) {
                    var5.a("Entity", "~~NULL~~");
                } else {
                    var2.a(var5);
                }

                throw new q(var4);
            }

            if (var2.K) {
                this.j.remove(var1--);
            }
        }

        this.A.c("remove");
        this.f.removeAll(this.g);

        for (int var9 = 0; var9 < this.g.size(); var9++) {
            ru var13 = (ru)this.g.get(var9);
            int var3 = var13.ah;
            int var19 = var13.aj;
            if (var13.ag && this.a(var3, var19)) {
                this.b(var3, var19).b(var13);
            }
        }

        for (int var10 = 0; var10 < this.g.size(); var10++) {
            this.b((ru)this.g.get(var10));
        }

        this.g.clear();
        this.A.c("regular");

        for (int var11 = 0; var11 < this.f.size(); var11++) {
            ru var14 = (ru)this.f.get(var11);
            if (var14.m != null) {
                if (!var14.m.K && var14.m.l == var14) {
                    continue;
                }

                var14.m.l = null;
                var14.m = null;
            }

            this.A.a("tick");
            if (!var14.K) {
                try {
                    this.g(var14);
                } catch (Throwable var7) {
                    b var20 = b.a(var7, "Ticking entity");
                    j var23 = var20.a("Entity being ticked");
                    var14.a(var23);
                    throw new q(var20);
                }
            }

            this.A.b();
            this.A.a("remove");
            if (var14.K) {
                int var17 = var14.ah;
                int var21 = var14.aj;
                if (var14.ag && this.a(var17, var21)) {
                    this.b(var17, var21).b(var14);
                }

                this.f.remove(var11--);
                this.b(var14);
            }

            this.A.b();
        }

        this.A.c("blockEntities");
        this.K = true;
        Iterator var12 = this.h.iterator();

        while (var12.hasNext()) {
            app var15 = (app)var12.next();
            if (!var15.y() && var15.u() && this.e(var15.w())) {
                try {
                    var15.n();
                } catch (Throwable var6) {
                    b var22 = b.a(var6, "Ticking block entity");
                    j var24 = var22.a("Block entity being ticked");
                    var15.a(var24);
                    throw new q(var22);
                }
            }

            if (var15.y()) {
                var12.remove();
                if (this.e(var15.w())) {
                    this.f(var15.w()).f(var15.w());
                }
            }
        }

        this.K = false;
        if (!this.b.isEmpty()) {
            this.h.removeAll(this.b);
            this.b.clear();
        }

        this.A.c("pendingBlockEntities");
        if (!this.a.isEmpty()) {
            for (int var16 = 0; var16 < this.a.size(); var16++) {
                app var18 = (app)this.a.get(var16);
                if (!var18.y()) {
                    if (!this.h.contains(var18)) {
                        this.a(var18);
                    }

                    if (this.e(var18.w())) {
                        this.f(var18.w()).a(var18.w(), var18);
                    }

                    this.i(var18.w());
                }
            }

            this.a.clear();
        }

        this.A.b();
        this.A.b();
    }

    public boolean a(app var1) {
        return this.h.add(var1);
    }

    public void a(Collection var1) {
        if (this.K) {
            this.a.addAll(var1);
        } else {
            this.h.addAll(var1);
        }
    }

    public void g(ru var1) {
        this.a(var1, true);
    }

    public void a(ru var1, boolean var2) {
        int var3 = py.c(var1.s);
        int var4 = py.c(var1.u);
        byte var5 = 32;
        if (!var2 || this.a(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5)) {
            var1.S = var1.s;
            var1.T = var1.t;
            var1.U = var1.u;
            var1.A = var1.y;
            var1.B = var1.z;
            if (var2 && var1.ag) {
                var1.aa++;
                if (var1.m != null) {
                    var1.ac();
                } else {
                    var1.m_();
                }
            }

            this.A.a("chunkCheck");
            if (Double.isNaN(var1.s) || Double.isInfinite(var1.s)) {
                var1.s = var1.S;
            }

            if (Double.isNaN(var1.t) || Double.isInfinite(var1.t)) {
                var1.t = var1.T;
            }

            if (Double.isNaN(var1.u) || Double.isInfinite(var1.u)) {
                var1.u = var1.U;
            }

            if (Double.isNaN(var1.z) || Double.isInfinite(var1.z)) {
                var1.z = var1.B;
            }

            if (Double.isNaN(var1.y) || Double.isInfinite(var1.y)) {
                var1.y = var1.A;
            }

            int var6 = py.c(var1.s / 16.0);
            int var7 = py.c(var1.t / 16.0);
            int var8 = py.c(var1.u / 16.0);
            if (!var1.ag || var1.ah != var6 || var1.ai != var7 || var1.aj != var8) {
                if (var1.ag && this.a(var1.ah, var1.aj)) {
                    this.b(var1.ah, var1.aj).a(var1, var1.ai);
                }

                if (this.a(var6, var8)) {
                    var1.ag = true;
                    this.b(var6, var8).a(var1);
                } else {
                    var1.ag = false;
                }
            }

            this.A.b();
            if (var2 && var1.ag && var1.l != null) {
                if (!var1.l.K && var1.l.m == var1) {
                    this.g(var1.l);
                } else {
                    var1.l.m = null;
                    var1.l = null;
                }
            }
        }
    }

    public boolean b(bbd var1) {
        return this.a(var1, (ru)null);
    }

    public boolean a(bbd var1, ru var2) {
        List var3 = this.b(null, var1);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            ru var5 = (ru)var3.get(var4);
            if (!var5.K && var5.k && var5 != var2) {
                return false;
            }
        }

        return true;
    }

    public boolean c(bbd var1) {
        int var2 = py.c(var1.a);
        int var3 = py.c(var1.d + 1.0);
        int var4 = py.c(var1.b);
        int var5 = py.c(var1.e + 1.0);
        int var6 = py.c(var1.c);
        int var7 = py.c(var1.f + 1.0);
        if (var1.a < 0.0) {
            var2--;
        }

        if (var1.b < 0.0) {
            var4--;
        }

        if (var1.c < 0.0) {
            var6--;
        }

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var4; var9 < var5; var9++) {
                for (int var10 = var6; var10 < var7; var10++) {
                    aju var11 = this.c(new cw(var8, var9, var10));
                    if (var11.o() != ayc.a) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean d(bbd var1) {
        int var2 = py.c(var1.a);
        int var3 = py.c(var1.d + 1.0);
        int var4 = py.c(var1.b);
        int var5 = py.c(var1.e + 1.0);
        int var6 = py.c(var1.c);
        int var7 = py.c(var1.f + 1.0);
        if (var1.a < 0.0) {
            var2--;
        }

        if (var1.b < 0.0) {
            var4--;
        }

        if (var1.c < 0.0) {
            var6--;
        }

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var4; var9 < var5; var9++) {
                for (int var10 = var6; var10 < var7; var10++) {
                    aju var11 = this.c(new cw(var8, var9, var10));
                    if (var11.o().d()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean e(bbd var1) {
        int var2 = py.c(var1.a);
        int var3 = py.c(var1.d + 1.0);
        int var4 = py.c(var1.b);
        int var5 = py.c(var1.e + 1.0);
        int var6 = py.c(var1.c);
        int var7 = py.c(var1.f + 1.0);
        if (this.a(var2, var4, var6, var3, var5, var7)) {
            for (int var8 = var2; var8 < var3; var8++) {
                for (int var9 = var4; var9 < var5; var9++) {
                    for (int var10 = var6; var10 < var7; var10++) {
                        aju var11 = this.c(new cw(var8, var9, var10));
                        if (var11 == ajz.ab || var11 == ajz.k || var11 == ajz.l) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean a(bbd var1, ayc var2, ru var3) {
        int var4 = py.c(var1.a);
        int var5 = py.c(var1.d + 1.0);
        int var6 = py.c(var1.b);
        int var7 = py.c(var1.e + 1.0);
        int var8 = py.c(var1.c);
        int var9 = py.c(var1.f + 1.0);
        if (!this.a(var4, var6, var8, var5, var7, var9)) {
            return false;
        }

        boolean var10 = false;
        bbg var11 = new bbg(0.0, 0.0, 0.0);

        for (int var12 = var4; var12 < var5; var12++) {
            for (int var13 = var6; var13 < var7; var13++) {
                for (int var14 = var8; var14 < var9; var14++) {
                    cw var15 = new cw(var12, var13, var14);
                    aju var16 = this.c(var15);
                    if (var16.o() == var2) {
                        double var17 = var13 + 1 - amo.b(this.g(var15));
                        if (var7 >= var17) {
                            var10 = true;
                            var11 = var16.a(this, var15, var3, var11);
                        }
                    }
                }
            }
        }

        if (var11.b() > 0.0 && var3.aC()) {
            var11 = var11.a();
            double var20 = 0.014;
            var3.v = var3.v + var11.a * var20;
            var3.w = var3.w + var11.b * var20;
            var3.x = var3.x + var11.c * var20;
        }

        return var10;
    }

    public boolean a(bbd var1, ayc var2) {
        int var3 = py.c(var1.a);
        int var4 = py.c(var1.d + 1.0);
        int var5 = py.c(var1.b);
        int var6 = py.c(var1.e + 1.0);
        int var7 = py.c(var1.c);
        int var8 = py.c(var1.f + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var5; var10 < var6; var10++) {
                for (int var11 = var7; var11 < var8; var11++) {
                    if (this.c(new cw(var9, var10, var11)).o() == var2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean b(bbd var1, ayc var2) {
        int var3 = py.c(var1.a);
        int var4 = py.c(var1.d + 1.0);
        int var5 = py.c(var1.b);
        int var6 = py.c(var1.e + 1.0);
        int var7 = py.c(var1.c);
        int var8 = py.c(var1.f + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var5; var10 < var6; var10++) {
                for (int var11 = var7; var11 < var8; var11++) {
                    cw var12 = new cw(var9, var10, var11);
                    aju var13 = this.c(var12);
                    if (var13.o() == var2) {
                        int var14 = this.g(var12);
                        double var15 = var10 + 1;
                        if (var14 < 8) {
                            var15 = var10 + 1 - var14 / 8.0;
                        }

                        if (var15 >= var1.b) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public ahi a(ru var1, double var2, double var4, double var6, float var8, boolean var9) {
        return this.a(var1, var2, var4, var6, var8, false, var9);
    }

    public ahi a(ru var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        ahi var11 = new ahi(this, var1, var2, var4, var6, var8, var9, var10);
        var11.a();
        var11.a(true);
        return var11;
    }

    public float a(bbg var1, bbd var2) {
        double var3 = 1.0 / ((var2.d - var2.a) * 2.0 + 1.0);
        double var5 = 1.0 / ((var2.e - var2.b) * 2.0 + 1.0);
        double var7 = 1.0 / ((var2.f - var2.c) * 2.0 + 1.0);
        if (!(var3 < 0.0) && !(var5 < 0.0) && !(var7 < 0.0)) {
            int var9 = 0;
            int var10 = 0;

            for (float var11 = 0.0F; var11 <= 1.0F; var11 = (float)(var11 + var3)) {
                for (float var12 = 0.0F; var12 <= 1.0F; var12 = (float)(var12 + var5)) {
                    for (float var13 = 0.0F; var13 <= 1.0F; var13 = (float)(var13 + var7)) {
                        double var14 = var2.a + (var2.d - var2.a) * var11;
                        double var16 = var2.b + (var2.e - var2.b) * var12;
                        double var18 = var2.c + (var2.f - var2.c) * var13;
                        if (this.a(new bbg(var14, var16, var18), var1) == null) {
                            var9++;
                        }

                        var10++;
                    }
                }
            }

            return (float)var9 / var10;
        } else {
            return 0.0F;
        }
    }

    public boolean a(zh var1, cw var2, de var3) {
        var2 = var2.a(var3);
        if (this.c(var2) == ajz.ab) {
            this.a(var1, 1004, var2, 0);
            this.h(var2);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public String z() {
        return "All: " + this.f.size();
    }

    @Environment(EnvType.CLIENT)
    public String A() {
        return this.u.f();
    }

    @Override
    public app r(cw var1) {
        if (!this.E(var1)) {
            return null;
        }

        app var2 = null;
        if (this.K) {
            for (int var3 = 0; var3 < this.a.size(); var3++) {
                app var4 = (app)this.a.get(var3);
                if (!var4.y() && var4.w().equals(var1)) {
                    var2 = var4;
                    break;
                }
            }
        }

        if (var2 == null) {
            var2 = this.f(var1).e(var1);
        }

        if (var2 == null) {
            for (int var5 = 0; var5 < this.a.size(); var5++) {
                app var6 = (app)this.a.get(var5);
                if (!var6.y() && var6.w().equals(var1)) {
                    var2 = var6;
                    break;
                }
            }
        }

        return var2;
    }

    public void a(cw var1, app var2) {
        if (var2 != null && !var2.y()) {
            if (this.K) {
                var2.a(var1);
                Iterator var3 = this.a.iterator();

                while (var3.hasNext()) {
                    app var4 = (app)var3.next();
                    if (var4.w().equals(var1)) {
                        var4.z();
                        var3.remove();
                    }
                }

                this.a.add(var2);
            } else {
                this.a(var2);
                this.f(var1).a(var1, var2);
            }
        }
    }

    public void s(cw var1) {
        app var2 = this.r(var1);
        if (var2 != null && this.K) {
            var2.z();
            this.a.remove(var2);
        } else {
            if (var2 != null) {
                this.a.remove(var2);
                this.h.remove(var2);
            }

            this.f(var1).f(var1);
        }
    }

    public void b(app var1) {
        this.b.add(var1);
    }

    public boolean t(cw var1) {
        bbd var2 = this.c(var1).a(this, var1);
        return var2 != null && var2.a() >= 1.0;
    }

    public static boolean a(ahw var0, cw var1) {
        aju var2 = var0.c(var1);
        int var3 = var0.g(var1);
        if (var2.o().k() && var2.d()) {
            return true;
        } else if (var2 instanceof aop) {
            return (var3 & 4) == 4;
        } else if (var2 instanceof ama) {
            return (var3 & 8) == 8;
        } else if (var2 instanceof ame) {
            return true;
        } else {
            return var2 instanceof aok ? (var3 & 7) == 7 : false;
        }
    }

    public boolean c(cw var1, boolean var2) {
        if (!this.E(var1)) {
            return var2;
        }

        aqz var3 = this.u.a(var1);
        if (var3.f()) {
            return var2;
        }

        aju var4 = this.c(var1);
        return var4.o().k() && var4.d();
    }

    public void B() {
        int var1 = this.a(1.0F);
        if (var1 != this.d) {
            this.d = var1;
        }
    }

    public void a(boolean var1, boolean var2) {
        this.E = var1;
        this.F = var2;
    }

    public void c() {
        this.p();
    }

    protected void C() {
        if (this.w.p()) {
            this.o = 1.0F;
            if (this.w.n()) {
                this.q = 1.0F;
            }
        }
    }

    protected void p() {
        if (!this.s.p()) {
            if (!this.C) {
                int var1 = this.w.o();
                if (var1 <= 0) {
                    if (this.w.n()) {
                        this.w.f(this.r.nextInt(12000) + 3600);
                    } else {
                        this.w.f(this.r.nextInt(168000) + 12000);
                    }
                } else {
                    this.w.f(--var1);
                    if (var1 <= 0) {
                        this.w.a(!this.w.n());
                    }
                }

                this.p = this.q;
                if (this.w.n()) {
                    this.q = (float)(this.q + 0.01);
                } else {
                    this.q = (float)(this.q - 0.01);
                }

                this.q = py.a(this.q, 0.0F, 1.0F);
                int var2 = this.w.q();
                if (var2 <= 0) {
                    if (this.w.p()) {
                        this.w.g(this.r.nextInt(12000) + 12000);
                    } else {
                        this.w.g(this.r.nextInt(168000) + 12000);
                    }
                } else {
                    this.w.g(--var2);
                    if (var2 <= 0) {
                        this.w.b(!this.w.p());
                    }
                }

                this.n = this.o;
                if (this.w.p()) {
                    this.o = (float)(this.o + 0.01);
                } else {
                    this.o = (float)(this.o - 0.01);
                }

                this.o = py.a(this.o, 0.0F, 1.0F);
            }
        }
    }

    protected void D() {
        this.D.clear();
        this.A.a("buildList");

        for (int var1 = 0; var1 < this.i.size(); var1++) {
            zh var2 = (zh)this.i.get(var1);
            int var3 = py.c(var2.s / 16.0);
            int var4 = py.c(var2.u / 16.0);
            int var5 = this.q();

            for (int var6 = -var5; var6 <= var5; var6++) {
                for (int var7 = -var5; var7 <= var5; var7++) {
                    this.D.add(new ahg(var6 + var3, var7 + var4));
                }
            }
        }

        this.A.b();
        if (this.J > 0) {
            this.J--;
        }

        this.A.a("playerCheckLight");
        if (!this.i.isEmpty()) {
            int var8 = this.r.nextInt(this.i.size());
            zh var9 = (zh)this.i.get(var8);
            int var10 = py.c(var9.s) + this.r.nextInt(11) - 5;
            int var11 = py.c(var9.t) + this.r.nextInt(11) - 5;
            int var12 = py.c(var9.u) + this.r.nextInt(11) - 5;
            this.w(new cw(var10, var11, var12));
        }

        this.A.b();
    }

    protected abstract int q();

    protected void a(int var1, int var2, aqz var3) {
        this.A.c("moodSound");
        if (this.J == 0 && !this.C) {
            this.l = this.l * 3 + 1013904223;
            int var4 = this.l >> 2;
            int var5 = var4 & 15;
            int var6 = var4 >> 8 & 15;
            int var7 = var4 >> 16 & 0xFF;
            cw var8 = new cw(var5, var7, var6);
            aju var9 = var3.a(var8);
            var5 += var1;
            var6 += var2;
            if (var9.o() == ayc.a && this.k(var8) <= this.r.nextInt(8) && this.b(ahy.a, var8) <= 0) {
                zh var10 = this.a(var5 + 0.5, var7 + 0.5, var6 + 0.5, 8.0);
                if (var10 != null && var10.e(var5 + 0.5, var7 + 0.5, var6 + 0.5) > 4.0) {
                    this.a(var5 + 0.5, var7 + 0.5, var6 + 0.5, "ambient.cave.cave", 0.7F, 0.8F + this.r.nextFloat() * 0.2F);
                    this.J = this.r.nextInt(12000) + 6000;
                }
            }
        }

        this.A.c("checkLight");
        var3.m();
    }

    protected void h() {
        this.D();
    }

    public void a(aju var1, cw var2, Random var3) {
        this.e = true;
        var1.b(this, var2, var3);
        this.e = false;
    }

    public boolean u(cw var1) {
        return this.d(var1, false);
    }

    public boolean v(cw var1) {
        return this.d(var1, true);
    }

    public boolean d(cw var1, boolean var2) {
        aif var3 = this.a(var1);
        float var4 = var3.a(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (var1.o() >= 0 && var1.o() < 256 && this.b(ahy.b, var1) < 10) {
            aju var5 = this.c(var1);
            if ((var5 == ajz.j || var5 == ajz.i) && this.g(var1) == 0) {
                if (!var2) {
                    return true;
                }

                boolean var6 = this.F(var1.e()) && this.F(var1.f()) && this.F(var1.c()) && this.F(var1.d());
                if (!var6) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean F(cw var1) {
        return this.c(var1).o() == ayc.h;
    }

    public boolean e(cw var1, boolean var2) {
        aif var3 = this.a(var1);
        float var4 = var3.a(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (!var2) {
            return true;
        }

        if (var1.o() >= 0 && var1.o() < 256 && this.b(ahy.b, var1) < 10) {
            aju var5 = this.c(var1);
            if (var5.o() == ayc.a && ajz.aC.b(this, var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean w(cw var1) {
        boolean var2 = false;
        if (!this.s.p()) {
            var2 |= this.c(ahy.a, var1);
        }

        return var2 | this.c(ahy.b, var1);
    }

    private int a(cw var1, ahy var2) {
        if (var2 == ahy.a && this.j(var1)) {
            return 15;
        }

        aju var3 = this.c(var1);
        int var4 = var2 == ahy.a ? 0 : var3.m();
        int var5 = var3.k();
        if (var5 >= 15 && var3.m() > 0) {
            var5 = 1;
        }

        if (var5 < 1) {
            var5 = 1;
        }

        if (var5 >= 15) {
            return 0;
        }

        if (var4 >= 14) {
            return var4;
        }

        for (de var9 : de.values()) {
            cw var10 = var1.a(var9);
            int var11 = this.b(var2, var10) - var5;
            if (var11 > var4) {
                var4 = var11;
            }

            if (var4 >= 14) {
                return var4;
            }
        }

        return var4;
    }

    public boolean c(ahy var1, cw var2) {
        if (!this.a(var2, 17)) {
            return false;
        }

        int var3 = 0;
        int var4 = 0;
        this.A.a("getBrightness");
        int var5 = this.b(var1, var2);
        int var6 = this.a(var2, var1);
        int var7 = var2.n();
        int var8 = var2.o();
        int var9 = var2.p();
        if (var6 > var5) {
            this.G[var4++] = 133152;
        } else if (var6 < var5) {
            this.G[var4++] = 133152 | var5 << 18;

            while (var3 < var4) {
                int var10 = this.G[var3++];
                int var11 = (var10 & 63) - 32 + var7;
                int var12 = (var10 >> 6 & 63) - 32 + var8;
                int var13 = (var10 >> 12 & 63) - 32 + var9;
                int var14 = var10 >> 18 & 15;
                cw var15 = new cw(var11, var12, var13);
                int var16 = this.b(var1, var15);
                if (var16 == var14) {
                    this.a(var1, var15, 0);
                    if (var14 > 0) {
                        int var17 = py.a(var11 - var7);
                        int var18 = py.a(var12 - var8);
                        int var19 = py.a(var13 - var9);
                        if (var17 + var18 + var19 < 17) {
                            for (de var23 : de.values()) {
                                int var24 = var11 + var23.f();
                                int var25 = var12 + var23.g();
                                int var26 = var13 + var23.h();
                                cw var27 = new cw(var24, var25, var26);
                                int var28 = Math.max(1, this.c(var27).k());
                                var16 = this.b(var1, var27);
                                if (var16 == var14 - var28 && var4 < this.G.length) {
                                    this.G[var4++] = var24 - var7 + 32 | var25 - var8 + 32 << 6 | var26 - var9 + 32 << 12 | var14 - var28 << 18;
                                }
                            }
                        }
                    }
                }
            }

            var3 = 0;
        }

        this.A.b();
        this.A.a("checkedPosition < toCheckCount");

        while (var3 < var4) {
            int var29 = this.G[var3++];
            int var30 = (var29 & 63) - 32 + var7;
            int var31 = (var29 >> 6 & 63) - 32 + var8;
            int var32 = (var29 >> 12 & 63) - 32 + var9;
            cw var33 = new cw(var30, var31, var32);
            int var34 = this.b(var1, var33);
            int var36 = this.a(var33, var1);
            if (var36 != var34) {
                this.a(var1, var33, var36);
                if (var36 > var34) {
                    int var37 = Math.abs(var30 - var7);
                    int var38 = Math.abs(var31 - var8);
                    int var39 = Math.abs(var32 - var9);
                    boolean var40 = var4 < this.G.length - 6;
                    if (var37 + var38 + var39 < 17 && var40) {
                        if (this.b(var1, var33.e()) < var36) {
                            this.G[var4++] = var30 - 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.b(var1, var33.f()) < var36) {
                            this.G[var4++] = var30 + 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.b(var1, var33.b()) < var36) {
                            this.G[var4++] = var30 - var7 + 32 + (var31 - 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.b(var1, var33.a()) < var36) {
                            this.G[var4++] = var30 - var7 + 32 + (var31 + 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.b(var1, var33.c()) < var36) {
                            this.G[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - 1 - var9 + 32 << 12);
                        }

                        if (this.b(var1, var33.d()) < var36) {
                            this.G[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 + 1 - var9 + 32 << 12);
                        }
                    }
                }
            }
        }

        this.A.b();
        return true;
    }

    public boolean a(boolean var1) {
        return false;
    }

    public List a(aqz var1, boolean var2) {
        return null;
    }

    public List a(atz var1, boolean var2) {
        return null;
    }

    public List b(ru var1, bbd var2) {
        return this.a(var1, var2, null);
    }

    public List a(ru var1, bbd var2, sf var3) {
        ArrayList var4 = Lists.newArrayList();
        int var5 = py.c((var2.a - 2.0) / 16.0);
        int var6 = py.c((var2.d + 2.0) / 16.0);
        int var7 = py.c((var2.c - 2.0) / 16.0);
        int var8 = py.c((var2.f + 2.0) / 16.0);

        for (int var9 = var5; var9 <= var6; var9++) {
            for (int var10 = var7; var10 <= var8; var10++) {
                if (this.a(var9, var10)) {
                    this.b(var9, var10).a(var1, var2, var4, var3);
                }
            }
        }

        return var4;
    }

    public List a(Class var1, sf var2) {
        ArrayList var3 = Lists.newArrayList();

        for (ru var5 : this.f) {
            if (var1.isAssignableFrom(var5.getClass()) && var2.a(var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public List a(Class var1, bbd var2) {
        return this.a(var1, var2, (sf)null);
    }

    public List a(Class var1, bbd var2, sf var3) {
        int var4 = py.c((var2.a - 2.0) / 16.0);
        int var5 = py.c((var2.d + 2.0) / 16.0);
        int var6 = py.c((var2.c - 2.0) / 16.0);
        int var7 = py.c((var2.f + 2.0) / 16.0);
        ArrayList var8 = Lists.newArrayList();

        for (int var9 = var4; var9 <= var5; var9++) {
            for (int var10 = var6; var10 <= var7; var10++) {
                if (this.a(var9, var10)) {
                    this.b(var9, var10).a(var1, var2, var8, var3);
                }
            }
        }

        return var8;
    }

    public ru a(Class var1, bbd var2, ru var3) {
        List var4 = this.a(var1, var2);
        ru var5 = null;
        double var6 = Double.MAX_VALUE;

        for (int var8 = 0; var8 < var4.size(); var8++) {
            ru var9 = (ru)var4.get(var8);
            if (var9 != var3) {
                double var10 = var3.f(var9);
                if (!(var10 > var6)) {
                    var5 = var9;
                    var6 = var10;
                }
            }
        }

        return var5;
    }

    public ru a(int var1) {
        return (ru)this.k.a(var1);
    }

    public void b(cw var1, app var2) {
        if (this.e(var1)) {
            this.f(var1).e();
        }
    }

    @Environment(EnvType.CLIENT)
    public List E() {
        return this.f;
    }

    public int a(Class var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < this.f.size(); var3++) {
            ru var4 = (ru)this.f.get(var3);
            if ((!(var4 instanceof ss) || !((ss)var4).bL()) && var1.isAssignableFrom(var4.getClass())) {
                var2++;
            }
        }

        return var2;
    }

    public void a(List var1) {
        this.f.addAll(var1);

        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.a((ru)var1.get(var2));
        }
    }

    public void b(List var1) {
        this.g.addAll(var1);
    }

    public boolean a(aju var1, cw var2, boolean var3, de var4, ru var5, ado var6) {
        aju var7 = this.c(var2);
        bbd var8 = var3 ? null : var1.a(this, var2);
        if (var8 != null && !this.a(var8, var5)) {
            return false;
        } else {
            return var7.o() == ayc.q && var1 == ajz.bQ ? true : var7.o().j() && var1.a(this, var2, var4, var6);
        }
    }

    public azo a(ru var1, ru var2, float var3, boolean var4, boolean var5, boolean var6, boolean var7) {
        this.A.a("pathfind");
        cw var8 = new cw(var1).a();
        int var9 = (int)(var3 + 16.0F);
        aic var10 = new aic(this, var8.a(-var9, -var9, -var9), var8.a(var9, var9, var9), 0);
        azo var11 = new azp(var10, var4, var5, var6, var7).a(var1, var2, var3);
        this.A.b();
        return var11;
    }

    public azo a(ru var1, cw var2, float var3, boolean var4, boolean var5, boolean var6, boolean var7) {
        this.A.a("pathfind");
        cw var8 = new cw(var1);
        int var9 = (int)(var3 + 8.0F);
        aic var10 = new aic(this, var8.a(-var9, -var9, -var9), var8.a(var9, var9, var9), 0);
        azo var11 = new azp(var10, var4, var5, var6, var7).a(var1, var2, var3);
        this.A.b();
        return var11;
    }

    @Override
    public int a(cw var1, de var2) {
        return this.c(var1).c(this, var1, var2);
    }

    public int x(cw var1) {
        int var2 = 0;
        var2 = Math.max(var2, this.a(var1.b(), de.a));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.a(var1.a(), de.b));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.a(var1.c(), de.c));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.a(var1.d(), de.d));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.a(var1.e(), de.e));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.a(var1.f(), de.f));
        return var2 >= 15 ? var2 : var2;
    }

    public boolean b(cw var1, de var2) {
        return this.c(var1, var2) > 0;
    }

    public int c(cw var1, de var2) {
        return this.c(var1).r() ? this.x(var1) : this.c(var1).b(this, var1, var2);
    }

    public boolean y(cw var1) {
        if (this.c(var1.b(), de.a) > 0) {
            return true;
        } else if (this.c(var1.a(), de.b) > 0) {
            return true;
        } else if (this.c(var1.c(), de.c) > 0) {
            return true;
        } else if (this.c(var1.d(), de.d) > 0) {
            return true;
        } else {
            return this.c(var1.e(), de.e) > 0 ? true : this.c(var1.f(), de.f) > 0;
        }
    }

    public int z(cw var1) {
        int var2 = 0;

        for (de var6 : de.values()) {
            int var7 = this.c(var1.a(var6), var6);
            if (var7 >= 15) {
                return 15;
            }

            if (var7 > var2) {
                var2 = var7;
            }
        }

        return var2;
    }

    public zh a(ru var1, double var2) {
        return this.a(var1.s, var1.t, var1.u, var2);
    }

    public zh a(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        zh var11 = null;

        for (int var12 = 0; var12 < this.i.size(); var12++) {
            zh var13 = (zh)this.i.get(var12);
            double var14 = var13.e(var1, var3, var5);
            if ((var7 < 0.0 || var14 < var7 * var7) && (var9 == -1.0 || var14 < var9)) {
                var9 = var14;
                var11 = var13;
            }
        }

        return var11;
    }

    public zh b(ru var1, double var2) {
        return this.b(var1.s, var1.t, var1.u, var2);
    }

    public zh b(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        zh var11 = null;

        for (int var12 = 0; var12 < this.i.size(); var12++) {
            zh var13 = (zh)this.i.get(var12);
            if (!var13.bE.a && var13.aa()) {
                double var14 = var13.e(var1, var3, var5);
                double var16 = var7;
                if (var13.ao()) {
                    var16 *= 0.8F;
                }

                if (var13.aq()) {
                    float var18 = var13.bF();
                    if (var18 < 0.1F) {
                        var18 = 0.1F;
                    }

                    var16 *= 0.7F * var18;
                }

                if ((var7 < 0.0 || var14 < var16 * var16) && (var9 == -1.0 || var14 < var9)) {
                    var9 = var14;
                    var11 = var13;
                }
            }
        }

        return var11;
    }

    public zh a(String var1) {
        for (int var2 = 0; var2 < this.i.size(); var2++) {
            if (var1.equals(((zh)this.i.get(var2)).b_())) {
                return (zh)this.i.get(var2);
            }
        }

        return null;
    }

    public void H() {
        this.v.c();
    }

    @Environment(EnvType.CLIENT)
    public void G() {
    }

    @Environment(EnvType.CLIENT)
    public void a(long var1) {
        this.w.b(var1);
    }

    public long I() {
        return this.w.b();
    }

    public long J() {
        return this.w.f();
    }

    public long K() {
        return this.w.g();
    }

    public void b(long var1) {
        this.w.c(var1);
    }

    public cw L() {
        return new cw(this.w.c(), this.w.d(), this.w.e());
    }

    public void A(cw var1) {
        this.w.a(var1);
    }

    @Environment(EnvType.CLIENT)
    public void h(ru var1) {
        int var2 = py.c(var1.s / 16.0);
        int var3 = py.c(var1.u / 16.0);
        byte var4 = 2;

        for (int var5 = var2 - var4; var5 <= var2 + var4; var5++) {
            for (int var6 = var3 - var4; var6 <= var3 + var4; var6++) {
                this.b(var5, var6);
            }
        }

        if (!this.f.contains(var1)) {
            this.f.add(var1);
        }
    }

    public boolean a(zh var1, cw var2) {
        return true;
    }

    public void a(ru var1, byte var2) {
    }

    public aqw M() {
        return this.u;
    }

    public void c(cw var1, aju var2, int var3, int var4) {
        var2.a(this, var1, var3, var4);
    }

    public bal N() {
        return this.v;
    }

    public bab O() {
        return this.w;
    }

    public ahk P() {
        return this.w.x();
    }

    public void d() {
    }

    public float h(float var1) {
        return (this.p + (this.q - this.p) * var1) * this.j(var1);
    }

    public float j(float var1) {
        return this.n + (this.o - this.n) * var1;
    }

    @Environment(EnvType.CLIENT)
    public void i(float var1) {
        this.p = var1;
        this.q = var1;
    }

    @Environment(EnvType.CLIENT)
    public void k(float var1) {
        this.n = var1;
        this.o = var1;
    }

    public boolean Q() {
        return this.h(1.0F) > 0.9;
    }

    public boolean R() {
        return this.j(1.0F) > 0.2;
    }

    public boolean B(cw var1) {
        if (!this.R()) {
            return false;
        } else if (!this.j(var1)) {
            return false;
        } else if (this.p(var1).o() > var1.o()) {
            return false;
        } else {
            aif var2 = this.a(var1);
            if (var2.d()) {
                return false;
            } else {
                return this.e(var1, false) ? false : var2.e();
            }
        }
    }

    public boolean C(cw var1) {
        aif var2 = this.a(var1);
        return var2.f();
    }

    public bba S() {
        return this.y;
    }

    public void a(String var1, azu var2) {
        this.y.a(var1, var2);
    }

    public azu a(Class var1, String var2) {
        return this.y.a(var1, var2);
    }

    public int b(String var1) {
        return this.y.a(var1);
    }

    public void a(int var1, cw var2, int var3) {
        for (int var4 = 0; var4 < this.t.size(); var4++) {
            ((aht)this.t.get(var4)).a(var1, var2, var3);
        }
    }

    public void b(int var1, cw var2, int var3) {
        this.a(null, var1, var2, var3);
    }

    public void a(zh var1, int var2, cw var3, int var4) {
        try {
            for (int var5 = 0; var5 < this.t.size(); var5++) {
                ((aht)this.t.get(var5)).a(var1, var2, var3, var4);
            }
        } catch (Throwable var8) {
            b var6 = b.a(var8, "Playing level event");
            j var7 = var6.a("Level event being played");
            var7.a("Block coordinates", j.a(var3));
            var7.a("Event source", var1);
            var7.a("Event type", var2);
            var7.a("Event data", var4);
            throw new q(var6);
        }
    }

    @Override
    public int T() {
        return 256;
    }

    public int U() {
        return this.s.p() ? 128 : 256;
    }

    public Random a(int var1, int var2, int var3) {
        long var4 = var1 * 341873128712L + var2 * 132897987541L + this.O().b() + var3;
        this.r.setSeed(var4);
        return this.r;
    }

    public cw a(String var1, cw var2) {
        return this.M().a(this, var1, var2);
    }

    public j a(b var1) {
        j var2 = var1.a("Affected level", 1);
        var2.a("Level name", this.w == null ? "????" : this.w.k());
        var2.a("All players", new ahq(this));
        var2.a("Chunk stats", new ahr(this));

        try {
            this.w.a(var2);
        } catch (Throwable var4) {
            var2.a("Level Data Unobtainable", var4);
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean V() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public double W() {
        return this.w.u() == ahx.c ? 0.0 : 63.0;
    }

    public void c(int var1, cw var2, int var3) {
        for (int var4 = 0; var4 < this.t.size(); var4++) {
            aht var5 = (aht)this.t.get(var4);
            var5.b(var1, var2, var3);
        }
    }

    public Calendar X() {
        if (this.J() % 600L == 0L) {
            this.I.setTimeInMillis(MinecraftServer.aq());
        }

        return this.I;
    }

    @Environment(EnvType.CLIENT)
    public void a(double var1, double var3, double var5, double var7, double var9, double var11, ea var13) {
    }

    public bbm Y() {
        return this.B;
    }

    public void f(cw var1, aju var2) {
        for (int var3 = 0; var3 < 4; var3++) {
            de var4 = de.b(var3);
            cw var5 = var1.a(var4);
            aju var6 = this.c(var5);
            if (ajz.bU.e(var6)) {
                var6.a(this, var5, var2);
            } else if (var6.r()) {
                var5 = var5.a(var4);
                aju var7 = this.c(var5);
                if (ajz.bU.e(var7)) {
                    var7.a(this, var5, var2);
                }
            }
        }
    }

    public float b(double var1, double var3, double var5) {
        return this.D(new cw(var1, var3, var5));
    }

    public float D(cw var1) {
        float var2 = 0.0F;
        boolean var3 = this.aa() == qs.d;
        if (this.e(var1)) {
            float var4 = this.y();
            var2 += py.a((float)this.f(var1).w() / 3600000.0F, 0.0F, 1.0F) * (var3 ? 1.0F : 0.75F);
            var2 += var4 * 0.25F;
        }

        if (this.aa() == qs.b || this.aa() == qs.a) {
            var2 *= this.aa().a() / 2.0F;
        }

        return py.a(var2, 0.0F, var3 ? 1.5F : 1.0F);
    }

    public void Z() {
        for (aht var2 : this.t) {
            var2.b();
        }
    }

    public qs aa() {
        return this.O().y();
    }

    public int ab() {
        return this.d;
    }

    public void b(int var1) {
        this.d = var1;
    }

    @Environment(EnvType.CLIENT)
    public int ac() {
        return this.H;
    }

    public void c(int var1) {
        this.H = var1;
    }

    public boolean ad() {
        return this.x;
    }

    public wb ae() {
        return this.z;
    }
}

