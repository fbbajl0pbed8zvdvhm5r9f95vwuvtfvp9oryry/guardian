import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akw extends ajo {
    private qu[] a = new qu[2];

    public akw() {
        super(ayc.d);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.a(ace.d);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return var1.g(var2);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
    }

    @Override
    public void b_(ahn var1, cw var2) {
    }

    public void l(ahn var1, cw var2) {
        if (!var1.s.p()) {
            int var3 = var1.g(var2);
            int var4 = var1.b(ahy.a, var2) - var1.ab();
            float var5 = var1.d(1.0F);
            if (var5 < (float) Math.PI) {
                var5 += (0.0F - var5) * 0.2F;
            } else {
                var5 += ((float) (Math.PI * 2) - var5) * 0.2F;
            }

            var4 = Math.round(var4 * py.b(var5));
            if (var4 < 0) {
                var4 = 0;
            }

            if (var4 > 15) {
                var4 = 15;
            }

            if (var3 != var4) {
                var1.a(var2, var4, 3);
            }
        }
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new apz();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 == de.b ? this.a[0] : this.a[1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a[0] = var1.a(this.N() + "_top");
        this.a[1] = var1.a(this.N() + "_side");
    }
}

