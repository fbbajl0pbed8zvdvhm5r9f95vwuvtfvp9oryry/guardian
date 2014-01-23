import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class aqz {
    private static final Logger c = LogManager.getLogger();
    private final arc[] d = new arc[16];
    private final byte[] e = new byte[256];
    private final int[] f = new int[256];
    private final boolean[] g = new boolean[256];
    private boolean h;
    private final ahn i;
    private final int[] j;
    public final int a;
    public final int b;
    private boolean k;
    private final Map l = Maps.newHashMap();
    private final List[] m;
    private boolean n;
    private boolean o;
    private boolean p;
    private boolean q;
    private boolean r;
    private long s;
    private int t;
    private long u;
    private int v = 4096;

    public aqz(ahn var1, int var2, int var3) {
        this.m = new List[16];
        this.i = var1;
        this.a = var2;
        this.b = var3;
        this.j = new int[256];

        for (int var4 = 0; var4 < this.m.length; var4++) {
            this.m[var4] = Lists.newArrayList();
        }

        Arrays.fill(this.f, -999);
        Arrays.fill(this.e, (byte)-1);
    }

    public aqz(ahn var1, aju[] var2, int var3, int var4) {
        this(var1, var3, var4);
        int var5 = var2.length / 256;
        boolean var6 = !var1.s.p();

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                for (int var9 = 0; var9 < var5; var9++) {
                    aju var10 = var2[var7 << 11 | var8 << 7 | var9];
                    if (var10 != null && var10.o() != ayc.a) {
                        int var11 = var9 >> 4;
                        if (this.d[var11] == null) {
                            this.d[var11] = new arc(var11 << 4, var6);
                        }

                        this.d[var11].a(var7, var9 & 15, var8, var10);
                    }
                }
            }
        }
    }

    public aqz(ahn var1, aju[] var2, byte[] var3, int var4, int var5) {
        this(var1, var4, var5);
        int var6 = var2.length / 256;
        boolean var7 = !var1.s.p();

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                for (int var10 = 0; var10 < var6; var10++) {
                    int var11 = var8 * var6 * 16 | var9 * var6 | var10;
                    aju var12 = var2[var11];
                    if (var12 != null && var12 != ajz.a) {
                        int var13 = var10 >> 4;
                        if (this.d[var13] == null) {
                            this.d[var13] = new arc(var13 << 4, var7);
                        }

                        this.d[var13].a(var8, var10 & 15, var9, var12);
                        this.d[var13].a(var8, var10 & 15, var9, var3[var11]);
                    }
                }
            }
        }
    }

    public boolean a(int var1, int var2) {
        return var1 == this.a && var2 == this.b;
    }

    public int b(int var1, int var2) {
        return this.j[var2 << 4 | var1];
    }

    public int g() {
        for (int var1 = this.d.length - 1; var1 >= 0; var1--) {
            if (this.d[var1] != null) {
                return this.d[var1].d();
            }
        }

        return 0;
    }

    public arc[] h() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    protected void a() {
        int var1 = this.g();
        this.t = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.f[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    aju var5 = this.f(var2, var4 - 1, var3);
                    if (var5.k() != 0) {
                        this.j[var3 << 4 | var2] = var4;
                        if (var4 < this.t) {
                            this.t = var4;
                        }
                        break;
                    }
                }
            }
        }

        this.q = true;
    }

    public void b() {
        int var1 = this.g();
        this.t = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.f[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    if (this.e(var2, var4 - 1, var3) != 0) {
                        this.j[var3 << 4 | var2] = var4;
                        if (var4 < this.t) {
                            this.t = var4;
                        }
                        break;
                    }
                }

                if (!this.i.s.p()) {
                    int var8 = 15;
                    int var5 = var1 + 16 - 1;

                    while (true) {
                        int var6 = this.e(var2, var5, var3);
                        if (var6 == 0 && var8 != 15) {
                            var6 = 1;
                        }

                        var8 -= var6;
                        if (var8 > 0) {
                            arc var7 = this.d[var5 >> 4];
                            if (var7 != null) {
                                var7.b(var2, var5 & 15, var3, var8);
                                this.i.n(new cw((this.a << 4) + var2, var5, (this.b << 4) + var3));
                            }
                        }

                        if (--var5 <= 0 || var8 <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        this.q = true;
    }

    private void d(int var1, int var2) {
        this.g[var1 + var2 * 16] = true;
        this.k = true;
    }

    private void h(boolean var1) {
        this.i.A.a("recheckGaps");
        if (this.i.a(new cw(this.a * 16 + 8, 0, this.b * 16 + 8), 16)) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    if (this.g[var2 + var3 * 16]) {
                        this.g[var2 + var3 * 16] = false;
                        int var4 = this.b(var2, var3);
                        int var5 = this.a * 16 + var2;
                        int var6 = this.b * 16 + var3;
                        int var7 = this.i.c(var5 - 1, var6);
                        var7 = Math.min(var7, this.i.c(var5 + 1, var6));
                        var7 = Math.min(var7, this.i.c(var5, var6 - 1));
                        var7 = Math.min(var7, this.i.c(var5, var6 + 1));
                        this.c(var5, var6, var7);
                        this.c(var5 - 1, var6, var4);
                        this.c(var5 + 1, var6, var4);
                        this.c(var5, var6 - 1, var4);
                        this.c(var5, var6 + 1, var4);
                        if (var1) {
                            this.i.A.b();
                            return;
                        }
                    }
                }
            }

            this.k = false;
        }

        this.i.A.b();
    }

    private void c(int var1, int var2, int var3) {
        int var4 = this.i.m(new cw(var1, 0, var2)).o();
        if (var4 > var3) {
            this.a(var1, var2, var3, var4 + 1);
        } else if (var4 < var3) {
            this.a(var1, var2, var4, var3 + 1);
        }
    }

    private void a(int var1, int var2, int var3, int var4) {
        if (var4 > var3 && this.i.a(new cw(var1, 0, var2), 16)) {
            for (int var5 = var3; var5 < var4; var5++) {
                this.i.c(ahy.a, new cw(var1, var5, var2));
            }

            this.q = true;
        }
    }

    private void d(int var1, int var2, int var3) {
        int var4 = this.j[var3 << 4 | var1] & 0xFF;
        int var5 = var4;
        if (var2 > var4) {
            var5 = var2;
        }

        while (var5 > 0 && this.e(var1, var5 - 1, var3) == 0) {
            var5--;
        }

        if (var5 != var4) {
            this.i.a(var1 + this.a * 16, var3 + this.b * 16, var5, var4);
            this.j[var3 << 4 | var1] = var5;
            int var6 = this.a * 16 + var1;
            int var7 = this.b * 16 + var3;
            if (!this.i.s.p()) {
                if (var5 < var4) {
                    for (int var12 = var5; var12 < var4; var12++) {
                        arc var15 = this.d[var12 >> 4];
                        if (var15 != null) {
                            var15.b(var1, var12 & 15, var3, 15);
                            this.i.n(new cw((this.a << 4) + var1, var12, (this.b << 4) + var3));
                        }
                    }
                } else {
                    for (int var8 = var4; var8 < var5; var8++) {
                        arc var9 = this.d[var8 >> 4];
                        if (var9 != null) {
                            var9.b(var1, var8 & 15, var3, 0);
                            this.i.n(new cw((this.a << 4) + var1, var8, (this.b << 4) + var3));
                        }
                    }
                }

                int var13 = 15;

                while (var5 > 0 && var13 > 0) {
                    int var16 = this.e(var1, --var5, var3);
                    if (var16 == 0) {
                        var16 = 1;
                    }

                    var13 -= var16;
                    if (var13 < 0) {
                        var13 = 0;
                    }

                    arc var10 = this.d[var5 >> 4];
                    if (var10 != null) {
                        var10.b(var1, var5 & 15, var3, var13);
                    }
                }
            }

            int var14 = this.j[var3 << 4 | var1];
            int var17 = var4;
            int var18 = var14;
            if (var18 < var17) {
                int var11 = var17;
                var17 = var18;
                var18 = var11;
            }

            if (var14 < this.t) {
                this.t = var14;
            }

            if (!this.i.s.p()) {
                this.a(var6 - 1, var7, var17, var18);
                this.a(var6 + 1, var7, var17, var18);
                this.a(var6, var7 - 1, var17, var18);
                this.a(var6, var7 + 1, var17, var18);
                this.a(var6, var7, var17, var18);
            }

            this.q = true;
        }
    }

    public int b(cw var1) {
        return this.a(var1).k();
    }

    private int e(int var1, int var2, int var3) {
        return this.f(var1, var2, var3).k();
    }

    private final aju f(int var1, int var2, int var3) {
        aju var4 = ajz.a;
        if (var2 >= 0 && var2 >> 4 < this.d.length) {
            arc var5 = this.d[var2 >> 4];
            if (var5 != null) {
                try {
                    var4 = var5.a(var1, var2 & 15, var3);
                } catch (Throwable var8) {
                    b var7 = b.a(var8, "Getting block");
                    throw new q(var7);
                }
            }
        }

        return var4;
    }

    public aju a(int var1, int var2, int var3) {
        try {
            return this.f(var1 & 15, var2, var3 & 15);
        } catch (q var6) {
            j var5 = var6.a().a("Block being got");
            var5.a("Location", new ara(this, var1, var2, var3));
            throw var6;
        }
    }

    public aju a(cw var1) {
        try {
            return this.f(var1.n() & 15, var1.o(), var1.p() & 15);
        } catch (q var4) {
            j var3 = var4.a().a("Block being got");
            var3.a("Location", new arb(this, var1));
            throw var4;
        }
    }

    private int g(int var1, int var2, int var3) {
        if (var2 >> 4 >= this.d.length) {
            return 0;
        }

        arc var4 = this.d[var2 >> 4];
        return var4 != null ? var4.b(var1, var2 & 15, var3) : 0;
    }

    public int b(int var1, int var2, int var3) {
        return this.g(var1 & 15, var2, var3 & 15);
    }

    public int c(cw var1) {
        return this.g(var1.n() & 15, var1.o(), var1.p() & 15);
    }

    public boolean a(cw var1, aju var2, int var3) {
        int var4 = var1.n() & 15;
        int var5 = var1.o();
        int var6 = var1.p() & 15;
        int var7 = var6 << 4 | var4;
        if (var5 >= this.f[var7] - 1) {
            this.f[var7] = -999;
        }

        int var8 = this.j[var7];
        aju var9 = this.f(var4, var5, var6);
        int var10 = this.g(var4, var5, var6);
        if (var9 == var2 && var10 == var3) {
            return false;
        }

        arc var11 = this.d[var5 >> 4];
        boolean var12 = false;
        if (var11 == null) {
            if (var2 == ajz.a) {
                return false;
            }

            var11 = this.d[var5 >> 4] = new arc(var5 >> 4 << 4, !this.i.s.p());
            var12 = var5 >= var8;
        }

        if (!this.i.C) {
            var9.e(this.i, var1, var10);
        }

        var11.a(var4, var5 & 15, var6, var2);
        if (!this.i.C) {
            var9.a(this.i, var1, var9, var10);
        } else if (var9 instanceof aln && var9 != var2) {
            this.i.s(var1);
        }

        if (var11.a(var4, var5 & 15, var6) != var2) {
            return false;
        }

        var11.a(var4, var5 & 15, var6, var3);
        if (var12) {
            this.b();
        } else {
            int var13 = var2.k();
            int var14 = var9.k();
            if (var13 > 0) {
                if (var5 >= var8) {
                    this.d(var4, var5 + 1, var6);
                }
            } else if (var5 == var8 - 1) {
                this.d(var4, var5, var6);
            }

            if (var13 != var14 && (var13 < var14 || this.a(ahy.a, var1) > 0 || this.a(ahy.b, var1) > 0)) {
                this.d(var4, var6);
            }
        }

        if (var9 instanceof aln) {
            app var15 = this.e(var1);
            if (var15 != null) {
                var15.B();
            }
        }

        if (!this.i.C) {
            var2.b_(this.i, var1);
        }

        if (var2 instanceof aln) {
            app var16 = this.e(var1);
            if (var16 == null) {
                var16 = ((aln)var2).a(this.i, var3);
                this.i.a(var1, var16);
            }

            if (var16 != null) {
                var16.B();
            }
        }

        this.q = true;
        return true;
    }

    public boolean a(cw var1, int var2) {
        int var3 = var1.n() & 15;
        int var4 = var1.o();
        int var5 = var1.p() & 15;
        arc var6 = this.d[var4 >> 4];
        if (var6 == null) {
            return false;
        }

        int var7 = var6.b(var3, var4 & 15, var5);
        if (var7 == var2) {
            return false;
        }

        this.q = true;
        var6.a(var3, var4 & 15, var5, var2);
        if (var6.a(var3, var4 & 15, var5) instanceof aln) {
            app var8 = this.e(var1);
            if (var8 != null) {
                var8.B();
                var8.g(var2);
            }
        }

        return true;
    }

    public int a(ahy var1, cw var2) {
        int var3 = var2.n() & 15;
        int var4 = var2.o();
        int var5 = var2.p() & 15;
        arc var6 = this.d[var4 >> 4];
        if (var6 == null) {
            return this.d(var2) ? var1.c : 0;
        } else if (var1 == ahy.a) {
            return this.i.s.p() ? 0 : var6.c(var3, var4 & 15, var5);
        } else {
            return var1 == ahy.b ? var6.d(var3, var4 & 15, var5) : var1.c;
        }
    }

    public void a(ahy var1, cw var2, int var3) {
        int var4 = var2.n() & 15;
        int var5 = var2.o();
        int var6 = var2.p() & 15;
        arc var7 = this.d[var5 >> 4];
        if (var7 == null) {
            var7 = this.d[var5 >> 4] = new arc(var5 >> 4 << 4, !this.i.s.p());
            this.b();
        }

        this.q = true;
        if (var1 == ahy.a) {
            if (!this.i.s.p()) {
                var7.b(var4, var5 & 15, var6, var3);
            }
        } else if (var1 == ahy.b) {
            var7.c(var4, var5 & 15, var6, var3);
        }
    }

    public int b(cw var1, int var2) {
        int var3 = var1.n() & 15;
        int var4 = var1.o();
        int var5 = var1.p() & 15;
        arc var6 = this.d[var4 >> 4];
        if (var6 == null) {
            return !this.i.s.p() && var2 < ahy.a.c ? ahy.a.c - var2 : 0;
        }

        int var7 = this.i.s.p() ? 0 : var6.c(var3, var4 & 15, var5);
        var7 -= var2;
        int var8 = var6.d(var3, var4 & 15, var5);
        if (var8 > var7) {
            var7 = var8;
        }

        return var7;
    }

    public void a(ru var1) {
        this.r = true;
        int var2 = py.c(var1.s / 16.0);
        int var3 = py.c(var1.u / 16.0);
        if (var2 != this.a || var3 != this.b) {
            c.error("Wrong location! (" + var2 + ", " + var3 + ") should be (" + this.a + ", " + this.b + "), " + var1);
            Thread.dumpStack();
            var1.E();
        }

        int var4 = py.c(var1.t / 16.0);
        if (var4 < 0) {
            var4 = 0;
        }

        if (var4 >= this.m.length) {
            var4 = this.m.length - 1;
        }

        var1.ag = true;
        var1.ah = this.a;
        var1.ai = var4;
        var1.aj = this.b;
        this.m[var4].add(var1);
    }

    public void b(ru var1) {
        this.a(var1, var1.ai);
    }

    public void a(ru var1, int var2) {
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 >= this.m.length) {
            var2 = this.m.length - 1;
        }

        this.m[var2].remove(var1);
    }

    public boolean d(cw var1) {
        int var2 = var1.n() & 15;
        int var3 = var1.o();
        int var4 = var1.p() & 15;
        return var3 >= this.j[var4 << 4 | var2];
    }

    public app e(cw var1) {
        app var2 = (app)this.l.get(var1);
        if (var2 == null) {
            aju var3 = this.a(var1);
            if (!var3.v()) {
                return null;
            }

            var2 = ((aln)var3).a(this.i, this.c(var1));
            this.i.a(var1, var2);
        }

        if (var2 != null && var2.y()) {
            this.l.remove(var1);
            return null;
        } else {
            return var2;
        }
    }

    public void a(app var1) {
        this.a(var1.w(), var1);
        if (this.h) {
            this.i.a(var1);
        }
    }

    public void a(cw var1, app var2) {
        var2.a(this.i);
        var2.a(var1);
        if (this.a(var1) instanceof aln) {
            if (this.l.containsKey(var1)) {
                ((app)this.l.get(var1)).z();
            }

            var2.A();
            this.l.put(var1, var2);
        }
    }

    public void f(cw var1) {
        if (this.h) {
            app var2 = (app)this.l.remove(var1);
            if (var2 != null) {
                var2.z();
            }
        }
    }

    public void c() {
        this.h = true;
        this.i.a(this.l.values());

        for (int var1 = 0; var1 < this.m.length; var1++) {
            for (ru var3 : this.m[var1]) {
                var3.Y();
            }

            this.i.a(this.m[var1]);
        }
    }

    public void d() {
        this.h = false;

        for (app var2 : this.l.values()) {
            this.i.b(var2);
        }

        for (int var3 = 0; var3 < this.m.length; var3++) {
            this.i.b(this.m[var3]);
        }
    }

    public void e() {
        this.q = true;
    }

    public void a(ru var1, bbd var2, List var3, sf var4) {
        int var5 = py.c((var2.b - 2.0) / 16.0);
        int var6 = py.c((var2.e + 2.0) / 16.0);
        var5 = py.a(var5, 0, this.m.length - 1);
        var6 = py.a(var6, 0, this.m.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.m[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                ru var10 = (ru)var8.get(var9);
                if (var10 != var1 && var10.C.b(var2) && (var4 == null || var4.a(var10))) {
                    var3.add(var10);
                    ru[] var11 = var10.au();
                    if (var11 != null) {
                        for (int var12 = 0; var12 < var11.length; var12++) {
                            var10 = var11[var12];
                            if (var10 != var1 && var10.C.b(var2) && (var4 == null || var4.a(var10))) {
                                var3.add(var10);
                            }
                        }
                    }
                }
            }
        }
    }

    public void a(Class var1, bbd var2, List var3, sf var4) {
        int var5 = py.c((var2.b - 2.0) / 16.0);
        int var6 = py.c((var2.e + 2.0) / 16.0);
        var5 = py.a(var5, 0, this.m.length - 1);
        var6 = py.a(var6, 0, this.m.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.m[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                ru var10 = (ru)var8.get(var9);
                if (var1.isAssignableFrom(var10.getClass()) && var10.C.b(var2) && (var4 == null || var4.a(var10))) {
                    var3.add(var10);
                }
            }
        }
    }

    public boolean a(boolean var1) {
        if (var1) {
            if (this.r && this.i.J() != this.s || this.q) {
                return true;
            }
        } else if (this.r && this.i.J() >= this.s + 600L) {
            return true;
        }

        return this.q;
    }

    public Random a(long var1) {
        return new Random(this.i.I() + this.a * this.a * 4987142 + this.a * 5947611 + this.b * this.b * 4392871L + this.b * 389711 ^ var1);
    }

    public boolean f() {
        return false;
    }

    public void a(aqw var1, aqw var2, int var3, int var4) {
        if (!this.n && var1.a(var3 + 1, var4) && var1.a(var3, var4 + 1) && var1.a(var3 + 1, var4 + 1)) {
            var1.a(var2, var3, var4);
        }

        if (var1.a(var3 - 1, var4) && !var1.d(var3 - 1, var4).n && var1.a(var3, var4 + 1) && var1.a(var3 - 1, var4 + 1)) {
            var1.a(var2, var3 - 1, var4);
        }

        if (var1.a(var3, var4 - 1) && !var1.d(var3, var4 - 1).n && var1.a(var3 + 1, var4) && var1.a(var3 + 1, var4 - 1)) {
            var1.a(var2, var3, var4 - 1);
        }

        if (var1.a(var3 - 1, var4 - 1) && !var1.d(var3 - 1, var4 - 1).n && var1.a(var3, var4 - 1) && var1.a(var3 - 1, var4)) {
            var1.a(var2, var3 - 1, var4 - 1);
        }
    }

    public cw h(cw var1) {
        int var2 = var1.n() & 15;
        int var3 = var1.p() & 15;
        int var4 = var2 | var3 << 4;
        cw var5 = new cw(var1.n(), this.f[var4], var1.p());
        if (var5.o() == -999) {
            int var6 = this.g() + 15;
            var5 = new cw(var1.n(), var6, var1.p());
            int var7 = -1;

            while (var5.o() > 0 && var7 == -1) {
                aju var8 = this.a(var5);
                ayc var9 = var8.o();
                if (!var9.c() && !var9.d()) {
                    var5 = var5.b();
                } else {
                    var7 = var5.o() + 1;
                }
            }

            this.f[var4] = var7;
        }

        return new cw(var1.n(), this.f[var4], var1.p());
    }

    public void b(boolean var1) {
        if (this.k && !this.i.s.p() && !var1) {
            this.h(this.i.C);
        }

        this.p = true;
        if (!this.o && this.n) {
            this.n();
        }
    }

    public boolean i() {
        return this.p && this.n && this.o;
    }

    public ahg j() {
        return new ahg(this.a, this.b);
    }

    public boolean c(int var1, int var2) {
        if (var1 < 0) {
            var1 = 0;
        }

        if (var2 >= 256) {
            var2 = 255;
        }

        for (int var3 = var1; var3 <= var2; var3 += 16) {
            arc var4 = this.d[var3 >> 4];
            if (var4 != null && !var4.a()) {
                return false;
            }
        }

        return true;
    }

    public void a(arc[] var1) {
        if (this.d.length != var1.length) {
            c.warn("Could not set level chunk sections, array length is " + var1.length + " instead of " + this.d.length);
        } else {
            for (int var2 = 0; var2 < this.d.length; var2++) {
                this.d[var2] = var1[var2];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void a(byte[] var1, int var2, int var3, boolean var4) {
        int var5 = 0;
        boolean var6 = !this.i.s.p();

        for (int var7 = 0; var7 < this.d.length; var7++) {
            if ((var2 & 1 << var7) != 0) {
                if (this.d[var7] == null) {
                    this.d[var7] = new arc(var7 << 4, var6);
                }

                byte[] var8 = this.d[var7].g();
                System.arraycopy(var1, var5, var8, 0, var8.length);
                var5 += var8.length;
            } else if (var4 && this.d[var7] != null) {
                this.d[var7] = null;
            }
        }

        for (int var10 = 0; var10 < this.d.length; var10++) {
            if ((var2 & 1 << var10) != 0 && this.d[var10] != null) {
                aqx var16 = this.d[var10].j();
                System.arraycopy(var1, var5, var16.b(), 0, var16.b().length);
                var5 += var16.b().length;
            }
        }

        for (int var11 = 0; var11 < this.d.length; var11++) {
            if ((var2 & 1 << var11) != 0 && this.d[var11] != null) {
                aqx var17 = this.d[var11].k();
                System.arraycopy(var1, var5, var17.b(), 0, var17.b().length);
                var5 += var17.b().length;
            }
        }

        if (var6) {
            for (int var12 = 0; var12 < this.d.length; var12++) {
                if ((var2 & 1 << var12) != 0 && this.d[var12] != null) {
                    aqx var18 = this.d[var12].l();
                    System.arraycopy(var1, var5, var18.b(), 0, var18.b().length);
                    var5 += var18.b().length;
                }
            }
        }

        for (int var13 = 0; var13 < this.d.length; var13++) {
            if ((var3 & 1 << var13) != 0) {
                if (this.d[var13] == null) {
                    var5 += 2048;
                } else {
                    aqx var19 = this.d[var13].i();
                    if (var19 == null) {
                        var19 = this.d[var13].m();
                    }

                    System.arraycopy(var1, var5, var19.b(), 0, var19.b().length);
                    var5 += var19.b().length;
                }
            } else if (var4 && this.d[var13] != null && this.d[var13].i() != null) {
                this.d[var13].h();
            }
        }

        if (var4) {
            System.arraycopy(var1, var5, this.e, 0, this.e.length);
            var5 += this.e.length;
        }

        for (int var14 = 0; var14 < this.d.length; var14++) {
            if (this.d[var14] != null && (var2 & 1 << var14) != 0) {
                this.d[var14].e();
            }
        }

        this.o = true;
        this.n = true;
        this.a();

        for (app var20 : this.l.values()) {
            var20.B();
        }
    }

    public aif a(cw var1, aim var2) {
        int var3 = var1.n() & 15;
        int var4 = var1.p() & 15;
        int var5 = this.e[var4 << 4 | var3] & 255;
        if (var5 == 255) {
            aif var6 = var2.a(var1, aif.p);
            var5 = var6.az;
            this.e[var4 << 4 | var3] = (byte)(var5 & 0xFF);
        }

        aif var7 = aif.d(var5);
        return var7 == null ? aif.p : var7;
    }

    public byte[] k() {
        return this.e;
    }

    public void a(byte[] var1) {
        if (this.e.length != var1.length) {
            c.warn("Could not set level chunk biomes, array length is " + var1.length + " instead of " + this.e.length);
        } else {
            for (int var2 = 0; var2 < this.e.length; var2++) {
                this.e[var2] = var1[var2];
            }
        }
    }

    public void l() {
        this.v = 0;
    }

    public void m() {
        cw var1 = new cw(this.a << 4, 0, this.b << 4);

        for (int var2 = 0; var2 < 8; var2++) {
            if (this.v >= 4096) {
                return;
            }

            int var3 = this.v % 16;
            int var4 = this.v / 16 % 16;
            int var5 = this.v / 256;
            this.v++;

            for (int var6 = 0; var6 < 16; var6++) {
                int var7 = (var3 << 4) + var6;
                cw var8 = var1.a(var4, var7, var5);
                if (this.d[var3] == null && (var6 == 0 || var6 == 15 || var4 == 0 || var4 == 15 || var5 == 0 || var5 == 15)
                    || this.d[var3] != null && this.d[var3].a(var4, var6, var5).o() == ayc.a) {
                    if (this.i.c(var8.b()).m() > 0) {
                        this.i.w(var8.b());
                    }

                    if (this.i.c(var8.a()).m() > 0) {
                        this.i.w(var8.a());
                    }

                    if (this.i.c(var8.e()).m() > 0) {
                        this.i.w(var8.e());
                    }

                    if (this.i.c(var8.f()).m() > 0) {
                        this.i.w(var8.f());
                    }

                    if (this.i.c(var8.c()).m() > 0) {
                        this.i.w(var8.c());
                    }

                    if (this.i.c(var8.d()).m() > 0) {
                        this.i.w(var8.d());
                    }

                    this.i.w(var8);
                }
            }
        }
    }

    public void n() {
        this.n = true;
        this.o = true;
        cw var1 = new cw(this.a << 4, 0, this.b << 4);
        if (!this.i.s.p()) {
            if (this.i.a(var1.a(-1, 0, -1), var1.a(1, 63, 1))) {
                for (int var2 = 0; var2 < 16; var2++) {
                    for (int var3 = 0; var3 < 16; var3++) {
                        if (!this.e(var2, var3)) {
                            this.o = false;
                            break;
                        }
                    }
                }

                if (this.o) {
                    aqz var4 = this.i.f(var1.e());
                    var4.a(de.f.b());
                    var4 = this.i.f(var1.g(16));
                    var4.a(de.e.b());
                    var4 = this.i.f(var1.c());
                    var4.a(de.d.b());
                    var4 = this.i.f(var1.e(16));
                    var4.a(de.c.b());
                }
            } else {
                this.o = false;
            }
        }
    }

    private void a(int var1) {
        if (this.n) {
            if (de.b(var1) == de.f) {
                for (int var2 = 0; var2 < 16; var2++) {
                    this.e(15, var2);
                }
            } else if (de.b(var1) == de.e) {
                for (int var3 = 0; var3 < 16; var3++) {
                    this.e(0, var3);
                }
            } else if (de.b(var1) == de.d) {
                for (int var4 = 0; var4 < 16; var4++) {
                    this.e(var4, 15);
                }
            } else if (de.b(var1) == de.c) {
                for (int var5 = 0; var5 < 16; var5++) {
                    this.e(var5, 0);
                }
            }
        }
    }

    private boolean e(int var1, int var2) {
        cw var3 = new cw(this.a << 4, 0, this.b << 4);
        int var4 = this.g();
        boolean var5 = false;
        boolean var6 = false;

        int var7;
        for (var7 = var4 + 16 - 1; var7 > 63 || var7 > 0 && !var6; var7--) {
            cw var8 = var3.a(var1, var7, var2);
            int var9 = this.b(var8);
            if (var9 == 255 && var7 < 63) {
                var6 = true;
            }

            if (!var5 && var9 > 0) {
                var5 = true;
            } else if (var5 && var9 == 0 && !this.i.w(var8)) {
                return false;
            }
        }

        for (; var7 > 0; var7--) {
            cw var10 = var3.a(var1, var7, var2);
            if (this.a(var10).m() > 0) {
                this.i.w(var10);
            }
        }

        return true;
    }

    public boolean o() {
        return this.h;
    }

    public ahn p() {
        return this.i;
    }

    @Environment(EnvType.CLIENT)
    public void c(boolean var1) {
        this.h = var1;
    }

    public int[] q() {
        return this.j;
    }

    public void a(int[] var1) {
        if (this.j.length != var1.length) {
            c.warn("Could not set level chunk heightmap, array length is " + var1.length + " instead of " + this.j.length);
        } else {
            for (int var2 = 0; var2 < this.j.length; var2++) {
                this.j[var2] = var1[var2];
            }
        }
    }

    public Map r() {
        return this.l;
    }

    public List[] s() {
        return this.m;
    }

    public boolean t() {
        return this.n;
    }

    public void d(boolean var1) {
        this.n = var1;
    }

    public boolean u() {
        return this.o;
    }

    public void e(boolean var1) {
        this.o = var1;
    }

    public void f(boolean var1) {
        this.q = var1;
    }

    public void g(boolean var1) {
        this.r = var1;
    }

    public void b(long var1) {
        this.s = var1;
    }

    public int v() {
        return this.t;
    }

    public long w() {
        return this.u;
    }

    public void c(long var1) {
        this.u = var1;
    }
}

