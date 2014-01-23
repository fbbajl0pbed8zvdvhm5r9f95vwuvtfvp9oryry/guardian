import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akm extends alb implements aka {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    public akm() {
        super(ayc.k);
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return this.a[2];
    }

    @Environment(EnvType.CLIENT)
    public qu b(int var1) {
        if (var1 < 0 || var1 >= this.a.length) {
            var1 = this.a.length - 1;
        }

        return this.a[var1];
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.d(var2, ajz.a, 0, 2);
        } else if (var1.r.nextInt(5) == 0) {
            int var4 = var1.g(var2);
            int var5 = c(var4);
            if (var5 < 2) {
                var1.a(var2, ++var5 << 2 | k(var4).b(), 2);
            }
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        de var3 = k(var1.g(var2));
        var2 = var2.a(var3);
        aju var4 = var1.c(var2);
        return var4 == ajz.r && amp.c(var1.g(var2)) == 3;
    }

    @Override
    public int b() {
        return 28;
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
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.f(var1, var2);
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2);
        de var4 = k(var3);
        int var5 = c(var3);
        int var6 = 4 + var5 * 2;
        int var7 = 5 + var5 * 2;
        float var8 = var6 / 2.0F;
        switch (var4) {
            case d:
                this.a((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, (15.0F - var6) / 16.0F, (8.0F + var8) / 16.0F, 0.75F, 0.9375F);
                break;
            case c:
                this.a((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, 0.0625F, (8.0F + var8) / 16.0F, 0.75F, (1.0F + var6) / 16.0F);
                break;
            case e:
                this.a(0.0625F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, (1.0F + var6) / 16.0F, 0.75F, (8.0F + var8) / 16.0F);
                break;
            case f:
                this.a((15.0F - var6) / 16.0F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, 0.9375F, 0.75F, (8.0F + var8) / 16.0F);
        }
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = (py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.a(var2, var5, 2);
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        if (var3 == de.b || var3 == de.a) {
            var3 = de.c;
        }

        return var3.c().b();
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.d(var2, ajz.a, 0, 2);
        }
    }

    public static int c(int var0) {
        return (var0 & 12) >> 2;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        int var6 = c(var3);
        byte var7 = 1;
        if (var6 >= 2) {
            var7 = 3;
        }

        for (int var8 = 0; var8 < var7; var8++) {
            this.a(var1, var2, new ado(adp.aR, 1, 3));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.aR;
    }

    @Override
    public int j(ahn var1, cw var2) {
        return 3;
    }

    @Override
    public boolean a(ahn var1, cw var2, boolean var3) {
        int var4 = var1.g(var2);
        int var5 = c(var4);
        return var5 < 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[3];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_stage_" + var2);
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        return true;
    }

    @Override
    public void b(ahn var1, Random var2, cw var3) {
        int var4 = var1.g(var3);
        int var5 = k(var4).b();
        int var6 = c(var4);
        var1.a(var3, ++var6 << 2 | var5, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

