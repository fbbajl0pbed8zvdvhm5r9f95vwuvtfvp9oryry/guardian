import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bty extends btf {
    private static final Logger a = LogManager.getLogger();
    private static final bwp e = new bwp("textures/misc/enchanted_item_glint.png");
    protected bli h;
    protected bli i;

    public bty(bli var1, float var2) {
        this.h = var1;
        this.c = var2;
    }

    public void a(bli var1) {
        this.i = var1;
    }

    private float a(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void a(sr var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        this.h.n = this.d(var1, var9);
        this.h.o = var1.an();
        this.h.q = var1.g();
        if (this.i != null) {
            this.i.n = this.h.n;
            this.i.o = this.h.o;
            this.i.q = this.h.q;
        }

        try {
            float var10 = this.a(var1.aN, var1.aM, var9);
            float var11 = this.a(var1.aP, var1.aO, var9);
            if (var1.an() && var1.m instanceof sr) {
                sr var12 = (sr)var1.m;
                var10 = this.a(var12.aN, var12.aM, var9);
                float var13 = py.g(var11 - var10);
                if (var13 < -85.0F) {
                    var13 = -85.0F;
                }

                if (var13 >= 85.0F) {
                    var13 = 85.0F;
                }

                var10 = var11 - var13;
                if (var13 * var13 > 2500.0F) {
                    var10 += var13 * 0.2F;
                }
            }

            float var25 = var1.B + (var1.z - var1.B) * var9;
            this.a(var1, var2, var4, var6);
            float var26 = this.b(var1, var9);
            this.a(var1, var26, var10, var9);
            float var14 = 0.0625F;
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.a(var1, var9);
            GL11.glTranslatef(0.0F, -1.5078125F, 0.0F);
            float var15 = var1.aE + (var1.aF - var1.aE) * var9;
            float var16 = var1.aG - var1.aF * (1.0F - var9);
            if (var1.g()) {
                var16 *= 3.0F;
            }

            if (var15 > 1.0F) {
                var15 = 1.0F;
            }

            GL11.glEnable(3008);
            this.h.a(var1, var16, var15, var9);
            this.a(var1, var16, var15, var26, var11 - var10, var25, 0.0625F);

            for (int var17 = 0; var17 < 4; var17++) {
                this.a(var1, var9, var10, var11, var25, var26, 0.0625F, var15, var16, var17);
            }

            GL11.glDepthMask(true);
            this.c(var1, var9);
            float var27 = var1.c(var9);
            int var18 = this.a(var1, var27, var9);
            cbj.j(cbj.c);
            GL11.glDisable(3553);
            cbj.j(cbj.b);
            if ((var18 >> 24 & 0xFF) > 0 || var1.ax > 0 || var1.aA > 0) {
                GL11.glDisable(3553);
                GL11.glDisable(3008);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glDepthFunc(514);
                if (var1.ax > 0 || var1.aA > 0) {
                    this.a(var1, var9, var10, var11, var25, var26, 0.0625F, var15, var16, var27, 0.0F, 0.0F, 0.4F);
                }

                if ((var18 >> 24 & 0xFF) > 0) {
                    float var19 = (var18 >> 16 & 0xFF) / 255.0F;
                    float var20 = (var18 >> 8 & 0xFF) / 255.0F;
                    float var21 = (var18 & 0xFF) / 255.0F;
                    float var22 = (var18 >> 24 & 0xFF) / 255.0F;
                    this.a(var1, var9, var10, var11, var25, var26, 0.0625F, var15, var16, var19, var20, var21, var22);
                }

                GL11.glDepthFunc(515);
                GL11.glDisable(3042);
                GL11.glEnable(3008);
                GL11.glEnable(3553);
            }

            GL11.glDisable(32826);
        } catch (Exception var23) {
            a.error("Couldn't render entity", var23);
        }

        cbj.j(cbj.c);
        GL11.glEnable(3553);
        cbj.j(cbj.b);
        GL11.glEnable(2884);
        GL11.glPopMatrix();
        this.b(var1, var2, var4, var6);
    }

    private void a(
        sr var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13
    ) {
        GL11.glColor4f(var10, var11, var12, var13);
        this.h.a(var1, var9, var8, var6, var4 - var3, var5, var7);

        for (int var14 = 0; var14 < 4; var14++) {
            if (this.b(var1, var14, var2) > 0) {
                GL11.glColor4f(var10, var11, var12, var13);
                this.i.a(var1, var9, var8, var6, var4 - var3, var5, var7);
            }
        }
    }

    private void a(sr var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10) {
        int var11 = this.a(var1, var10, var2);
        if (var11 > 0) {
            this.i.a(var1, var9, var8, var2);
            this.i.a(var1, var9, var8, var6, var4 - var3, var5, var7);
            if ((var11 & 16) == 16) {
                this.c(var1, var10, var2);
                this.i.a(var1, var9, var8, var6, var4 - var3, var5, var7);
            }

            if ((var11 & 15) == 15) {
                float var12 = var1.aa + var2;
                this.a(e);
                GL11.glEnable(3042);
                float var13 = 0.5F;
                GL11.glColor4f(var13, var13, var13, 1.0F);
                GL11.glDepthFunc(514);
                GL11.glDepthMask(false);

                for (int var14 = 0; var14 < 2; var14++) {
                    GL11.glDisable(2896);
                    float var15 = 0.76F;
                    GL11.glColor4f(0.5F * var15, 0.25F * var15, 0.8F * var15, 1.0F);
                    GL11.glBlendFunc(768, 1);
                    GL11.glMatrixMode(5890);
                    GL11.glLoadIdentity();
                    float var16 = var12 * (0.001F + var14 * 0.003F) * 20.0F;
                    float var17 = 0.33333334F;
                    GL11.glScalef(var17, var17, var17);
                    GL11.glRotatef(30.0F - var14 * 60.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, var16, 0.0F);
                    GL11.glMatrixMode(5888);
                    this.i.a(var1, var9, var8, var6, var4 - var3, var5, var7);
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glDepthMask(true);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glEnable(2896);
                GL11.glDisable(3042);
                GL11.glDepthFunc(515);
            }

            GL11.glDisable(3042);
            GL11.glEnable(3008);
        }
    }

    protected void a(sr var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.b(var1);
        if (!var1.aq()) {
            this.h.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (!var1.d(bby.B().h)) {
            GL11.glPushMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
            GL11.glDepthMask(false);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.003921569F);
            this.h.a(var1, var2, var3, var4, var5, var6, var7);
            GL11.glDisable(3042);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glPopMatrix();
            GL11.glDepthMask(true);
        } else {
            this.h.a(var2, var3, var4, var5, var6, var7, var1);
        }
    }

    protected void a(sr var1, double var2, double var4, double var6) {
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
    }

    protected void a(sr var1, float var2, float var3, float var4) {
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.aA > 0) {
            float var5 = (var1.aA + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = py.c(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GL11.glRotatef(var5 * this.a(var1), 0.0F, 0.0F, 1.0F);
        } else {
            String var7 = a.a(var1.b_());
            if (var7 != null && (var7.equals("Dinnerbone") || var7.equals("Grumm")) && (!(var1 instanceof zh) || ((zh)var1).a(zl.a))) {
                GL11.glTranslatef(0.0F, var1.N + 0.1F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }

    protected float d(sr var1, float var2) {
        return var1.j(var2);
    }

    protected float b(sr var1, float var2) {
        return var1.aa + var2;
    }

    protected void c(sr var1, float var2) {
    }

    protected void e(sr var1, float var2) {
        int var3 = var1.bc();
        if (var3 > 0) {
            zm var4 = new zm(var1.o, var1.s, var1.t, var1.u);
            Random var5 = new Random(var1.A());
            bbw.a();

            for (int var6 = 0; var6 < var3; var6++) {
                GL11.glPushMatrix();
                bmo var7 = this.h.a(var5);
                bmj var8 = (bmj)var7.l.get(var5.nextInt(var7.l.size()));
                var7.c(0.0625F);
                float var9 = var5.nextFloat();
                float var10 = var5.nextFloat();
                float var11 = var5.nextFloat();
                float var12 = (var8.a + (var8.d - var8.a) * var9) / 16.0F;
                float var13 = (var8.b + (var8.e - var8.b) * var10) / 16.0F;
                float var14 = (var8.c + (var8.f - var8.c) * var11) / 16.0F;
                GL11.glTranslatef(var12, var13, var14);
                var9 = var9 * 2.0F - 1.0F;
                var10 = var10 * 2.0F - 1.0F;
                var11 = var11 * 2.0F - 1.0F;
                var9 *= -1.0F;
                var10 *= -1.0F;
                var11 *= -1.0F;
                float var15 = py.c(var9 * var9 + var11 * var11);
                var4.A = var4.y = (float)(Math.atan2(var9, var11) * 180.0 / (float) Math.PI);
                var4.B = var4.z = (float)(Math.atan2(var10, var15) * 180.0 / (float) Math.PI);
                double var16 = 0.0;
                double var18 = 0.0;
                double var20 = 0.0;
                float var22 = 0.0F;
                this.b.a(var4, var16, var18, var20, var22, var2);
                GL11.glPopMatrix();
            }

            bbw.b();
        }
    }

    protected int b(sr var1, int var2, float var3) {
        return this.a(var1, var2, var3);
    }

    protected int a(sr var1, int var2, float var3) {
        return 0;
    }

    protected void c(sr var1, int var2, float var3) {
    }

    protected float a(sr var1) {
        return 90.0F;
    }

    protected int a(sr var1, float var2, float var3) {
        return 0;
    }

    protected void a(sr var1, float var2) {
    }

    protected void b(sr var1, double var2, double var4, double var6) {
        GL11.glAlphaFunc(516, 0.1F);
        if (this.b(var1)) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.f(this.b.h);
            float var12 = var1.ao() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.c_().d();
                if (var1.ao()) {
                    bdc var14 = this.c();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + var1.N + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.b.j, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.b.k, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    cbj.c(770, 771, 1, 0);
                    bpw var15 = bpw.a;
                    GL11.glDisable(3553);
                    var15.b();
                    int var16 = var14.a(var13) / 2;
                    var15.a(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.a(-var16 - 1, -1.0, 0.0);
                    var15.a(-var16 - 1, 8.0, 0.0);
                    var15.a(var16 + 1, 8.0, 0.0);
                    var15.a(var16 + 1, -1.0, 0.0);
                    var15.a();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.b(var13, -var14.a(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else {
                    this.a(var1, var2, var4, var6, var13, var9, var10);
                }
            }
        }
    }

    protected boolean b(sr var1) {
        return bby.w() && var1 != this.b.h && !var1.d(bby.B().h) && var1.l == null;
    }

    protected void a(sr var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var1.bp()) {
            this.a(var1, var8, var2, var4 - 1.5, var6, 64);
        } else {
            this.a(var1, var8, var2, var4, var6, 64);
        }
    }
}

