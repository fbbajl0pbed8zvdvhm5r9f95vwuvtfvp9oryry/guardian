import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bgg extends bfc {
    private static final bcu[] h = new bcu[]{bcu.a, bcu.b, bcu.z};
    private bfc i;
    protected String a = "Controls";
    private bcr r;
    public bbv f = null;
    public long g;
    private bgc s;
    private bdj t;

    public bgg(bfc var1, bcr var2) {
        this.i = var1;
        this.r = var2;
    }

    @Override
    public void t_() {
        this.s = new bgc(this, this.k);
        this.n.add(new bdj(200, this.l / 2 - 155, this.m - 29, 150, 20, bxe.a("gui.done")));
        this.n.add(this.t = new bdj(201, this.l / 2 - 155 + 160, this.m - 29, 150, 20, bxe.a("controls.resetAll")));
        this.a = bxe.a("controls.title");
        int var1 = 0;

        for (bcu var5 : h) {
            if (var5.a()) {
                this.n.add(new bdx(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5));
            } else {
                this.n.add(new bdt(var5.c(), this.l / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5, this.r.c(var5)));
            }

            var1++;
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 200) {
            this.k.a(this.i);
        } else if (var1.k == 201) {
            for (bbv var5 : this.k.u.as) {
                var5.b(var5.h());
            }

            bbv.b();
        } else if (var1.k < 100 && var1 instanceof bdt) {
            this.r.a(((bdt)var1).c(), 1);
            var1.j = this.r.c(bcu.a(var1.k));
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        if (this.f != null) {
            this.r.a(this.f, -100 + var3);
            this.f = null;
            bbv.b();
        } else if (var3 != 0 || !this.s.a(var1, var2, var3)) {
            super.a(var1, var2, var3);
        }
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        if (var3 != 0 || !this.s.b(var1, var2, var3)) {
            super.b(var1, var2, var3);
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (this.f != null) {
            if (var2 == 1) {
                this.r.a(this.f, 0);
            } else {
                this.r.a(this.f, var2);
            }

            this.f = null;
            this.g = bby.K();
            bbv.b();
        } else {
            super.a(var1, var2);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.s.a(var1, var2, (float)var3);
        this.a(this.q, this.a, this.l / 2, 8, 16777215);
        boolean var4 = true;

        for (bbv var8 : this.r.as) {
            if (var8.i() != var8.h()) {
                var4 = false;
                break;
            }
        }

        this.t.l = !var4;
        super.a(var1, var2, var3);
    }
}

