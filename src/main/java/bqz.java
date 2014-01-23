import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqz extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ame)var1, var2);
    }

    private boolean a(ame var1, cw var2) {
        bpw var3 = bpw.a;
        var3.b(var1.c((ahw)this.a, var2));
        int var4 = var1.d(this.a, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.b(var5, var6, var7);
        return this.a(var1, var2, this.a.g(var2), false);
    }

    private boolean a(ame var1, cw var2, int var3, boolean var4) {
        bpw var5 = bpw.a;
        de var6 = ame.b(var3);
        double var7 = 0.625;
        this.a(0.0, var7, 0.0, 1.0, 1.0, 1.0);
        if (var4) {
            var5.b();
            var5.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a, var3));
            var5.a();
            var5.b();
            var5.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b, var3));
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c, var3));
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d, var3));
            var5.a();
            var5.b();
            var5.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e, var3));
            var5.a();
            var5.b();
            var5.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f, var3));
            var5.a();
        } else {
            this.c(var1, var2);
        }

        if (!var4) {
            var5.b(var1.c((ahw)this.a, var2));
            int var9 = var1.d(this.a, var2);
            float var10 = (var9 >> 16 & 0xFF) / 255.0F;
            float var11 = (var9 >> 8 & 0xFF) / 255.0F;
            float var12 = (var9 & 0xFF) / 255.0F;
            if (bpi.a) {
                float var13 = (var10 * 30.0F + var11 * 59.0F + var12 * 11.0F) / 100.0F;
                float var14 = (var10 * 30.0F + var11 * 70.0F) / 100.0F;
                float var15 = (var10 * 30.0F + var12 * 70.0F) / 100.0F;
                var10 = var13;
                var11 = var14;
                var12 = var15;
            }

            var5.b(var10, var11, var12);
        }

        qu var22 = ame.e("hopper_outside");
        qu var23 = ame.e("hopper_inside");
        float var24 = 0.125F;
        if (var4) {
            var5.b();
            var5.c(1.0F, 0.0F, 0.0F);
            this.f(var1, -1.0F + var24, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 1.0F - var24, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, -1.0F + var24, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 1.0F - var24, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, -1.0 + var7, 0.0, var23);
            var5.a();
        } else {
            double var25 = var2.n();
            double var27 = var2.o();
            double var16 = var2.p();
            this.f(var1, var25 - 1.0 + var24, var27, var16, var22);
            this.e(var1, var25 + 1.0 - var24, var27, var16, var22);
            this.d(var1, var25, var27, var16 - 1.0 + var24, var22);
            this.c(var1, var25, var27, var16 + 1.0 - var24, var22);
            this.b(var1, var25, var27 - 1.0 + var7, var16, var23);
        }

        this.a(var22);
        double var26 = 0.25;
        double var28 = 0.25;
        double var29 = var7;
        this.a(var26, var28, var26, 1.0 - var26, var29 - 0.002, 1.0 - var26);
        if (var4) {
            var5.b();
            var5.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
            var5.b();
            var5.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, var22);
            var5.a();
        } else {
            this.c(var1, var2);
        }

        if (!var4) {
            double var18 = 0.375;
            double var20 = 0.25;
            this.a(var22);
            switch (var6) {
                case a:
                    this.a(var18, 0.0, var18, 1.0 - var18, 0.25, 1.0 - var18);
                    this.c(var1, var2);
                    break;
                case c:
                    this.a(var18, var28, 0.0, 1.0 - var18, var28 + var20, var26);
                    this.c(var1, var2);
                    break;
                case d:
                    this.a(var18, var28, 1.0 - var26, 1.0 - var18, var28 + var20, 1.0);
                    this.c(var1, var2);
                    break;
                case e:
                    this.a(0.0, var28, var18, var26, var28 + var20, 1.0 - var18);
                    this.c(var1, var2);
                    break;
                case f:
                    this.a(1.0 - var26, var28, var18, 1.0, var28 + var20, 1.0 - var18);
                    this.c(var1, var2);
            }
        }

        this.a();
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.a((ame)var1, cw.a, 0, true);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

