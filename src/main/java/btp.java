import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btp extends btf {
    private static final bwp g = new bwp("textures/misc/enchanted_item_glint.png");
    private Random h = new Random();
    public boolean a = true;
    public float e;
    public static boolean f;

    public btp() {
        this.c = 0.15F;
        this.d = 0.75F;
    }

    public void a(xj var1, double var2, double var4, double var6, float var8, float var9) {
        ado var10 = var1.f();
        if (var10.b() != null) {
            this.b(var1);
            bwa.a(false, false, 1.0F);
            this.h.setSeed(187L);
            GL11.glPushMatrix();
            float var11 = py.a((var1.a + var9) / 10.0F + var1.b) * 0.1F + 0.1F;
            float var12 = ((var1.a + var9) / 20.0F + var1.b) * (180.0F / (float)Math.PI);
            byte var13 = 1;
            if (var1.f().b > 1) {
                var13 = 2;
            }

            if (var1.f().b > 5) {
                var13 = 3;
            }

            if (var1.f().b > 20) {
                var13 = 4;
            }

            if (var1.f().b > 40) {
                var13 = 5;
            }

            if (!f) {
                GL11.glTranslatef((float)var2, (float)var4 + var11, (float)var6);
            }

            GL11.glEnable(32826);
            if (var10.d() == 0 && var10.b() instanceof abs && bqe.a(aju.a(var10.b()).b())) {
                aju var22 = aju.a(var10.b());
                GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
                float var24 = 0.25F;
                int var26 = var22.b();
                if (var26 == 1 || var26 == 19 || var26 == 12 || var26 == 2) {
                    var24 = 0.5F;
                }

                if (var22.i() == ahf.d) {
                    GL11.glAlphaFunc(516, 0.1F);
                    GL11.glEnable(3042);
                    cbj.c(770, 771, 1, 0);
                }

                GL11.glScalef(var24, var24, var24);

                for (int var28 = 0; var28 < var13; var28++) {
                    GL11.glPushMatrix();
                    if (var28 > 0) {
                        float var30 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var31 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        float var20 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.2F / var24;
                        GL11.glTranslatef(var30, var31, var20);
                    }

                    bqe.a.a(var22, var10.k(), 1.0F);
                    GL11.glPopMatrix();
                }

                if (var22.i() == ahf.d) {
                    GL11.glDisable(3042);
                }
            } else if (var10.d() == 1 && var10.b().b()) {
                GL11.glScalef(0.5F, 0.5F, 0.5F);
                if (f) {
                    GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
                }

                for (int var21 = 0; var21 <= 1; var21++) {
                    this.h.setSeed(187L);
                    qu var23 = var10.b().a(var10.k(), var21);
                    if (this.a) {
                        int var25 = var10.b().a(var10, var21);
                        float var27 = (var25 >> 16 & 0xFF) / 255.0F;
                        float var29 = (var25 >> 8 & 0xFF) / 255.0F;
                        float var19 = (var25 & 0xFF) / 255.0F;
                        GL11.glColor4f(var27, var29, var19, 1.0F);
                        this.a(var1, var23, var13, var9, var27, var29, var19);
                    } else {
                        this.a(var1, var23, var13, var9, 1.0F, 1.0F, 1.0F);
                    }
                }
            } else {
                if (var10 != null && var10.b() instanceof aeu) {
                    GL11.glAlphaFunc(516, 0.1F);
                    GL11.glEnable(3042);
                    cbj.c(770, 771, 1, 0);
                }

                GL11.glScalef(0.5F, 0.5F, 0.5F);
                if (f) {
                    GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
                }

                qu var14 = var10.c();
                if (this.a) {
                    int var15 = var10.b().a(var10, 0);
                    float var16 = (var15 >> 16 & 0xFF) / 255.0F;
                    float var17 = (var15 >> 8 & 0xFF) / 255.0F;
                    float var18 = (var15 & 0xFF) / 255.0F;
                    this.a(var1, var14, var13, var9, var16, var17, var18);
                } else {
                    this.a(var1, var14, var13, var9, 1.0F, 1.0F, 1.0F);
                }

                if (var10 != null && var10.b() instanceof aeu) {
                    GL11.glDisable(3042);
                }
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
            this.b(var1);
            bwa.b();
        }
    }

    protected bwp a(xj var1) {
        return this.b.e.a(var1.f().d());
    }

    private void a(xj var1, qu var2, int var3, float var4, float var5, float var6, float var7) {
        bpw var8 = bpw.a;
        if (var2 == null) {
            bvx var9 = bby.B().P();
            bwp var10 = var9.a(var1.f().d());
            var2 = ((bvr)var9.b(var10)).b("missingno");
        }

        float var25 = var2.c();
        float var26 = var2.d();
        float var11 = var2.e();
        float var12 = var2.f();
        float var13 = 1.0F;
        float var14 = 0.5F;
        float var15 = 0.25F;
        if (this.b.l.i) {
            GL11.glPushMatrix();
            float var16 = 0.0625F;
            float var17 = 0.021875F;
            ado var18 = var1.f();
            int var19 = var18.b;
            byte var24;
            if (var19 < 2) {
                var24 = 1;
            } else if (var19 < 16) {
                var24 = 2;
            } else if (var19 < 32) {
                var24 = 3;
            } else {
                var24 = 4;
            }

            if (f) {
                GL11.glTranslatef(0.0F, 0.0F, 0.0F);
            } else {
                GL11.glTranslatef(-var14, -var15, -((var16 + var17) * var24 / 2.0F));
            }

            for (int var20 = 0; var20 < var24; var20++) {
                GL11.glTranslatef(0.0F, 0.0F, var16 + var17);
                if (var18.d() == 0) {
                    this.a(bvr.b);
                } else {
                    this.a(bvr.c);
                }

                GL11.glColor4f(var5, var6, var7, 1.0F);
                bpn.a(var8, var26, var11, var25, var12, var2.a(), var2.b(), var16);
                if (var18.v()) {
                    GL11.glDepthFunc(514);
                    GL11.glDisable(2896);
                    this.b.e.a(g);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(768, 1);
                    float var21 = 0.76F;
                    GL11.glColor4f(0.5F * var21, 0.25F * var21, 0.8F * var21, 1.0F);
                    GL11.glMatrixMode(5890);
                    GL11.glPushMatrix();
                    float var22 = 0.125F;
                    GL11.glScalef(var22, var22, var22);
                    float var23 = (float)(bby.K() % 3000L) / 3000.0F * 8.0F;
                    GL11.glTranslatef(var23, 0.0F, 0.0F);
                    GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
                    bpn.a(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
                    GL11.glPopMatrix();
                    GL11.glPushMatrix();
                    GL11.glScalef(var22, var22, var22);
                    var23 = (float)(bby.K() % 4873L) / 4873.0F * 8.0F;
                    GL11.glTranslatef(-var23, 0.0F, 0.0F);
                    GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
                    bpn.a(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
                    GL11.glPopMatrix();
                    GL11.glMatrixMode(5888);
                    GL11.glDisable(3042);
                    GL11.glEnable(2896);
                    GL11.glDepthFunc(515);
                }
            }

            GL11.glPopMatrix();
        } else {
            for (int var27 = 0; var27 < var3; var27++) {
                GL11.glPushMatrix();
                if (var27 > 0) {
                    float var28 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var29 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    float var30 = (this.h.nextFloat() * 2.0F - 1.0F) * 0.3F;
                    GL11.glTranslatef(var28, var29, var30);
                }

                if (f) {
                    var14 = 0.0F;
                    var15 = 0.0F;
                    GL11.glTranslatef(0.0F, 0.0F, 0.01F);
                }

                GL11.glColor4f(var5, var6, var7, 1.0F);
                var8.b();
                var8.c(0.0F, 1.0F, 0.0F);
                var8.a(0.0F - var14, 0.0F - var15, 0.0, var25, var12);
                var8.a(var13 - var14, 0.0F - var15, 0.0, var26, var12);
                var8.a(var13 - var14, 1.0F - var15, 0.0, var26, var11);
                var8.a(0.0F - var14, 1.0F - var15, 0.0, var25, var11);
                var8.a();
                GL11.glPopMatrix();
            }
        }
    }

    public void a(bdc var1, bvx var2, ado var3, int var4, int var5) {
        int var6 = var3.k();
        qu var7 = var3.c();
        if (var3.d() == 0 && bqe.a(aju.a(var3.b()).b())) {
            var2.a(bvr.b);
            aju var16 = aju.a(var3.b());
            GL11.glEnable(3008);
            if (var16.i() == ahf.d) {
                GL11.glAlphaFunc(516, 0.1F);
                GL11.glEnable(3042);
                cbj.c(770, 771, 1, 0);
            } else {
                GL11.glAlphaFunc(516, 0.5F);
                GL11.glDisable(3042);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(var4 - 2, var5 + 3, -3.0F + this.e);
            GL11.glScalef(10.0F, 10.0F, 10.0F);
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, -1.0F);
            GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            int var18 = var3.b().a(var3, 0);
            float var20 = (var18 >> 16 & 0xFF) / 255.0F;
            float var22 = (var18 >> 8 & 0xFF) / 255.0F;
            float var24 = (var18 & 0xFF) / 255.0F;
            if (this.a) {
                GL11.glColor4f(var20, var22, var24, 1.0F);
            }

            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            bqf var25 = bqe.a.a(var16);
            var25.g = this.a;
            var25.a(var16, var6, 1.0F);
            var25.g = true;
            if (var16.i() != ahf.d) {
                GL11.glAlphaFunc(516, 0.1F);
            }

            GL11.glPopMatrix();
        } else if (var3.b().b()) {
            GL11.glDisable(2896);
            GL11.glEnable(3008);
            var2.a(bvr.c);
            GL11.glDisable(3008);
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            cbj.c(0, 0, 0, 0);
            GL11.glColorMask(false, false, false, true);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            bpw var8 = bpw.a;
            var8.b();
            var8.c(-1);
            var8.a(var4 - 2, var5 + 18, this.e);
            var8.a(var4 + 18, var5 + 18, this.e);
            var8.a(var4 + 18, var5 - 2, this.e);
            var8.a(var4 - 2, var5 - 2, this.e);
            var8.a();
            GL11.glColorMask(true, true, true, true);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            cbj.c(770, 771, 1, 0);

            for (int var9 = 0; var9 <= 1; var9++) {
                qu var10 = var3.b().a(var6, var9);
                int var11 = var3.b().a(var3, var9);
                float var12 = (var11 >> 16 & 0xFF) / 255.0F;
                float var13 = (var11 >> 8 & 0xFF) / 255.0F;
                float var14 = (var11 & 0xFF) / 255.0F;
                if (this.a) {
                    GL11.glColor4f(var12, var13, var14, 1.0F);
                }

                this.a(var4, var5, var10, 16, 16);
            }

            GL11.glEnable(2896);
        } else {
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            cbj.c(770, 771, 1, 0);
            bwp var15 = var2.a(var3.d());
            var2.a(var15);
            if (var7 == null) {
                var7 = ((bvr)bby.B().P().b(var15)).b("missingno");
            }

            int var17 = var3.b().a(var3, 0);
            float var19 = (var17 >> 16 & 0xFF) / 255.0F;
            float var21 = (var17 >> 8 & 0xFF) / 255.0F;
            float var23 = (var17 & 0xFF) / 255.0F;
            if (this.a) {
                GL11.glColor4f(var19, var21, var23, 1.0F);
            }

            this.a(var4, var5, var7, 16, 16);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
        }

        GL11.glEnable(2884);
    }

    public void b(bdc var1, bvx var2, ado var3, int var4, int var5) {
        if (var3 != null) {
            this.e += 50.0F;

            try {
                this.a(var1, var2, var3, var4, var5);
            } catch (Throwable var9) {
                b var7 = b.a(var9, "Rendering item");
                j var8 = var7.a("Item being rendered");
                var8.a("Item Type", new btq(this, var3));
                var8.a("Item Aux", new btr(this, var3));
                var8.a("Item NBT", new bts(this, var3));
                var8.a("Item Foil", new btt(this, var3));
                throw new q(var7);
            }

            if (var3.v()) {
                GL11.glDepthFunc(514);
                GL11.glDisable(2896);
                GL11.glDepthMask(false);
                var2.a(g);
                GL11.glEnable(3008);
                GL11.glEnable(3042);
                GL11.glColor4f(0.5F, 0.25F, 0.8F, 1.0F);
                this.a(var4 * 431278612 + var5 * 32178161, var4 - 2, var5 - 2, 20, 20);
                cbj.c(770, 771, 1, 0);
                GL11.glDepthMask(true);
                GL11.glEnable(2896);
                GL11.glDepthFunc(515);
            }

            this.e -= 50.0F;
        }
    }

    private void a(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            cbj.c(772, 1, 0, 0);
            float var7 = 0.00390625F;
            float var8 = 0.00390625F;
            float var9 = (float)(bby.K() % (3000 + var6 * 1873)) / (3000.0F + var6 * 1873) * 256.0F;
            float var10 = 0.0F;
            bpw var11 = bpw.a;
            float var12 = 4.0F;
            if (var6 == 1) {
                var12 = -1.0F;
            }

            var11.b();
            var11.a(var2 + 0, var3 + var5, this.e, (var9 + var5 * var12) * var7, (var10 + var5) * var8);
            var11.a(var2 + var4, var3 + var5, this.e, (var9 + var4 + var5 * var12) * var7, (var10 + var5) * var8);
            var11.a(var2 + var4, var3 + 0, this.e, (var9 + var4) * var7, (var10 + 0.0F) * var8);
            var11.a(var2 + 0, var3 + 0, this.e, (var9 + 0.0F) * var7, (var10 + 0.0F) * var8);
            var11.a();
        }
    }

    public void c(bdc var1, bvx var2, ado var3, int var4, int var5) {
        this.a(var1, var2, var3, var4, var5, null);
    }

    public void a(bdc var1, bvx var2, ado var3, int var4, int var5, String var6) {
        if (var3 != null) {
            if (var3.b > 1 || var6 != null) {
                String var7 = var6 == null ? String.valueOf(var3.b) : var6;
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3042);
                var1.a(var7, var4 + 19 - 2 - var1.a(var7), var5 + 6 + 3, 16777215);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
            }

            if (var3.i()) {
                int var12 = (int)Math.round(13.0 - var3.j() * 13.0 / var3.l());
                int var8 = (int)Math.round(255.0 - var3.j() * 255.0 / var3.l());
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glDisable(3553);
                GL11.glDisable(3008);
                GL11.glDisable(3042);
                bpw var9 = bpw.a;
                int var10 = 255 - var8 << 16 | var8 << 8;
                int var11 = (255 - var8) / 4 << 16 | 16128;
                this.a(var9, var4 + 2, var5 + 13, 13, 2, 0);
                this.a(var9, var4 + 2, var5 + 13, 12, 1, var11);
                this.a(var9, var4 + 2, var5 + 13, var12, 1, var10);
                GL11.glEnable(3042);
                GL11.glEnable(3008);
                GL11.glEnable(3553);
                GL11.glEnable(2896);
                GL11.glEnable(2929);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    private void a(bpw var1, int var2, int var3, int var4, int var5, int var6) {
        var1.b();
        var1.c(var6);
        var1.a(var2 + 0, var3 + 0, 0.0);
        var1.a(var2 + 0, var3 + var5, 0.0);
        var1.a(var2 + var4, var3 + var5, 0.0);
        var1.a(var2 + var4, var3 + 0, 0.0);
        var1.a();
    }

    public void a(int var1, int var2, qu var3, int var4, int var5) {
        bpw var6 = bpw.a;
        var6.b();
        var6.a(var1 + 0, var2 + var5, this.e, var3.c(), var3.f());
        var6.a(var1 + var4, var2 + var5, this.e, var3.d(), var3.f());
        var6.a(var1 + var4, var2 + 0, this.e, var3.d(), var3.e());
        var6.a(var1 + 0, var2 + 0, this.e, var3.c(), var3.e());
        var6.a();
    }
}

