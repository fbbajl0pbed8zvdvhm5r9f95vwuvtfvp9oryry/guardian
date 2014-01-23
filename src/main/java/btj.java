import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btj extends btf {
    private static final bwp a = new bwp("textures/particle/particles.png");

    public void a(xd var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1);
        bpw var10 = bpw.a;
        byte var11 = 1;
        byte var12 = 2;
        float var13 = (var11 * 8 + 0) / 128.0F;
        float var14 = (var11 * 8 + 8) / 128.0F;
        float var15 = (var12 * 8 + 0) / 128.0F;
        float var16 = (var12 * 8 + 8) / 128.0F;
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.5F;
        GL11.glRotatef(180.0F - this.b.j, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.b.k, 1.0F, 0.0F, 0.0F);
        var10.b();
        var10.c(0.0F, 1.0F, 0.0F);
        var10.a(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var10.a(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var10.a(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var10.a(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var10.a();
        GL11.glDisable(32826);
        GL11.glPopMatrix();
        if (var1.b != null) {
            float var20 = var1.b.j(var9);
            float var21 = py.a(py.c(var20) * (float) Math.PI);
            double var22 = -0.5;
            bbg var24 = new bbg(var22, 0.03, 0.8);
            var24 = var24.a(-(var1.b.B + (var1.b.z - var1.b.B) * var9) * (float) Math.PI / 180.0F);
            var24 = var24.b(-(var1.b.A + (var1.b.y - var1.b.A) * var9) * (float) Math.PI / 180.0F);
            var24 = var24.b(var21 * 0.5F);
            var24 = var24.a(-var21 * 0.7F);
            double var25 = var1.b.p + (var1.b.s - var1.b.p) * var9 + var24.a;
            double var27 = var1.b.q + (var1.b.t - var1.b.q) * var9 + var24.b;
            double var29 = var1.b.r + (var1.b.u - var1.b.r) * var9 + var24.c;
            double var31 = var1.b == bby.B().h ? 0.0 : var1.b.h();
            if (this.b.l.aw > 0 || var1.b != bby.B().h) {
                float var33 = (var1.b.aN + (var1.b.aM - var1.b.aN) * var9) * (float) Math.PI / 180.0F;
                double var34 = py.a(var33);
                double var36 = py.b(var33);
                var25 = var1.b.p + (var1.b.s - var1.b.p) * var9 - var36 * 0.35 - var34 * 0.85;
                var27 = var1.b.q + var31 + (var1.b.t - var1.b.q) * var9 - 0.45;
                var29 = var1.b.r + (var1.b.u - var1.b.r) * var9 - var34 * 0.35 + var36 * 0.85;
            }

            double var52 = var1.p + (var1.s - var1.p) * var9;
            double var35 = var1.q + (var1.t - var1.q) * var9 + 0.25;
            double var37 = var1.r + (var1.u - var1.r) * var9;
            double var39 = (float)(var25 - var52);
            double var41 = (float)(var27 - var35);
            double var43 = (float)(var29 - var37);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            var10.a(3);
            var10.c(0);
            byte var45 = 16;

            for (int var46 = 0; var46 <= var45; var46++) {
                float var47 = (float)var46 / var45;
                var10.a(var2 + var39 * var47, var4 + var41 * (var47 * var47 + var47) * 0.5 + 0.25, var6 + var43 * var47);
            }

            var10.a();
            GL11.glEnable(2896);
            GL11.glEnable(3553);
        }
    }

    protected bwp a(xd var1) {
        return a;
    }
}

