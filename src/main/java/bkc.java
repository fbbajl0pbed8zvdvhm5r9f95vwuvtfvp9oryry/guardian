import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bkc extends bfc {
    private static final bcu[] a = new bcu[]{bcu.H, bcu.L, bcu.K, bcu.N, bcu.I, bcu.J, bcu.Q, bcu.M};
    private static final bcu[] f = new bcu[]{bcu.O, bcu.P};
    private final bfc g;
    private final bcr h;
    private String i;
    private String r;
    private int s;
    private boolean t = false;

    public bkc(bfc var1, bcr var2) {
        this.g = var1;
        this.h = var2;
    }

    @Override
    public void t_() {
        int var1 = 0;
        this.i = bxe.a("options.stream.title");
        this.r = bxe.a("options.stream.chat.title");

        for (bcu var5 : a) {
            if (var5.a()) {
                this.n.add(new bdx(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var5));
            } else {
                this.n.add(new bdt(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var5, this.h.c(var5)));
            }

            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.s = this.m / 6 + 24 * (var1 >> 1) + 6;
        var1 += 2;

        for (bcu var11 : f) {
            if (var11.a()) {
                this.n.add(new bdx(var11.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var11));
            } else {
                this.n.add(new bdt(var11.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var11, this.h.c(var11)));
            }

            var1++;
        }

        this.n.add(new bdj(200, this.l / 2 - 155, this.m / 6 + 168, 150, 20, bxe.a("gui.done")));
        bdj var8 = new bdj(201, this.l / 2 + 5, this.m / 6 + 168, 150, 20, bxe.a("options.stream.ingestSelection"));
        var8.l = this.k.Z().m() && this.k.Z().v().length > 0 || this.k.Z().z();
        this.n.add(var8);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k < 100 && var1 instanceof bdt) {
                bcu var2 = ((bdt)var1).c();
                this.h.a(var2, 1);
                var1.j = this.h.c(bcu.a(var1.k));
                if (this.k.Z().n() && var2 != bcu.O && var2 != bcu.P) {
                    this.t = true;
                }
            } else if (var1 instanceof bdx) {
                if (var1.k == bcu.I.c()) {
                    this.k.Z().s();
                } else if (var1.k == bcu.J.c()) {
                    this.k.Z().s();
                } else if (this.k.Z().n()) {
                    this.t = true;
                }
            }

            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.g);
            } else if (var1.k == 201) {
                this.k.u.b();
                this.k.a(new bka(this));
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.i, this.l / 2, 20, 16777215);
        this.a(this.q, this.r, this.l / 2, this.s, 16777215);
        if (this.t) {
            this.a(this.q, a.m + bxe.a("options.stream.changes"), this.l / 2, 20 + this.q.a, 16777215);
        }

        super.a(var1, var2, var3);
    }
}

