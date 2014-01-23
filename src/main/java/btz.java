import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btz extends btf {
    private static final bwp e = new bwp("textures/entity/minecart.png");
    protected bli a = new blh();

    public btz() {
        this.c = 0.5F;
    }

    public void a(xk var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        this.b(var1);
        long var10 = var1.A() * 493286711L;
        var10 = var10 * var10 * 4392167121L + var10 * 98761L;
        float var12 = (((float)(var10 >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var13 = (((float)(var10 >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var14 = (((float)(var10 >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        GL11.glTranslatef(var12, var13, var14);
        double var15 = var1.S + (var1.s - var1.S) * var9;
        double var17 = var1.T + (var1.t - var1.T) * var9;
        double var19 = var1.U + (var1.u - var1.U) * var9;
        double var21 = 0.3F;
        bbg var23 = var1.a(var15, var17, var19);
        float var24 = var1.B + (var1.z - var1.B) * var9;
        if (var23 != null) {
            bbg var25 = var1.a(var15, var17, var19, var21);
            bbg var26 = var1.a(var15, var17, var19, -var21);
            if (var25 == null) {
                var25 = var23;
            }

            if (var26 == null) {
                var26 = var23;
            }

            var2 += var23.a - var15;
            var4 += (var25.b + var26.b) / 2.0 - var17;
            var6 += var23.c - var19;
            bbg var27 = var26.b(-var25.a, -var25.b, -var25.c);
            if (var27.b() != 0.0) {
                var27 = var27.a();
                var8 = (float)(Math.atan2(var27.c, var27.a) * 180.0 / Math.PI);
                var24 = (float)(Math.atan(var27.b) * 73.0);
            }
        }

        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-var24, 0.0F, 0.0F, 1.0F);
        float var32 = var1.p() - var9;
        float var33 = var1.o() - var9;
        if (var33 < 0.0F) {
            var33 = 0.0F;
        }

        if (var32 > 0.0F) {
            GL11.glRotatef(py.a(var32) * var32 * var33 / 10.0F * var1.q(), 1.0F, 0.0F, 0.0F);
        }

        int var35 = var1.w();
        aju var28 = var1.s();
        int var29 = var1.u();
        if (var28.b() != -1) {
            GL11.glPushMatrix();
            this.a(bvr.b);
            float var30 = 0.75F;
            GL11.glScalef(var30, var30, var30);
            GL11.glTranslatef(0.0F, var35 / 16.0F, 0.0F);
            this.a(var1, var9, var28, var29);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.b(var1);
        }

        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        this.a.a(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    protected bwp a(xk var1) {
        return e;
    }

    protected void a(xk var1, float var2, aju var3, int var4) {
        float var5 = var1.c(var2);
        GL11.glPushMatrix();
        bqe.a.a(var3, var4, var5);
        GL11.glPopMatrix();
    }
}

