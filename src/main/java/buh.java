import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buh extends bty {
    private static final bwp a = new bwp("textures/entity/steve.png");
    private bll e = (bll)this.h;
    private bld f = new bld(1.0F);
    private bld g = new bld(0.5F);

    public buh() {
        super(new bll(0.0F), 0.5F);
    }

    protected int a(bov var1, int var2, float var3) {
        ado var4 = var1.bm.e(3 - var2);
        if (var4 == null) {
            return 0;
        } else {
            adm var5 = var4.b();
            if (!(var5 instanceof abm)) {
                return 0;
            } else {
                abm var6 = (abm)var5;
                this.a(btn.a(var6, var2));
                bld var7 = var2 == 2 ? this.g : this.f;
                var7.c.j = var2 == 0;
                var7.d.j = var2 == 0;
                var7.e.j = var2 == 1 || var2 == 2;
                var7.f.j = var2 == 1;
                var7.g.j = var2 == 1;
                var7.h.j = var2 == 2 || var2 == 3;
                var7.i.j = var2 == 2 || var2 == 3;
                this.a(var7);
                var7.n = this.h.n;
                var7.o = this.h.o;
                var7.q = this.h.q;
                if (var6.o_() == abo.a) {
                    int var8 = var6.b(var4);
                    float var9 = (var8 >> 16 & 0xFF) / 255.0F;
                    float var10 = (var8 >> 8 & 0xFF) / 255.0F;
                    float var11 = (var8 & 0xFF) / 255.0F;
                    GL11.glColor3f(var9, var10, var11);
                    return var4.y() ? 31 : 16;
                } else {
                    GL11.glColor3f(1.0F, 1.0F, 1.0F);
                    return var4.y() ? 15 : 1;
                }
            }
        }
    }

    protected void b(bov var1, int var2, float var3) {
        ado var4 = var1.bm.e(3 - var2);
        if (var4 != null) {
            adm var5 = var4.b();
            if (var5 instanceof abm) {
                this.a(btn.a((abm)var5, var2, "overlay"));
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }
        }
    }

    public void a(bov var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        ado var10 = var1.bm.j();
        this.f.k = this.g.k = this.e.k = var10 != null ? 1 : 0;
        if (var10 != null && var1.by() > 0) {
            aes var11 = var10.o();
            if (var11 == aes.d) {
                this.f.k = this.g.k = this.e.k = 3;
            } else if (var11 == aes.e) {
                this.f.m = this.g.m = this.e.m = true;
            }
        }

        this.f.l = this.g.l = this.e.l = var1.ao();
        double var13 = var4 - var1.L;
        if (var1.ao() && !(var1 instanceof boy)) {
            var13 -= 0.125;
        }

        super.a(var1, var2, var13, var6, var8, var9);
        this.f.m = this.g.m = this.e.m = false;
        this.f.l = this.g.l = this.e.l = false;
        this.f.k = this.g.k = this.e.k = 0;
    }

    protected bwp a(bov var1) {
        return var1.f();
    }

    protected void a(bov var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.c(var1, var2);
        super.e(var1, var2);
        ado var3 = var1.bm.e(3);
        if (var3 != null) {
            GL11.glPushMatrix();
            this.e.c.c(0.0625F);
            if (var3.b() instanceof abs) {
                if (bqe.a(aju.a(var3.b()).b())) {
                    float var4 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var4, -var4, -var4);
                }

                this.b.f.a(var1, var3, 0);
            } else if (var3.b() == adp.bL) {
                float var19 = 1.0625F;
                GL11.glScalef(var19, -var19, -var19);
                String var5 = "";
                if (var3.p() && var3.q().b("SkullOwner", 8)) {
                    var5 = var3.q().j("SkullOwner");
                }

                float var6 = -0.5F;
                float var7 = -0.5F;
                bsi.b.a(var6, 0.0F, var7, de.b, 180.0F, var3.k(), var5);
            }

            GL11.glPopMatrix();
        }

        if (var1.b_().equals("deadmau5") && var1.b()) {
            this.a(var1.f());

            for (int var20 = 0; var20 < 2; var20++) {
                float var23 = var1.A + (var1.y - var1.A) * var2 - (var1.aN + (var1.aM - var1.aN) * var2);
                float var25 = var1.B + (var1.z - var1.B) * var2;
                GL11.glPushMatrix();
                GL11.glRotatef(var23, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var25, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.375F * (var20 * 2 - 1), 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.375F, 0.0F);
                GL11.glRotatef(-var25, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-var23, 0.0F, 1.0F, 0.0F);
                float var34 = 1.3333334F;
                GL11.glScalef(var34, var34, var34);
                this.e.a(0.0625F);
                GL11.glPopMatrix();
            }
        }

        if (var1.a() && !var1.aq() && var1.a(zl.a)) {
            this.a(var1.k());
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var21 = var1.bu + (var1.bx - var1.bu) * var2 - (var1.p + (var1.s - var1.p) * var2);
            double var26 = var1.bv + (var1.by - var1.bv) * var2 - (var1.q + (var1.t - var1.q) * var2);
            double var8 = var1.bw + (var1.bz - var1.bw) * var2 - (var1.r + (var1.u - var1.r) * var2);
            float var10 = var1.aN + (var1.aM - var1.aN) * var2;
            double var11 = py.a(var10 * (float) Math.PI / 180.0F);
            double var13 = -py.b(var10 * (float) Math.PI / 180.0F);
            float var15 = (float)var26 * 10.0F;
            if (var15 < -6.0F) {
                var15 = -6.0F;
            }

            if (var15 > 32.0F) {
                var15 = 32.0F;
            }

            float var16 = (float)(var21 * var11 + var8 * var13) * 100.0F;
            float var17 = (float)(var21 * var13 - var8 * var11) * 100.0F;
            if (var16 < 0.0F) {
                var16 = 0.0F;
            }

            float var18 = var1.br + (var1.bs - var1.br) * var2;
            var15 += py.a((var1.O + (var1.P - var1.O) * var2) * 6.0F) * 32.0F * var18;
            if (var1.ao()) {
                var15 += 25.0F;
            }

            GL11.glRotatef(6.0F + var16 / 2.0F + var15, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var17 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var17 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.e.b(0.0625F);
            GL11.glPopMatrix();
        }

        ado var22 = var1.bm.j();
        if (var22 != null) {
            GL11.glPushMatrix();
            this.e.f.c(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var1.bK != null) {
                var22 = new ado(adp.y);
            }

            aes var24 = null;
            if (var1.by() > 0) {
                var24 = var22.o();
            }

            if (var22.b() instanceof abs && bqe.a(aju.a(var22.b()).b())) {
                float var30 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var30 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var30, -var30, var30);
            } else if (var22.b() == adp.f) {
                float var27 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var27, -var27, var27);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var22.b().f()) {
                float var28 = 0.625F;
                if (var22.b().g()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                if (var1.by() > 0 && var24 == aes.d) {
                    GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                    GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                    GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var28, -var28, var28);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var29 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var29, var29, var29);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var22.b().b()) {
                for (int var33 = 0; var33 <= 1; var33++) {
                    int var36 = var22.b().a(var22, var33);
                    float var38 = (var36 >> 16 & 0xFF) / 255.0F;
                    float var39 = (var36 >> 8 & 0xFF) / 255.0F;
                    float var40 = (var36 & 0xFF) / 255.0F;
                    GL11.glColor4f(var38, var39, var40, 1.0F);
                    this.b.f.a(var1, var22, var33);
                }
            } else {
                int var32 = var22.b().a(var22, 0);
                float var35 = (var32 >> 16 & 0xFF) / 255.0F;
                float var37 = (var32 >> 8 & 0xFF) / 255.0F;
                float var9 = (var32 & 0xFF) / 255.0F;
                GL11.glColor4f(var35, var37, var9, 1.0F);
                this.b.f.a(var1, var22, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void b(bov var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }

    protected void a(bov var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var10 < 100.0) {
            bbm var12 = var1.bW();
            bbh var13 = var12.a(2);
            if (var13 != null) {
                bbj var14 = var12.a(var1.b_(), var13);
                if (var1.bp()) {
                    this.a(var1, var14.c() + " " + var13.d(), var2, var4 - 1.5, var6, 64);
                } else {
                    this.a(var1, var14.c() + " " + var13.d(), var2, var4, var6, 64);
                }

                var4 += this.c().a * 1.15F * var9;
            }
        }

        super.a(var1, var2, var4, var6, var8, var9, var10);
    }

    public void a(zh var1) {
        float var2 = 1.0F;
        GL11.glColor3f(var2, var2, var2);
        this.e.n = 0.0F;
        this.e.a(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, var1);
        this.e.a();
    }

    protected void a(bov var1, double var2, double var4, double var6) {
        if (var1.aa() && var1.bp()) {
            super.a(var1, var2 + var1.bC, var4 + var1.cc, var6 + var1.bD);
        } else {
            super.a(var1, var2, var4, var6);
        }
    }

    protected void a(bov var1, float var2, float var3, float var4) {
        if (var1.aa() && var1.bp()) {
            GL11.glRotatef(var1.bL(), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.a((sr)var1), 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else {
            super.a(var1, var2, var3, var4);
        }
    }
}

