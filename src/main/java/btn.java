import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btn extends bub {
    protected bld a;
    protected float e;
    protected bld f = new bld(1.0F);
    protected bld g = new bld(0.5F);
    private static final Map j = Maps.newHashMap();
    private static final String[] k = new String[]{"leather", "chainmail", "iron", "diamond", "gold"};

    public btn(bld var1, float var2) {
        this(var1, var2, 1.0F);
    }

    public btn(bld var1, float var2, float var3) {
        super(var1, var2);
        this.a = var1;
        this.e = var3;
    }

    public static bwp a(abm var0, int var1) {
        return a(var0, var1, null);
    }

    public static bwp a(abm var0, int var1, String var2) {
        String var3 = String.format("textures/models/armor/%s_layer_%d%s.png", k[var0.d], var1 == 2 ? 2 : 1, var2 == null ? "" : String.format("_%s", var2));
        bwp var4 = (bwp)j.get(var3);
        if (var4 == null) {
            var4 = new bwp(var3);
            j.put(var3, var4);
        }

        return var4;
    }

    protected int a(ss var1, int var2, float var3) {
        ado var4 = var1.q(3 - var2);
        if (var4 == null) {
            return 0;
        } else {
            adm var5 = var4.b();
            if (!(var5 instanceof abm)) {
                return 0;
            } else {
                abm var6 = (abm)var5;
                this.a(a(var6, var2));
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

    protected void b(ss var1, int var2, float var3) {
        ado var4 = var1.q(3 - var2);
        if (var4 != null) {
            adm var5 = var4.b();
            if (var5 instanceof abm) {
                this.a(a((abm)var5, var2, "overlay"));
                float var6 = 1.0F;
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void a(ss var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        ado var10 = var1.bh();
        this.a(var1, var10);
        double var11 = var4 - var1.L;
        if (var1.ao()) {
            var11 -= 0.125;
        }

        super.a(var1, var2, var11, var6, var8, var9);
        this.f.m = this.g.m = this.a.m = false;
        this.f.l = this.g.l = this.a.l = false;
        this.f.k = this.g.k = this.a.k = 0;
    }

    protected bwp a(ss var1) {
        return null;
    }

    protected void a(ss var1, ado var2) {
        this.f.k = this.g.k = this.a.k = var2 != null ? 1 : 0;
        this.f.l = this.g.l = this.a.l = var1.ao();
    }

    protected void a(ss var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.c(var1, var2);
        ado var3 = var1.bh();
        ado var4 = var1.q(3);
        if (var4 != null) {
            GL11.glPushMatrix();
            this.a.c.c(0.0625F);
            adm var5 = var4.b();
            if (var5 instanceof abs) {
                if (bqe.a(aju.a(var5).b())) {
                    float var6 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var6, -var6, -var6);
                }

                this.b.f.a(var1, var4, 0);
            } else if (var5 == adp.bL) {
                float var12 = 1.0625F;
                GL11.glScalef(var12, -var12, -var12);
                String var7 = "";
                if (var4.p() && var4.q().b("SkullOwner", 8)) {
                    var7 = var4.q().j("SkullOwner");
                }

                float var8 = -0.5F;
                float var9 = -0.5F;
                bsi.b.a(var8, 0.0F, var9, de.b, 180.0F, var4.k(), var7);
            }

            GL11.glPopMatrix();
        }

        if (var3 != null && var3.b() != null) {
            adm var11 = var3.b();
            GL11.glPushMatrix();
            if (this.h.q) {
                float var13 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var13, var13, var13);
            }

            this.a.f.c(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var11 instanceof abs && bqe.a(aju.a(var11).b())) {
                float var17 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var17 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var17, -var17, var17);
            } else if (var11 == adp.f) {
                float var14 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var14, -var14, var14);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var11.f()) {
                float var15 = 0.625F;
                if (var11.g()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.d();
                GL11.glScalef(var15, -var15, var15);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var16 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var16, var16, var16);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var3.b().b()) {
                for (int var20 = 0; var20 <= 1; var20++) {
                    int var22 = var3.b().a(var3, var20);
                    float var24 = (var22 >> 16 & 0xFF) / 255.0F;
                    float var26 = (var22 >> 8 & 0xFF) / 255.0F;
                    float var10 = (var22 & 0xFF) / 255.0F;
                    GL11.glColor4f(var24, var26, var10, 1.0F);
                    this.b.f.a(var1, var3, var20);
                }
            } else {
                int var19 = var3.b().a(var3, 0);
                float var21 = (var19 >> 16 & 0xFF) / 255.0F;
                float var23 = (var19 >> 8 & 0xFF) / 255.0F;
                float var25 = (var19 & 0xFF) / 255.0F;
                GL11.glColor4f(var21, var23, var25, 1.0F);
                this.b.f.a(var1, var3, 0);
            }

            GL11.glPopMatrix();
        }
    }

    protected void d() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }
}

