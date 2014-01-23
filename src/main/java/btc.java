import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btc extends bub {
    private static final bwp e = new bwp("textures/entity/enderdragon/dragon_exploding.png");
    private static final bwp f = new bwp("textures/entity/endercrystal/endercrystal_beam.png");
    private static final bwp g = new bwp("textures/entity/enderdragon/dragon_eyes.png");
    private static final bwp j = new bwp("textures/entity/enderdragon/dragon.png");
    protected bmh a = (bmh)this.h;

    public btc() {
        super(new bmh(0.0F), 0.5F);
        this.a(this.h);
    }

    protected void a(wz var1, float var2, float var3, float var4) {
        float var5 = (float)var1.b(7, var4)[0];
        float var6 = (float)(var1.b(5, var4)[1] - var1.b(10, var4)[1]);
        GL11.glRotatef(-var5, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.0F, 1.0F);
        if (var1.aA > 0) {
            float var7 = (var1.aA + var4 - 1.0F) / 20.0F * 1.6F;
            var7 = py.c(var7);
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            GL11.glRotatef(var7 * this.a((sr)var1), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void a(wz var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.bB > 0) {
            float var8 = var1.bB / 200.0F;
            GL11.glDepthFunc(515);
            GL11.glEnable(3008);
            GL11.glAlphaFunc(516, var8);
            this.a(e);
            this.h.a(var1, var2, var3, var4, var5, var6, var7);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glDepthFunc(514);
        }

        this.b(var1);
        this.h.a(var1, var2, var3, var4, var5, var6, var7);
        if (var1.ax > 0) {
            GL11.glDepthFunc(514);
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 0.0F, 0.0F, 0.5F);
            this.h.a(var1, var2, var3, var4, var5, var6, var7);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glDepthFunc(515);
        }
    }

    public void a(wz var1, double var2, double var4, double var6, float var8, float var9) {
        bpc.a(var1, false);
        super.a(var1, var2, var4, var6, var8, var9);
        if (var1.bC != null) {
            float var10 = var1.bC.a + var9;
            float var11 = py.a(var10 * 0.2F) / 2.0F + 0.5F;
            var11 = (var11 * var11 + var11) * 0.2F;
            float var12 = (float)(var1.bC.s - var1.s - (var1.p - var1.s) * (1.0F - var9));
            float var13 = (float)(var11 + var1.bC.t - 1.0 - var1.t - (var1.q - var1.t) * (1.0F - var9));
            float var14 = (float)(var1.bC.u - var1.u - (var1.r - var1.u) * (1.0F - var9));
            float var15 = py.c(var12 * var12 + var14 * var14);
            float var16 = py.c(var12 * var12 + var13 * var13 + var14 * var14);
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4 + 2.0F, (float)var6);
            GL11.glRotatef((float)(-Math.atan2(var14, var12)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef((float)(-Math.atan2(var15, var13)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
            bpw var17 = bpw.a;
            bbw.a();
            GL11.glDisable(2884);
            this.a(f);
            GL11.glShadeModel(7425);
            float var18 = 0.0F - (var1.aa + var9) * 0.01F;
            float var19 = py.c(var12 * var12 + var13 * var13 + var14 * var14) / 32.0F - (var1.aa + var9) * 0.01F;
            var17.a(5);
            byte var20 = 8;

            for (int var21 = 0; var21 <= var20; var21++) {
                float var22 = py.a(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
                float var23 = py.b(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
                float var24 = var21 % var20 * 1.0F / var20;
                var17.c(0);
                var17.a(var22 * 0.2F, var23 * 0.2F, 0.0, var24, var19);
                var17.c(16777215);
                var17.a(var22, var23, var16, var24, var18);
            }

            var17.a();
            GL11.glEnable(2884);
            GL11.glShadeModel(7424);
            bbw.b();
            GL11.glPopMatrix();
        }
    }

    protected bwp a(wz var1) {
        return j;
    }

    protected void a(wz var1, float var2) {
        super.c(var1, var2);
        bpw var3 = bpw.a;
        if (var1.bB > 0) {
            bbw.a();
            float var4 = (var1.bB + var2) / 200.0F;
            float var5 = 0.0F;
            if (var4 > 0.8F) {
                var5 = (var4 - 0.8F) / 0.2F;
            }

            Random var6 = new Random(432L);
            GL11.glDisable(3553);
            GL11.glShadeModel(7425);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 1);
            GL11.glDisable(3008);
            GL11.glEnable(2884);
            GL11.glDepthMask(false);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -1.0F, -2.0F);

            for (int var7 = 0; var7 < (var4 + var4 * var4) / 2.0F * 60.0F; var7++) {
                GL11.glRotatef(var6.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F + var4 * 90.0F, 0.0F, 0.0F, 1.0F);
                var3.a(6);
                float var8 = var6.nextFloat() * 20.0F + 5.0F + var5 * 10.0F;
                float var9 = var6.nextFloat() * 2.0F + 1.0F + var5 * 2.0F;
                var3.a(16777215, (int)(255.0F * (1.0F - var5)));
                var3.a(0.0, 0.0, 0.0);
                var3.a(16711935, 0);
                var3.a(-0.866 * var9, var8, -0.5F * var9);
                var3.a(0.866 * var9, var8, -0.5F * var9);
                var3.a(0.0, var8, 1.0F * var9);
                var3.a(-0.866 * var9, var8, -0.5F * var9);
                var3.a();
            }

            GL11.glPopMatrix();
            GL11.glDepthMask(true);
            GL11.glDisable(2884);
            GL11.glDisable(3042);
            GL11.glShadeModel(7424);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            bbw.b();
        }
    }

    protected int a(wz var1, int var2, float var3) {
        if (var2 == 1) {
            GL11.glDepthFunc(515);
        }

        if (var2 != 0) {
            return 0;
        }

        this.a(g);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        GL11.glDisable(2896);
        GL11.glDepthFunc(514);
        char var4 = '\uf0f0';
        int var5 = var4 % 65536;
        int var6 = var4 / 65536;
        cbj.a(cbj.c, var5 / 1.0F, var6 / 1.0F);
        GL11.glEnable(2896);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }
}

