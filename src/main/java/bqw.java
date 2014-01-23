import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqw extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((alr)var1, var2);
    }

    public boolean a(alr var1, cw var2) {
        int var3 = this.a.g(var2);
        boolean var4 = alr.b(var3);
        de var5 = alb.k(var3);
        float var6 = 0.375F;
        float var7 = 0.5625F;
        float var8 = 0.75F;
        float var9 = 0.9375F;
        float var10 = 0.3125F;
        float var11 = 1.0F;
        if ((var5 == de.c || var5 == de.d) && this.a.c(var2.e()) == ajz.bK && this.a.c(var2.f()) == ajz.bK
            || (var5 == de.f || var5 == de.e) && this.a.c(var2.c()) == ajz.bK && this.a.c(var2.d()) == ajz.bK) {
            var6 -= 0.1875F;
            var7 -= 0.1875F;
            var8 -= 0.1875F;
            var9 -= 0.1875F;
            var10 -= 0.1875F;
            var11 -= 0.1875F;
        }

        this.e = true;
        if (var5 != de.f && var5 != de.e) {
            float var19 = 0.0F;
            float var30 = 0.125F;
            float var42 = 0.4375F;
            float var53 = 0.5625F;
            this.a(var19, var10, var42, var30, var11, var53);
            this.c(var1, var2);
            var19 = 0.875F;
            var30 = 1.0F;
            this.a(var19, var10, var42, var30, var11, var53);
            this.c(var1, var2);
        } else {
            this.r = 1;
            float var12 = 0.4375F;
            float var13 = 0.5625F;
            float var14 = 0.0F;
            float var15 = 0.125F;
            this.a(var12, var10, var14, var13, var11, var15);
            this.c(var1, var2);
            var14 = 0.875F;
            var15 = 1.0F;
            this.a(var12, var10, var14, var13, var11, var15);
            this.c(var1, var2);
            this.r = 0;
        }

        if (var4) {
            if (var5 == de.c || var5 == de.d) {
                this.r = 1;
            }

            if (var5 == de.f) {
                float var21 = 0.0F;
                float var32 = 0.125F;
                float var43 = 0.875F;
                float var54 = 1.0F;
                float var16 = 0.5625F;
                float var17 = 0.8125F;
                float var18 = 0.9375F;
                this.a(0.8125, var6, 0.0, 0.9375, var9, 0.125);
                this.c(var1, var2);
                this.a(0.8125, var6, 0.875, 0.9375, var9, 1.0);
                this.c(var1, var2);
                this.a(0.5625, var6, 0.0, 0.8125, var7, 0.125);
                this.c(var1, var2);
                this.a(0.5625, var6, 0.875, 0.8125, var7, 1.0);
                this.c(var1, var2);
                this.a(0.5625, var8, 0.0, 0.8125, var9, 0.125);
                this.c(var1, var2);
                this.a(0.5625, var8, 0.875, 0.8125, var9, 1.0);
                this.c(var1, var2);
            } else if (var5 == de.e) {
                float var22 = 0.0F;
                float var33 = 0.125F;
                float var44 = 0.875F;
                float var55 = 1.0F;
                float var63 = 0.0625F;
                float var66 = 0.1875F;
                float var69 = 0.4375F;
                this.a(0.0625, var6, 0.0, 0.1875, var9, 0.125);
                this.c(var1, var2);
                this.a(0.0625, var6, 0.875, 0.1875, var9, 1.0);
                this.c(var1, var2);
                this.a(0.1875, var6, 0.0, 0.4375, var7, 0.125);
                this.c(var1, var2);
                this.a(0.1875, var6, 0.875, 0.4375, var7, 1.0);
                this.c(var1, var2);
                this.a(0.1875, var8, 0.0, 0.4375, var9, 0.125);
                this.c(var1, var2);
                this.a(0.1875, var8, 0.875, 0.4375, var9, 1.0);
                this.c(var1, var2);
            } else if (var5 == de.d) {
                float var23 = 0.0F;
                float var34 = 0.125F;
                float var45 = 0.875F;
                float var56 = 1.0F;
                float var64 = 0.5625F;
                float var67 = 0.8125F;
                float var70 = 0.9375F;
                this.a(0.0, var6, 0.8125, 0.125, var9, 0.9375);
                this.c(var1, var2);
                this.a(0.875, var6, 0.8125, 1.0, var9, 0.9375);
                this.c(var1, var2);
                this.a(0.0, var6, 0.5625, 0.125, var7, 0.8125);
                this.c(var1, var2);
                this.a(0.875, var6, 0.5625, 1.0, var7, 0.8125);
                this.c(var1, var2);
                this.a(0.0, var8, 0.5625, 0.125, var9, 0.8125);
                this.c(var1, var2);
                this.a(0.875, var8, 0.5625, 1.0, var9, 0.8125);
                this.c(var1, var2);
            } else if (var5 == de.c) {
                float var24 = 0.0F;
                float var35 = 0.125F;
                float var46 = 0.875F;
                float var57 = 1.0F;
                float var65 = 0.0625F;
                float var68 = 0.1875F;
                float var71 = 0.4375F;
                this.a(0.0, var6, 0.0625, 0.125, var9, 0.1875);
                this.c(var1, var2);
                this.a(0.875, var6, 0.0625, 1.0, var9, 0.1875);
                this.c(var1, var2);
                this.a(0.0, var6, 0.1875, 0.125, var7, 0.4375);
                this.c(var1, var2);
                this.a(0.875, var6, 0.1875, 1.0, var7, 0.4375);
                this.c(var1, var2);
                this.a(0.0, var8, 0.1875, 0.125, var9, 0.4375);
                this.c(var1, var2);
                this.a(0.875, var8, 0.1875, 1.0, var9, 0.4375);
                this.c(var1, var2);
            }
        } else if (var5 != de.f && var5 != de.e) {
            float var26 = 0.375F;
            float var37 = 0.5F;
            float var51 = 0.4375F;
            float var62 = 0.5625F;
            this.a(var26, var6, var51, var37, var9, var62);
            this.c(var1, var2);
            var26 = 0.5F;
            var37 = 0.625F;
            this.a(var26, var6, var51, var37, var9, var62);
            this.c(var1, var2);
            var26 = 0.625F;
            var37 = 0.875F;
            this.a(var26, var6, var51, var37, var7, var62);
            this.c(var1, var2);
            this.a(var26, var8, var51, var37, var9, var62);
            this.c(var1, var2);
            var26 = 0.125F;
            var37 = 0.375F;
            this.a(var26, var6, var51, var37, var7, var62);
            this.c(var1, var2);
            this.a(var26, var8, var51, var37, var9, var62);
            this.c(var1, var2);
        } else {
            this.r = 1;
            float var25 = 0.4375F;
            float var36 = 0.5625F;
            float var47 = 0.375F;
            float var58 = 0.5F;
            this.a(var25, var6, var47, var36, var9, var58);
            this.c(var1, var2);
            var47 = 0.5F;
            var58 = 0.625F;
            this.a(var25, var6, var47, var36, var9, var58);
            this.c(var1, var2);
            var47 = 0.625F;
            var58 = 0.875F;
            this.a(var25, var6, var47, var36, var7, var58);
            this.c(var1, var2);
            this.a(var25, var8, var47, var36, var9, var58);
            this.c(var1, var2);
            var47 = 0.125F;
            var58 = 0.375F;
            this.a(var25, var6, var47, var36, var7, var58);
            this.c(var1, var2);
            this.a(var25, var8, var47, var36, var9, var58);
            this.c(var1, var2);
        }

        this.e = false;
        this.r = 0;
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;

        for (int var5 = 0; var5 < 3; var5++) {
            float var6 = 0.0625F;
            if (var5 == 0) {
                this.a(0.5F - var6, 0.3F, 0.0, 0.5F + var6, 1.0, var6 * 2.0F);
            }

            if (var5 == 1) {
                this.a(0.5F - var6, 0.3F, 1.0F - var6 * 2.0F, 0.5F + var6, 1.0, 1.0);
            }

            var6 = 0.0625F;
            if (var5 == 2) {
                this.a(0.5F - var6, 0.5, 0.0, 0.5F + var6, 1.0F - var6, 1.0);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.b();
            var4.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a));
            var4.a();
            var4.b();
            var4.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b));
            var4.a();
            var4.b();
            var4.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c));
            var4.a();
            var4.b();
            var4.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d));
            var4.a();
            var4.b();
            var4.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e));
            var4.a();
            var4.b();
            var4.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f));
            var4.a();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }
}

