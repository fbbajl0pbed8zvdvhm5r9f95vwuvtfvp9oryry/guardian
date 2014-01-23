import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bbw {
    private static FloatBuffer a = bbx.h(16);
    private static final bbg b = new bbg(0.2F, 1.0, -0.7F).a();
    private static final bbg c = new bbg(-0.2F, 1.0, 0.7F).a();

    public static void a() {
        GL11.glDisable(2896);
        GL11.glDisable(16384);
        GL11.glDisable(16385);
        GL11.glDisable(2903);
    }

    public static void b() {
        GL11.glEnable(2896);
        GL11.glEnable(16384);
        GL11.glEnable(16385);
        GL11.glEnable(2903);
        GL11.glColorMaterial(1032, 5634);
        float var0 = 0.4F;
        float var1 = 0.6F;
        float var2 = 0.0F;
        GL11.glLight(16384, 4611, a(b.a, b.b, b.c, 0.0));
        GL11.glLight(16384, 4609, a(var1, var1, var1, 1.0F));
        GL11.glLight(16384, 4608, a(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16384, 4610, a(var2, var2, var2, 1.0F));
        GL11.glLight(16385, 4611, a(c.a, c.b, c.c, 0.0));
        GL11.glLight(16385, 4609, a(var1, var1, var1, 1.0F));
        GL11.glLight(16385, 4608, a(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16385, 4610, a(var2, var2, var2, 1.0F));
        GL11.glShadeModel(7424);
        GL11.glLightModel(2899, a(var0, var0, var0, 1.0F));
    }

    private static FloatBuffer a(double var0, double var2, double var4, double var6) {
        return a((float)var0, (float)var2, (float)var4, (float)var6);
    }

    private static FloatBuffer a(float var0, float var1, float var2, float var3) {
        ((Buffer)a).clear();
        a.put(var0).put(var1).put(var2).put(var3);
        ((Buffer)a).flip();
        return a;
    }

    public static void c() {
        GL11.glPushMatrix();
        GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
        b();
        GL11.glPopMatrix();
    }
}

