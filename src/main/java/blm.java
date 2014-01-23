import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class blm {
    public blz[] a;
    public int b;
    private boolean c;

    public blm(blz[] var1) {
        this.a = var1;
        this.b = var1.length;
    }

    public blm(blz[] var1, int var2, int var3, int var4, int var5, float var6, float var7) {
        this(var1);
        float var8 = 0.0F / var6;
        float var9 = 0.0F / var7;
        var1[0] = var1[0].a(var4 / var6 - var8, var3 / var7 + var9);
        var1[1] = var1[1].a(var2 / var6 + var8, var3 / var7 + var9);
        var1[2] = var1[2].a(var2 / var6 + var8, var5 / var7 - var9);
        var1[3] = var1[3].a(var4 / var6 - var8, var5 / var7 - var9);
    }

    public void a() {
        blz[] var1 = new blz[this.a.length];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            var1[var2] = this.a[this.a.length - var2 - 1];
        }

        this.a = var1;
    }

    public void a(bpw var1, float var2) {
        bbg var3 = this.a[1].a.a(this.a[0].a);
        bbg var4 = this.a[1].a.a(this.a[2].a);
        bbg var5 = var4.c(var3).a();
        var1.b();
        if (this.c) {
            var1.c(-((float)var5.a), -((float)var5.b), -((float)var5.c));
        } else {
            var1.c((float)var5.a, (float)var5.b, (float)var5.c);
        }

        for (int var6 = 0; var6 < 4; var6++) {
            blz var7 = this.a[var6];
            var1.a(var7.a.a * var2, var7.a.b * var2, var7.a.c * var2, var7.b, var7.c);
        }

        var1.a();
    }
}

