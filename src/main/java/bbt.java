import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class bbt {
    public static float a;
    public static float b;
    public static float c;
    private static IntBuffer i = bbx.f(16);
    private static FloatBuffer j = bbx.h(16);
    private static FloatBuffer k = bbx.h(16);
    private static FloatBuffer l = bbx.h(3);
    public static float d;
    public static float e;
    public static float f;
    public static float g;
    public static float h;

    public static void a(zh var0, boolean var1) {
        GL11.glGetFloat(2982, j);
        GL11.glGetFloat(2983, k);
        GL11.glGetInteger(2978, i);
        float var2 = (i.get(0) + i.get(2)) / 2;
        float var3 = (i.get(1) + i.get(3)) / 2;
        GLU.gluUnProject(var2, var3, 0.0F, j, k, i, l);
        a = l.get(0);
        b = l.get(1);
        c = l.get(2);
        int var4 = var1 ? 1 : 0;
        float var5 = var0.z;
        float var6 = var0.y;
        d = py.b(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        f = py.a(var6 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        g = -f * py.a(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        h = d * py.a(var5 * (float) Math.PI / 180.0F) * (1 - var4 * 2);
        e = py.b(var5 * (float) Math.PI / 180.0F);
    }

    public static bbg b(sr var0, double var1) {
        double var3 = var0.p + (var0.s - var0.p) * var1;
        double var5 = var0.q + (var0.t - var0.q) * var1 + var0.h();
        double var7 = var0.r + (var0.u - var0.r) * var1;
        double var9 = var3 + a * 1.0F;
        double var11 = var5 + b * 1.0F;
        double var13 = var7 + c * 1.0F;
        return new bbg(var9, var11, var13);
    }

    public static aju a(ahn var0, sr var1, float var2) {
        bbg var3 = b(var1, var2);
        cw var4 = new cw(var3);
        aju var5 = var0.c(var4);
        if (var5.o().d()) {
            float var6 = amo.b(var0.g(var4)) - 0.11111111F;
            float var7 = var4.o() + 1 - var6;
            if (var3.b >= var7) {
                var5 = var0.c(var4.a());
            }
        }

        return var5;
    }
}

