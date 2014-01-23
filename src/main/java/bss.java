import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bss extends btf {
    private static final bwp a = new bwp("textures/entity/arrow.png");

    public void a(zm var1, double var2, double var4, double var6, float var8, float var9) {
        this.b(var1);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(var1.A + (var1.y - var1.A) * var9 - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var1.B + (var1.z - var1.B) * var9, 0.0F, 0.0F, 1.0F);
        bpw var10 = bpw.a;
        byte var11 = 0;
        float var12 = 0.0F;
        float var13 = 0.5F;
        float var14 = (0 + var11 * 10) / 32.0F;
        float var15 = (5 + var11 * 10) / 32.0F;
        float var16 = 0.0F;
        float var17 = 0.15625F;
        float var18 = (5 + var11 * 10) / 32.0F;
        float var19 = (10 + var11 * 10) / 32.0F;
        float var20 = 0.05625F;
        GL11.glEnable(32826);
        float var21 = var1.b - var9;
        if (var21 > 0.0F) {
            float var22 = -py.a(var21 * 3.0F) * var21;
            GL11.glRotatef(var22, 0.0F, 0.0F, 1.0F);
        }

        GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(var20, var20, var20);
        GL11.glTranslatef(-4.0F, 0.0F, 0.0F);
        GL11.glNormal3f(var20, 0.0F, 0.0F);
        var10.b();
        var10.a(-7.0, -2.0, -2.0, var16, var18);
        var10.a(-7.0, -2.0, 2.0, var17, var18);
        var10.a(-7.0, 2.0, 2.0, var17, var19);
        var10.a(-7.0, 2.0, -2.0, var16, var19);
        var10.a();
        GL11.glNormal3f(-var20, 0.0F, 0.0F);
        var10.b();
        var10.a(-7.0, 2.0, -2.0, var16, var18);
        var10.a(-7.0, 2.0, 2.0, var17, var18);
        var10.a(-7.0, -2.0, 2.0, var17, var19);
        var10.a(-7.0, -2.0, -2.0, var16, var19);
        var10.a();

        for (int var23 = 0; var23 < 4; var23++) {
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, var20);
            var10.b();
            var10.a(-8.0, -2.0, 0.0, var12, var14);
            var10.a(8.0, -2.0, 0.0, var13, var14);
            var10.a(8.0, 2.0, 0.0, var13, var15);
            var10.a(-8.0, 2.0, 0.0, var12, var15);
            var10.a();
        }

        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    protected bwp a(zm var1) {
        return a;
    }
}

