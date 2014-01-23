import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class btf {
    private static final bwp a = new bwp("textures/misc/shadow.png");
    protected bte b;
    protected float c;
    protected float d = 1.0F;
    private boolean e = false;

    public abstract void a(ru var1, double d, double e, double f, float g, float h);

    protected abstract bwp a(ru var1);

    public boolean a() {
        return this.e;
    }

    protected void b(ru var1) {
        this.a(this.a(var1));
    }

    protected void a(bwp var1) {
        this.b.e.a(var1);
    }

    private void a(ru var1, double var2, double var4, double var6, float var8) {
        GL11.glDisable(2896);
        qu var9 = ajz.ab.c(0);
        qu var10 = ajz.ab.c(1);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var11 = var1.M * 1.4F;
        GL11.glScalef(var11, var11, var11);
        bpw var12 = bpw.a;
        float var13 = 0.5F;
        float var14 = 0.0F;
        float var15 = var1.N / var11;
        float var16 = (float)(var1.t - var1.C.b);
        GL11.glRotatef(-this.b.j, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.0F, -0.3F + (int)var15 * 0.02F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var17 = 0.0F;
        int var18 = 0;
        var12.b();

        while (var15 > 0.0F) {
            qu var19 = var18 % 2 == 0 ? var9 : var10;
            this.a(bvr.b);
            float var20 = var19.c();
            float var21 = var19.e();
            float var22 = var19.d();
            float var23 = var19.f();
            if (var18 / 2 % 2 == 0) {
                float var24 = var22;
                var22 = var20;
                var20 = var24;
            }

            var12.a(var13 - var14, 0.0F - var16, var17, var22, var23);
            var12.a(-var13 - var14, 0.0F - var16, var17, var20, var23);
            var12.a(-var13 - var14, 1.4F - var16, var17, var20, var21);
            var12.a(var13 - var14, 1.4F - var16, var17, var22, var21);
            var15 -= 0.45F;
            var16 -= 0.45F;
            var13 *= 0.9F;
            var17 += 0.03F;
            var18++;
        }

        var12.a();
        GL11.glPopMatrix();
        GL11.glEnable(2896);
    }

    private void c(ru var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        this.b.e.a(a);
        ahn var10 = this.d();
        GL11.glDepthMask(false);
        float var11 = this.c;
        if (var1 instanceof ss) {
            ss var12 = (ss)var1;
            var11 *= var12.bA();
            if (var12.g()) {
                var11 *= 0.5F;
            }
        }

        double var36 = var1.S + (var1.s - var1.S) * var9;
        double var14 = var1.T + (var1.t - var1.T) * var9 + var1.Z();
        double var16 = var1.U + (var1.u - var1.U) * var9;
        int var18 = py.c(var36 - var11);
        int var19 = py.c(var36 + var11);
        int var20 = py.c(var14 - var11);
        int var21 = py.c(var14);
        int var22 = py.c(var16 - var11);
        int var23 = py.c(var16 + var11);
        double var24 = var2 - var36;
        double var26 = var4 - var14;
        double var28 = var6 - var16;
        bpw var30 = bpw.a;
        var30.b();

        for (int var31 = var18; var31 <= var19; var31++) {
            for (int var32 = var20; var32 <= var21; var32++) {
                for (int var33 = var22; var33 <= var23; var33++) {
                    cw var34 = new cw(var31, var32, var33);
                    aju var35 = var10.c(var34.b());
                    if (var35.o() != ayc.a && var10.l(var34) > 3) {
                        this.a(var35, var2, var4 + var1.Z(), var6, new cw(var31, var32, var33), var8, var11, var24, var26 + var1.Z(), var28);
                    }
                }
            }
        }

        var30.a();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glDepthMask(true);
    }

    private ahn d() {
        return this.b.g;
    }

    private void a(aju var1, double var2, double var4, double var6, cw var8, float var9, float var10, double var11, double var13, double var15) {
        bpw var17 = bpw.a;
        if (var1.d()) {
            double var18 = (var9 - (var4 - (var8.o() + var13)) / 2.0) * 0.5 * this.d().o(var8);
            if (!(var18 < 0.0)) {
                if (var18 > 1.0) {
                    var18 = 1.0;
                }

                var17.a(1.0F, 1.0F, 1.0F, (float)var18);
                double var20 = var8.n() + var1.x() + var11;
                double var22 = var8.n() + var1.y() + var11;
                double var24 = var8.o() + var1.z() + var13 + 0.015625;
                double var26 = var8.p() + var1.B() + var15;
                double var28 = var8.p() + var1.C() + var15;
                float var30 = (float)((var2 - var20) / 2.0 / var10 + 0.5);
                float var31 = (float)((var2 - var22) / 2.0 / var10 + 0.5);
                float var32 = (float)((var6 - var26) / 2.0 / var10 + 0.5);
                float var33 = (float)((var6 - var28) / 2.0 / var10 + 0.5);
                var17.a(var20, var24, var26, var30, var32);
                var17.a(var20, var24, var28, var30, var33);
                var17.a(var22, var24, var28, var31, var33);
                var17.a(var22, var24, var26, var31, var32);
            }
        }
    }

    public static void a(bbd var0, double var1, double var3, double var5) {
        GL11.glDisable(3553);
        bpw var7 = bpw.a;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var7.b();
        var7.b(var1, var3, var5);
        var7.c(0.0F, 0.0F, -1.0F);
        var7.a(var0.a, var0.e, var0.c);
        var7.a(var0.d, var0.e, var0.c);
        var7.a(var0.d, var0.b, var0.c);
        var7.a(var0.a, var0.b, var0.c);
        var7.c(0.0F, 0.0F, 1.0F);
        var7.a(var0.a, var0.b, var0.f);
        var7.a(var0.d, var0.b, var0.f);
        var7.a(var0.d, var0.e, var0.f);
        var7.a(var0.a, var0.e, var0.f);
        var7.c(0.0F, -1.0F, 0.0F);
        var7.a(var0.a, var0.b, var0.c);
        var7.a(var0.d, var0.b, var0.c);
        var7.a(var0.d, var0.b, var0.f);
        var7.a(var0.a, var0.b, var0.f);
        var7.c(0.0F, 1.0F, 0.0F);
        var7.a(var0.a, var0.e, var0.f);
        var7.a(var0.d, var0.e, var0.f);
        var7.a(var0.d, var0.e, var0.c);
        var7.a(var0.a, var0.e, var0.c);
        var7.c(-1.0F, 0.0F, 0.0F);
        var7.a(var0.a, var0.b, var0.f);
        var7.a(var0.a, var0.e, var0.f);
        var7.a(var0.a, var0.e, var0.c);
        var7.a(var0.a, var0.b, var0.c);
        var7.c(1.0F, 0.0F, 0.0F);
        var7.a(var0.d, var0.b, var0.c);
        var7.a(var0.d, var0.e, var0.c);
        var7.a(var0.d, var0.e, var0.f);
        var7.a(var0.d, var0.b, var0.f);
        var7.b(0.0, 0.0, 0.0);
        var7.a();
        GL11.glEnable(3553);
    }

    public static void a(bbd var0) {
        bpw var1 = bpw.a;
        var1.b();
        var1.a(var0.a, var0.e, var0.c);
        var1.a(var0.d, var0.e, var0.c);
        var1.a(var0.d, var0.b, var0.c);
        var1.a(var0.a, var0.b, var0.c);
        var1.a(var0.a, var0.b, var0.f);
        var1.a(var0.d, var0.b, var0.f);
        var1.a(var0.d, var0.e, var0.f);
        var1.a(var0.a, var0.e, var0.f);
        var1.a(var0.a, var0.b, var0.c);
        var1.a(var0.d, var0.b, var0.c);
        var1.a(var0.d, var0.b, var0.f);
        var1.a(var0.a, var0.b, var0.f);
        var1.a(var0.a, var0.e, var0.f);
        var1.a(var0.d, var0.e, var0.f);
        var1.a(var0.d, var0.e, var0.c);
        var1.a(var0.a, var0.e, var0.c);
        var1.a(var0.a, var0.b, var0.f);
        var1.a(var0.a, var0.e, var0.f);
        var1.a(var0.a, var0.e, var0.c);
        var1.a(var0.a, var0.b, var0.c);
        var1.a(var0.d, var0.b, var0.c);
        var1.a(var0.d, var0.e, var0.c);
        var1.a(var0.d, var0.e, var0.f);
        var1.a(var0.d, var0.b, var0.f);
        var1.a();
    }

    public void a(bte var1) {
        this.b = var1;
    }

    public void b(ru var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.b.l.i && this.c > 0.0F && !var1.aq()) {
            double var10 = this.b.a(var1.s, var1.t, var1.u);
            float var12 = (float)((1.0 - var10 / 256.0) * this.d);
            if (var12 > 0.0F) {
                this.c(var1, var2, var4, var6, var12, var9);
            }
        }

        if (var1.aA()) {
            this.a(var1, var2, var4, var6, var9);
        }
    }

    public bdc c() {
        return this.b.a();
    }

    public void a(qv var1) {
    }

    protected void a(ru var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.f(this.b.h);
        if (!(var10 > var9 * var9)) {
            bdc var12 = this.c();
            float var13 = 1.6F;
            float var14 = 0.016666668F * var13;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var3 + 0.0F, (float)var5 + var1.N + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-this.b.j, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.b.k, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-var14, -var14, var14);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            bpw var15 = bpw.a;
            byte var16 = 0;
            if (var2.equals("deadmau5")) {
                var16 = -10;
            }

            GL11.glDisable(3553);
            var15.b();
            int var17 = var12.a(var2) / 2;
            var15.a(0.0F, 0.0F, 0.0F, 0.25F);
            var15.a(-var17 - 1, -1 + var16, 0.0);
            var15.a(-var17 - 1, 8 + var16, 0.0);
            var15.a(var17 + 1, 8 + var16, 0.0);
            var15.a(var17 + 1, -1 + var16, 0.0);
            var15.a();
            GL11.glEnable(3553);
            var12.b(var2, -var12.a(var2) / 2, var16, 553648127);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            var12.b(var2, -var12.a(var2) / 2, var16, -1);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }
}

