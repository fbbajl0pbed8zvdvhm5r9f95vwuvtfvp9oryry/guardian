import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bto extends btf {
    private static final bwp a = new bwp("textures/map/map_background.png");
    private final bby e = bby.B();
    private qu f;

    @Override
    public void a(qv var1) {
        this.f = var1.a("itemframe_background");
    }

    public void a(sp var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        double var10 = var1.s - var2 - 0.5;
        double var12 = var1.t - var4 - 0.5;
        double var14 = var1.u - var6 - 0.5;
        int var16 = var1.b + var1.a.f();
        int var17 = var1.c;
        int var18 = var1.d + var1.a.h();
        GL11.glTranslated(var16 - var10, var17 - var12, var18 - var14);
        GL11.glRotatef(180.0F + var1.y, 0.0F, 1.0F, 0.0F);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.9375F);
        if (var1.i() != null && var1.i().b() == adp.aY) {
            this.b(var1);
        } else {
            this.c(var1);
        }

        GL11.glPopMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.4375F);
        this.d(var1);
        GL11.glPopMatrix();
        this.a(var1, var2 + var1.a.f() * 0.3F, var4 - 0.25, var6 + var1.a.h() * 0.3F);
    }

    protected bwp a(sp var1) {
        return null;
    }

    private void b(sp var1) {
        GL11.glPushMatrix();
        this.b.e.a(bvr.b);
        aju var2 = ajz.f;
        float var3 = 0.0625F;
        float var4 = 1.0F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        bqf var6 = bqe.a.a(var2);
        var6.b(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        var6.a(this.f);
        var6.a(var2, 0, 1.0F);
        var6.a();
        var6.c();
        GL11.glPopMatrix();
        var6.a(ajz.f.a(de.b, 2));
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        var6.c();
        var6.a();
        GL11.glPopMatrix();
    }

    private void c(sp var1) {
        GL11.glPushMatrix();
        this.b.e.a(bvr.b);
        aju var2 = ajz.f;
        float var3 = 0.0625F;
        float var4 = 0.75F;
        float var5 = var4 / 2.0F;
        GL11.glPushMatrix();
        bqf var6 = bqe.a.a(var2);
        var6.b(0.0, 0.5F - var5 + 0.0625F, 0.5F - var5 + 0.0625F, var3 * 0.5F, 0.5F + var5 - 0.0625F, 0.5F + var5 - 0.0625F);
        var6.a(this.f);
        var6.a(var2, 0, 1.0F);
        var6.a();
        var6.c();
        GL11.glPopMatrix();
        var6.a(ajz.f.a(de.b, 2));
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F - var5, var3 + 1.0E-4F, var3 + 0.5F - var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F + var5 - var3, 0.5F - var5, var3 + 1.0E-4F, 0.5F + var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F - var5, var3, 0.5F + var5, var3 + 0.5F - var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        var6.b(0.0, 0.5F - var5, 0.5F + var5 - var3, var3, 0.5F + var5, 0.5F + var5);
        var6.a(var2, 0, 1.0F);
        GL11.glPopMatrix();
        var6.c();
        var6.a();
        GL11.glPopMatrix();
    }

    private void d(sp var1) {
        ado var2 = var1.i();
        if (var2 != null) {
            xj var3 = new xj(var1.o, 0.0, 0.0, 0.0, var2);
            adm var4 = var3.f().b();
            var3.f().b = 1;
            var3.b = 0.0F;
            GL11.glPushMatrix();
            GL11.glDisable(2896);
            int var5 = var1.j();
            if (var4 == adp.aY) {
                var5 = var5 % 4 * 2;
            }

            GL11.glRotatef(var5 * 45.0F, 0.0F, 0.0F, -1.0F);
            if (var4 == adp.aY) {
                this.b.e.a(a);
                bpw var6 = bpw.a;
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                float var7 = 0.0078125F;
                GL11.glScalef(var7, var7, var7);
                GL11.glTranslatef(-64.0F, -64.0F, 0.0F);
                azr var8 = adp.aY.a(var3.f(), var1.o);
                GL11.glTranslatef(0.0F, 0.0F, -1.0F);
                if (var8 != null) {
                    this.e.p.i().a(var8, true);
                }
            } else {
                if (var4 == adp.aL) {
                    bvx var13 = bby.B().P();
                    var13.a(bvr.c);
                    bvv var15 = ((bvr)var13.b(bvr.c)).b(adp.aL.j(var3.f()).g());
                    if (var15 instanceof bwe) {
                        bwe var16 = (bwe)var15;
                        double var9 = var16.i;
                        double var11 = var16.j;
                        var16.i = 0.0;
                        var16.j = 0.0;
                        var16.a(var1.o, var1.s, var1.u, py.g(180 + var1.a.b() * 90), false, true);
                        var16.i = var9;
                        var16.j = var11;
                    }
                }

                btp.f = true;
                GL11.glScalef(-1.0F, 1.0F, 1.0F);
                bte.a.a(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
                btp.f = false;
                if (var4 == adp.aL) {
                    bvv var14 = ((bvr)bby.B().P().b(bvr.c)).b(adp.aL.j(var3.f()).g());
                    if (var14.k() > 0) {
                        var14.j();
                    }
                }
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected void a(sp var1, double var2, double var4, double var6) {
        if (bby.w() && var1.i() != null && var1.i().u() && this.b.i == var1) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.f(this.b.h);
            float var12 = var1.ao() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.i().s();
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
                    GL11.glBlendFunc(770, 771);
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
                    this.a(var1, var13, var2, var4, var6, 64);
                }
            }
        }
    }
}

