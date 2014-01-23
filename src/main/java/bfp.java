import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bfp extends bfc {
    private bfc f;
    protected String a = "Video Settings";
    private bcr g;
    private bdr h;
    private static final bcu[] i = new bcu[]{bcu.l, bcu.f, bcu.m, bcu.j, bcu.h, bcu.g, bcu.n, bcu.i, bcu.d, bcu.o, bcu.p, bcu.v, bcu.x, bcu.y, bcu.E, bcu.F};

    public bfp(bfc var1, bcr var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void t_() {
        this.a = bxe.a("options.videoTitle");
        this.n.clear();
        this.n.add(new bdj(200, this.l / 2 - 100, this.m - 27, bxe.a("gui.done")));
        if (cbj.d) {
            this.h = new bdu(this.k, this.l, this.m, 32, this.m - 32, 25, i);
        } else {
            bcu[] var1 = new bcu[i.length - 1];
            int var2 = 0;

            for (bcu var6 : i) {
                if (var6 != bcu.i) {
                    var1[var2] = var6;
                    var2++;
                }
            }

            this.h = new bdu(this.k, this.l, this.m, 32, this.m - 32, 25, var1);
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.f);
            }
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        int var4 = this.g.aI;
        super.a(var1, var2, var3);
        this.h.a(var1, var2, var3);
        if (this.g.aI != var4) {
            bdi var5 = new bdi(this.k, this.k.d, this.k.e);
            int var6 = var5.a();
            int var7 = var5.b();
            this.a(this.k, var6, var7);
        }
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        int var4 = this.g.aI;
        super.b(var1, var2, var3);
        this.h.b(var1, var2, var3);
        if (this.g.aI != var4) {
            bdi var5 = new bdi(this.k, this.k.d, this.k.e);
            int var6 = var5.a();
            int var7 = var5.b();
            this.a(this.k, var6, var7);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.h.a(var1, var2, var3);
        this.a(this.q, this.a, this.l / 2, 5, 16777215);
        super.a(var1, var2, var3);
    }
}

