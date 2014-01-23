import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bgf implements bds {
    private final bbv b;
    private final String c;
    private final bdj d;
    private final bdj e;

    private bgf(bgc var1, bbv var2) {
        this.a = var1;
        this.b = var2;
        this.c = bxe.a(var2.g());
        this.d = new bdj(0, 0, 0, 75, 18, bxe.a(var2.g()));
        this.e = new bdj(0, 0, 0, 50, 18, bxe.a("controls.reset"));
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        boolean var10 = bgc.b(this.a).f == this.b;
        bgc.a(this.a).l.b(this.c, var2 + 90 - bgc.c(this.a), var3 + var5 / 2 - bgc.a(this.a).l.a / 2, 16777215);
        this.e.h = var2 + 190;
        this.e.i = var3;
        this.e.l = this.b.i() != this.b.h();
        this.e.a(bgc.a(this.a), var7, var8);
        this.d.h = var2 + 105;
        this.d.i = var3;
        this.d.j = bcr.c(this.b.i());
        boolean var11 = false;
        if (this.b.i() != 0) {
            for (bbv var15 : bgc.a(this.a).u.as) {
                if (var15 != this.b && var15.i() == this.b.i()) {
                    var11 = true;
                    break;
                }
            }
        }

        if (var10) {
            this.d.j = a.p + "> " + a.o + this.d.j + a.p + " <";
        } else if (var11) {
            this.d.j = a.m + this.d.j;
        }

        this.d.a(bgc.a(this.a), var7, var8);
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.d.c(bgc.a(this.a), var2, var3)) {
            bgc.b(this.a).f = this.b;
            return true;
        } else if (this.e.c(bgc.a(this.a), var2, var3)) {
            bgc.a(this.a).u.a(this.b, this.b.h());
            bbv.b();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.d.a(var2, var3);
        this.e.a(var2, var3);
    }
}

