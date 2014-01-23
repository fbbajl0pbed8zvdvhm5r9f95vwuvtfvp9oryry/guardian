import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdz extends bfc {
    private static final bcu[] a = new bcu[]{bcu.q, bcu.r, bcu.s, bcu.t, bcu.u, bcu.A, bcu.C, bcu.D, bcu.B};
    private final bfc f;
    private final bcr g;
    private String h;
    private String i;
    private int r;

    public bdz(bfc var1, bcr var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void t_() {
        int var1 = 0;
        this.h = bxe.a("options.chat.title");
        this.i = bxe.a("options.multiplayer.title");

        for (bcu var5 : a) {
            if (var5.a()) {
                this.n.add(new bdx(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var5));
            } else {
                this.n.add(new bdt(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), var5, this.g.c(var5)));
            }

            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.r = this.m / 6 + 24 * (var1 >> 1);
        this.n.add(new bdj(200, this.l / 2 - 100, this.m / 6 + 120, bxe.a("gui.done")));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k < 100 && var1 instanceof bdt) {
                this.g.a(((bdt)var1).c(), 1);
                var1.j = this.g.c(bcu.a(var1.k));
            }

            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.f);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.h, this.l / 2, 20, 16777215);
        this.a(this.q, this.i, this.l / 2, this.r + 7, 16777215);
        super.a(var1, var2, var3);
    }
}

