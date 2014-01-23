import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bub extends bty {
    public bub(bli var1, float var2) {
        super(var1, var2);
    }

    protected boolean b(ss var1) {
        return super.b(var1) && (var1.bl() || var1.bI() && var1 == this.b.i);
    }

    public void a(ss var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
        this.b(var1, var2, var4, var6, var8, var9);
    }

    private double a(double var1, double var3, double var5) {
        return var1 + (var3 - var1) * var5;
    }

    protected void b(ss var1, double var2, double var4, double var6, float var8, float var9) {
        ru var10 = var1.bP();
        if (var10 != null) {
            var4 -= (1.6 - var1.N) * 0.5;
            bpw var11 = bpw.a;
            double var12 = this.a(var10.A, var10.y, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var14 = this.a(var10.B, var10.z, var9 * 0.5F) * (float) (Math.PI / 180.0);
            double var16 = Math.cos(var12);
            double var18 = Math.sin(var12);
            double var20 = Math.sin(var14);
            if (var10 instanceof so) {
                var16 = 0.0;
                var18 = 0.0;
                var20 = -1.0;
            }

            double var22 = Math.cos(var14);
            double var24 = this.a(var10.p, var10.s, var9) - var16 * 0.7 - var18 * 0.5 * var22;
            double var26 = this.a(var10.q + var10.h() * 0.7, var10.t + var10.h() * 0.7, var9) - var20 * 0.5 - 0.25;
            double var28 = this.a(var10.r, var10.u, var9) - var18 * 0.7 + var16 * 0.5 * var22;
            double var30 = this.a(var1.aN, var1.aM, var9) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            var16 = Math.cos(var30) * var1.M * 0.4;
            var18 = Math.sin(var30) * var1.M * 0.4;
            double var32 = this.a(var1.p, var1.s, var9) + var16;
            double var34 = this.a(var1.q, var1.t, var9);
            double var36 = this.a(var1.r, var1.u, var9) + var18;
            var2 += var16;
            var6 += var18;
            double var38 = (float)(var24 - var32);
            double var40 = (float)(var26 - var34);
            double var42 = (float)(var28 - var36);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2884);
            byte var44 = 24;
            double var45 = 0.025;
            var11.a(5);

            for (int var47 = 0; var47 <= 24; var47++) {
                if (var47 % 2 == 0) {
                    var11.a(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var11.a(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var48 = var47 / 24.0F;
                var11.a(var2 + var38 * var48 + 0.0, var4 + var40 * (var48 * var48 + var48) * 0.5 + ((24.0F - var47) / 18.0F + 0.125F), var6 + var42 * var48);
                var11.a(
                    var2 + var38 * var48 + 0.025,
                    var4 + var40 * (var48 * var48 + var48) * 0.5 + ((24.0F - var47) / 18.0F + 0.125F) + 0.025,
                    var6 + var42 * var48
                );
            }

            var11.a();
            var11.a(5);

            for (int var54 = 0; var54 <= 24; var54++) {
                if (var54 % 2 == 0) {
                    var11.a(0.5F, 0.4F, 0.3F, 1.0F);
                } else {
                    var11.a(0.35F, 0.28F, 0.21000001F, 1.0F);
                }

                float var55 = var54 / 24.0F;
                var11.a(
                    var2 + var38 * var55 + 0.0, var4 + var40 * (var55 * var55 + var55) * 0.5 + ((24.0F - var54) / 18.0F + 0.125F) + 0.025, var6 + var42 * var55
                );
                var11.a(
                    var2 + var38 * var55 + 0.025,
                    var4 + var40 * (var55 * var55 + var55) * 0.5 + ((24.0F - var54) / 18.0F + 0.125F),
                    var6 + var42 * var55 + 0.025
                );
            }

            var11.a();
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glEnable(2884);
        }
    }
}

