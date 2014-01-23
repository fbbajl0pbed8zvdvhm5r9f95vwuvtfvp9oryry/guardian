import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpn {
    private static final bwp a = new bwp("textures/misc/enchanted_item_glint.png");
    private static final bwp b = new bwp("textures/map/map_background.png");
    private static final bwp c = new bwp("textures/misc/underwater.png");
    private bby d;
    private ado e;
    private float f;
    private float g;
    private int h = -1;

    public bpn(bby var1) {
        this.d = var1;
    }

    public void a(sr var1, ado var2, int var3) {
        GL11.glPushMatrix();
        bvx var4 = this.d.P();
        adm var5 = var2.b();
        aju var6 = aju.a(var5);
        if (var2 != null && var6 != null && var6.i() == ahf.d) {
            GL11.glEnable(3042);
            GL11.glEnable(2884);
            cbj.c(770, 771, 1, 0);
        }

        if (var2.d() == 0 && var5 instanceof abs && bqe.a(var6.b())) {
            var4.a(var4.a(0));
            if (var2 != null && var6 != null && var6.i() == ahf.d) {
                GL11.glDepthMask(false);
                bqe.a.a(var6, var2.k(), 1.0F);
                GL11.glDepthMask(true);
            } else {
                bqe.a.a(var6, var2.k(), 1.0F);
            }
        } else {
            qu var7 = var1.b(var2, var3);
            if (var7 == null) {
                GL11.glPopMatrix();
                return;
            }

            var4.a(var4.a(var2.d()));
            bwa.a(false, false, 1.0F);
            bpw var8 = bpw.a;
            float var9 = var7.c();
            float var10 = var7.d();
            float var11 = var7.e();
            float var12 = var7.f();
            float var13 = 0.0F;
            float var14 = 0.3F;
            GL11.glEnable(32826);
            GL11.glTranslatef(-var13, -var14, 0.0F);
            float var15 = 1.5F;
            GL11.glScalef(var15, var15, var15);
            GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
            a(var8, var10, var11, var9, var12, var7.a(), var7.b(), 0.0625F);
            if (var2.v() && var3 == 0) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                var4.a(a);
                GL11.glEnable(3042);
                cbj.c(768, 1, 1, 0);
                float var16 = 0.76F;
                GL11.glColor4f(0.5F * var16, 0.25F * var16, 0.8F * var16, 1.0F);
                GL11.glMatrixMode(5890);
                GL11.glPushMatrix();
                float var17 = 0.125F;
                GL11.glScalef(var17, var17, var17);
                float var18 = (float)(bby.K() % 3000L) / 3000.0F * 8.0F;
                GL11.glTranslatef(var18, 0.0F, 0.0F);
                GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                a(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                GL11.glScalef(var17, var17, var17);
                var18 = (float)(bby.K() % 4873L) / 4873.0F * 8.0F;
                GL11.glTranslatef(-var18, 0.0F, 0.0F);
                GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                a(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                GL11.glDisable(3042);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            GL11.glDisable(32826);
            var4.a(var4.a(var2.d()));
            bwa.b();
        }

        if (var2 != null && var6 != null && var6.i() == ahf.d) {
            GL11.glDisable(3042);
        }

        GL11.glPopMatrix();
    }

    public static void a(bpw var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
        var0.b();
        var0.c(0.0F, 0.0F, 1.0F);
        var0.a(0.0, 0.0, 0.0, var1, var4);
        var0.a(1.0, 0.0, 0.0, var3, var4);
        var0.a(1.0, 1.0, 0.0, var3, var2);
        var0.a(0.0, 1.0, 0.0, var1, var2);
        var0.a();
        var0.b();
        var0.c(0.0F, 0.0F, -1.0F);
        var0.a(0.0, 1.0, 0.0F - var7, var1, var2);
        var0.a(1.0, 1.0, 0.0F - var7, var3, var2);
        var0.a(1.0, 0.0, 0.0F - var7, var3, var4);
        var0.a(0.0, 0.0, 0.0F - var7, var1, var4);
        var0.a();
        float var8 = 0.5F * (var1 - var3) / var5;
        float var9 = 0.5F * (var4 - var2) / var6;
        var0.b();
        var0.c(-1.0F, 0.0F, 0.0F);

        for (int var10 = 0; var10 < var5; var10++) {
            float var11 = (float)var10 / var5;
            float var12 = var1 + (var3 - var1) * var11 - var8;
            float var13 = var11;
            var0.a(var13, 0.0, 0.0F - var7, var12, var4);
            var0.a(var13, 0.0, 0.0, var12, var4);
            var0.a(var13, 1.0, 0.0, var12, var2);
            var0.a(var13, 1.0, 0.0F - var7, var12, var2);
        }

        var0.a();
        var0.b();
        var0.c(1.0F, 0.0F, 0.0F);

        for (int var14 = 0; var14 < var5; var14++) {
            float var17 = (float)var14 / var5;
            float var20 = var1 + (var3 - var1) * var17 - var8;
            float var23 = var17 + 1.0F / var5;
            var0.a(var23, 1.0, 0.0F - var7, var20, var2);
            var0.a(var23, 1.0, 0.0, var20, var2);
            var0.a(var23, 0.0, 0.0, var20, var4);
            var0.a(var23, 0.0, 0.0F - var7, var20, var4);
        }

        var0.a();
        var0.b();
        var0.c(0.0F, 1.0F, 0.0F);

        for (int var15 = 0; var15 < var6; var15++) {
            float var18 = (float)var15 / var6;
            float var21 = var4 + (var2 - var4) * var18 - var9;
            float var24 = var18 + 1.0F / var6;
            var0.a(0.0, var24, 0.0, var1, var21);
            var0.a(1.0, var24, 0.0, var3, var21);
            var0.a(1.0, var24, 0.0F - var7, var3, var21);
            var0.a(0.0, var24, 0.0F - var7, var1, var21);
        }

        var0.a();
        var0.b();
        var0.c(0.0F, -1.0F, 0.0F);

        for (int var16 = 0; var16 < var6; var16++) {
            float var19 = (float)var16 / var6;
            float var22 = var4 + (var2 - var4) * var19 - var9;
            float var25 = var19;
            var0.a(1.0, var25, 0.0, var3, var22);
            var0.a(0.0, var25, 0.0, var1, var22);
            var0.a(0.0, var25, 0.0F - var7, var1, var22);
            var0.a(1.0, var25, 0.0F - var7, var3, var22);
        }

        var0.a();
    }

    public void a(float var1) {
        float var2 = this.g + (this.f - this.g) * var1;
        boy var3 = this.d.h;
        float var4 = var3.B + (var3.z - var3.B) * var1;
        GL11.glPushMatrix();
        GL11.glRotatef(var4, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var3.A + (var3.y - var3.A) * var1, 0.0F, 1.0F, 0.0F);
        bbw.b();
        GL11.glPopMatrix();
        boy var5 = var3;
        float var6 = var5.bL + (var5.h - var5.bL) * var1;
        float var7 = var5.i + (var5.g - var5.i) * var1;
        GL11.glRotatef((var3.z - var6) * 0.1F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef((var3.y - var7) * 0.1F, 0.0F, 1.0F, 0.0F);
        ado var8 = this.e;
        if (var8 != null && var8.b() instanceof aeu) {
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
        }

        int var9 = this.d.f.b(new cw(var3), 0);
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        cbj.a(cbj.c, var10 / 1.0F, var11 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (var8 != null) {
            int var12 = var8.b().a(var8, 0);
            float var13 = (var12 >> 16 & 0xFF) / 255.0F;
            float var14 = (var12 >> 8 & 0xFF) / 255.0F;
            float var15 = (var12 & 0xFF) / 255.0F;
            GL11.glColor4f(var13, var14, var15, 1.0F);
        } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var8 != null && var8.b() == adp.aY) {
            GL11.glPushMatrix();
            float var24 = 0.8F;
            float var30 = var3.j(var1);
            float var38 = py.a(var30 * (float) Math.PI);
            float var46 = py.a(py.c(var30) * (float) Math.PI);
            GL11.glTranslatef(-var46 * 0.4F, py.a(py.c(var30) * (float) Math.PI * 2.0F) * 0.2F, -var38 * 0.2F);
            var30 = 1.0F - var4 / 45.0F + 0.1F;
            if (var30 < 0.0F) {
                var30 = 0.0F;
            }

            if (var30 > 1.0F) {
                var30 = 1.0F;
            }

            var30 = -py.b(var30 * (float) Math.PI) * 0.5F + 0.5F;
            GL11.glTranslatef(0.0F, 0.0F * var24 - (1.0F - var2) * 1.2F - var30 * 0.5F + 0.04F, -0.9F * var24);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var30 * -85.0F, 0.0F, 0.0F, 1.0F);
            GL11.glEnable(32826);
            this.d.P().a(var3.f());

            for (int var39 = 0; var39 < 2; var39++) {
                int var47 = var39 * 2 - 1;
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.0F, -0.6F, 1.1F * var47);
                GL11.glRotatef(-45 * var47, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-65 * var47, 0.0F, 1.0F, 0.0F);
                btf var54 = bte.a.a(this.d.h);
                buh var59 = (buh)var54;
                float var63 = 1.0F;
                GL11.glScalef(var63, var63, var63);
                var59.a(this.d.h);
                GL11.glPopMatrix();
            }

            var38 = var3.j(var1);
            var46 = py.a(var38 * var38 * (float) Math.PI);
            float var55 = py.a(py.c(var38) * (float) Math.PI);
            GL11.glRotatef(-var46 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var55 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var55 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var60 = 0.38F;
            GL11.glScalef(var60, var60, var60);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
            float var64 = 0.015625F;
            GL11.glScalef(var64, var64, var64);
            this.d.P().a(b);
            bpw var67 = bpw.a;
            GL11.glNormal3f(0.0F, 0.0F, -1.0F);
            var67.b();
            byte var69 = 7;
            var67.a(0 - var69, 128 + var69, 0.0, 0.0, 1.0);
            var67.a(128 + var69, 128 + var69, 0.0, 1.0, 1.0);
            var67.a(128 + var69, 0 - var69, 0.0, 1.0, 0.0);
            var67.a(0 - var69, 0 - var69, 0.0, 0.0, 0.0);
            var67.a();
            azr var21 = adp.aY.a(var8, this.d.f);
            if (var21 != null) {
                this.d.p.i().a(var21, false);
            }

            GL11.glPopMatrix();
        } else if (var8 != null) {
            GL11.glPushMatrix();
            float var22 = 0.8F;
            if (var3.by() > 0) {
                aes var26 = var8.o();
                if (var26 == aes.b || var26 == aes.c) {
                    float var34 = var3.by() - var1 + 1.0F;
                    float var42 = 1.0F - var34 / var8.n();
                    float var16 = 1.0F - var42;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    var16 = var16 * var16 * var16;
                    float var17 = 1.0F - var16;
                    GL11.glTranslatef(0.0F, py.e(py.b(var34 / 4.0F * (float) Math.PI) * 0.1F) * (var42 > 0.2 ? 1 : 0), 0.0F);
                    GL11.glTranslatef(var17 * 0.6F, -var17 * 0.5F, 0.0F);
                    GL11.glRotatef(var17 * 90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(var17 * 10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(var17 * 30.0F, 0.0F, 0.0F, 1.0F);
                }
            } else {
                float var25 = var3.j(var1);
                float var33 = py.a(var25 * (float) Math.PI);
                float var41 = py.a(py.c(var25) * (float) Math.PI);
                GL11.glTranslatef(-var41 * 0.4F, py.a(py.c(var25) * (float) Math.PI * 2.0F) * 0.2F, -var33 * 0.2F);
            }

            GL11.glTranslatef(0.7F * var22, -0.65F * var22 - (1.0F - var2) * 0.6F, -0.9F * var22);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            float var27 = var3.j(var1);
            float var35 = py.a(var27 * var27 * (float) Math.PI);
            float var43 = py.a(py.c(var27) * (float) Math.PI);
            GL11.glRotatef(-var35 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var43 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var43 * 80.0F, 1.0F, 0.0F, 0.0F);
            float var52 = 0.4F;
            GL11.glScalef(var52, var52, var52);
            if (var3.by() > 0) {
                aes var56 = var8.o();
                if (var56 == aes.d) {
                    GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
                    GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
                } else if (var56 == aes.e) {
                    GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
                    float var18 = var8.n() - (var3.by() - var1 + 1.0F);
                    float var19 = var18 / 20.0F;
                    var19 = (var19 * var19 + var19 * 2.0F) / 3.0F;
                    if (var19 > 1.0F) {
                        var19 = 1.0F;
                    }

                    if (var19 > 0.1F) {
                        GL11.glTranslatef(0.0F, py.a((var18 - 0.1F) * 1.3F) * 0.01F * (var19 - 0.1F), 0.0F);
                    }

                    GL11.glTranslatef(0.0F, 0.0F, var19 * 0.1F);
                    GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                    float var20 = 1.0F + var19 * 0.2F;
                    GL11.glScalef(1.0F, 1.0F, var20);
                    GL11.glTranslatef(0.0F, -0.5F, 0.0F);
                    GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
                }
            }

            if (var8.b().g()) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8.b().b()) {
                this.a(var3, var8, 0);
                int var57 = var8.b().a(var8, 1);
                float var61 = (var57 >> 16 & 0xFF) / 255.0F;
                float var66 = (var57 >> 8 & 0xFF) / 255.0F;
                float var68 = (var57 & 0xFF) / 255.0F;
                GL11.glColor4f(1.0F * var61, 1.0F * var66, 1.0F * var68, 1.0F);
                this.a(var3, var8, 1);
            } else {
                this.a(var3, var8, 0);
            }

            GL11.glPopMatrix();
        } else if (!var3.aq()) {
            GL11.glPushMatrix();
            float var23 = 0.8F;
            float var28 = var3.j(var1);
            float var36 = py.a(var28 * (float) Math.PI);
            float var44 = py.a(py.c(var28) * (float) Math.PI);
            GL11.glTranslatef(-var44 * 0.3F, py.a(py.c(var28) * (float) Math.PI * 2.0F) * 0.4F, -var36 * 0.4F);
            GL11.glTranslatef(0.8F * var23, -0.75F * var23 - (1.0F - var2) * 0.6F, -0.9F * var23);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            var28 = var3.j(var1);
            var36 = py.a(var28 * var28 * (float) Math.PI);
            var44 = py.a(py.c(var28) * (float) Math.PI);
            GL11.glRotatef(var44 * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var36 * 20.0F, 0.0F, 0.0F, 1.0F);
            this.d.P().a(var3.f());
            GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
            GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glTranslatef(5.6F, 0.0F, 0.0F);
            btf var53 = bte.a.a(this.d.h);
            buh var58 = (buh)var53;
            float var62 = 1.0F;
            GL11.glScalef(var62, var62, var62);
            var58.a(this.d.h);
            GL11.glPopMatrix();
        }

        if (var8 != null && var8.b() instanceof aeu) {
            GL11.glDisable(3042);
        }

        GL11.glDisable(32826);
        bbw.a();
    }

    public void b(float var1) {
        GL11.glDisable(3008);
        if (this.d.h.am()) {
            this.d(var1);
        }

        if (this.d.h.ab()) {
            cw var2 = new cw(this.d.h);
            aju var3 = this.d.f.c(var2);
            if (!var3.r()) {
                for (int var4 = 0; var4 < 8; var4++) {
                    boy var5 = this.d.h;
                    double var6 = var5.s + ((var4 >> 0) % 2 - 0.5F) * var5.M * 0.9F;
                    double var8 = var5.t + ((var4 >> 1) % 2 - 0.5F) * var5.N * 0.2F;
                    double var10 = var5.u + ((var4 >> 2) % 2 - 0.5F) * var5.M * 0.9F;
                    aju var12 = this.d.f.c(new cw(var6, var8, var10));
                    if (var12.r()) {
                        var3 = var12;
                        break;
                    }
                }
            }

            if (var3.o() != ayc.a) {
                this.a(var1, var3.c(de.c));
            }
        }

        if (this.d.h.a(ayc.h)) {
            this.c(var1);
        }

        GL11.glEnable(3008);
    }

    private void a(float var1, qu var2) {
        this.d.P().a(bvr.b);
        bpw var3 = bpw.a;
        float var4 = 0.1F;
        GL11.glColor4f(var4, var4, var4, 0.5F);
        GL11.glPushMatrix();
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = var2.c();
        float var11 = var2.d();
        float var12 = var2.e();
        float var13 = var2.f();
        var3.b();
        var3.a(var5, var7, var9, var11, var13);
        var3.a(var6, var7, var9, var10, var13);
        var3.a(var6, var8, var9, var10, var12);
        var3.a(var5, var8, var9, var11, var12);
        var3.a();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void c(float var1) {
        this.d.P().a(c);
        bpw var2 = bpw.a;
        float var3 = this.d.h.c(var1);
        GL11.glColor4f(var3, var3, var3, 0.5F);
        GL11.glEnable(3042);
        cbj.c(770, 771, 1, 0);
        GL11.glPushMatrix();
        float var4 = 4.0F;
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = -this.d.h.y / 64.0F;
        float var11 = this.d.h.z / 64.0F;
        var2.b();
        var2.a(var5, var7, var9, var4 + var10, var4 + var11);
        var2.a(var6, var7, var9, 0.0F + var10, var4 + var11);
        var2.a(var6, var8, var9, 0.0F + var10, 0.0F + var11);
        var2.a(var5, var8, var9, var4 + var10, 0.0F + var11);
        var2.a();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    private void d(float var1) {
        bpw var2 = bpw.a;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.9F);
        GL11.glEnable(3042);
        cbj.c(770, 771, 1, 0);
        float var3 = 1.0F;

        for (int var4 = 0; var4 < 2; var4++) {
            GL11.glPushMatrix();
            qu var5 = ajz.ab.c(1);
            this.d.P().a(bvr.b);
            float var6 = var5.c();
            float var7 = var5.d();
            float var8 = var5.e();
            float var9 = var5.f();
            float var10 = (0.0F - var3) / 2.0F;
            float var11 = var10 + var3;
            float var12 = 0.0F - var3 / 2.0F;
            float var13 = var12 + var3;
            float var14 = -0.5F;
            GL11.glTranslatef(-(var4 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GL11.glRotatef((var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var2.b();
            var2.a(var10, var12, var14, var7, var9);
            var2.a(var11, var12, var14, var6, var9);
            var2.a(var11, var13, var14, var6, var8);
            var2.a(var10, var13, var14, var7, var8);
            var2.a();
            GL11.glPopMatrix();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
    }

    public void a() {
        this.g = this.f;
        boy var1 = this.d.h;
        ado var2 = var1.bm.j();
        boolean var3 = this.h == var1.bm.c && var2 == this.e;
        if (this.e == null && var2 == null) {
            var3 = true;
        }

        if (var2 != null && this.e != null && var2 != this.e && var2.b() == this.e.b() && var2.k() == this.e.k()) {
            this.e = var2;
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 1.0F : 0.0F;
        float var6 = var5 - this.f;
        if (var6 < -var4) {
            var6 = -var4;
        }

        if (var6 > var4) {
            var6 = var4;
        }

        this.f += var6;
        if (this.f < 0.1F) {
            this.e = var2;
            this.h = var1.bm.c;
        }
    }

    public void b() {
        this.f = 0.0F;
    }

    public void c() {
        this.f = 0.0F;
    }
}

