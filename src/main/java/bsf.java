import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsf extends bsb {
    public void a(aqj var1, double var2, double var4, double var6, float var8) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        a(var1.a(), var2, var4, var6, var8);
        GL11.glPopMatrix();
    }

    public static void a(ahc var0, double var1, double var3, double var5, float var7) {
        ru var8 = var0.a(var0.a());
        if (var8 != null) {
            float var9 = 0.4375F;
            GL11.glTranslatef(0.0F, 0.4F, 0.0F);
            GL11.glRotatef((float)(var0.e() + (var0.d() - var0.e()) * var7) * 10.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.4F, 0.0F);
            GL11.glScalef(var9, var9, var9);
            var8.b(var1, var3, var5, 0.0F, 0.0F);
            bte.a.a(var8, 0.0, 0.0, 0.0, 0.0F, var7);
        }
    }
}

