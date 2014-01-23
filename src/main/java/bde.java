import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bde {
    public static final bwp b = new bwp("textures/gui/options_background.png");
    public static final bwp c = new bwp("textures/gui/container/stats_icons.png");
    public static final bwp d = new bwp("textures/gui/icons.png");
    protected float e;

    protected void a(int var1, int var2, int var3, int var4) {
        if (var2 < var1) {
            int var5 = var1;
            var1 = var2;
            var2 = var5;
        }

        a(var1, var3, var2 + 1, var3 + 1, var4);
    }

    protected void b(int var1, int var2, int var3, int var4) {
        if (var3 < var2) {
            int var5 = var2;
            var2 = var3;
            var3 = var5;
        }

        a(var1, var2 + 1, var1 + 1, var3, var4);
    }

    public static void a(int var0, int var1, int var2, int var3, int var4) {
        if (var0 < var2) {
            int var5 = var0;
            var0 = var2;
            var2 = var5;
        }

        if (var1 < var3) {
            int var10 = var1;
            var1 = var3;
            var3 = var10;
        }

        float var11 = (var4 >> 24 & 0xFF) / 255.0F;
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        bpw var9 = bpw.a;
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        cbj.c(770, 771, 1, 0);
        GL11.glColor4f(var6, var7, var8, var11);
        var9.b();
        var9.a(var0, var3, 0.0);
        var9.a(var2, var3, 0.0);
        var9.a(var2, var1, 0.0);
        var9.a(var0, var1, 0.0);
        var9.a();
        GL11.glEnable(3553);
        GL11.glDisable(3042);
    }

    protected void a(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = (var5 >> 24 & 0xFF) / 255.0F;
        float var8 = (var5 >> 16 & 0xFF) / 255.0F;
        float var9 = (var5 >> 8 & 0xFF) / 255.0F;
        float var10 = (var5 & 0xFF) / 255.0F;
        float var11 = (var6 >> 24 & 0xFF) / 255.0F;
        float var12 = (var6 >> 16 & 0xFF) / 255.0F;
        float var13 = (var6 >> 8 & 0xFF) / 255.0F;
        float var14 = (var6 & 0xFF) / 255.0F;
        GL11.glDisable(3553);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        cbj.c(770, 771, 1, 0);
        GL11.glShadeModel(7425);
        bpw var15 = bpw.a;
        var15.b();
        var15.a(var8, var9, var10, var7);
        var15.a(var3, var2, this.e);
        var15.a(var1, var2, this.e);
        var15.a(var12, var13, var14, var11);
        var15.a(var1, var4, this.e);
        var15.a(var3, var4, this.e);
        var15.a();
        GL11.glShadeModel(7424);
        GL11.glDisable(3042);
        GL11.glEnable(3008);
        GL11.glEnable(3553);
    }

    public void a(bdc var1, String var2, int var3, int var4, int var5) {
        var1.a(var2, var3 - var1.a(var2) / 2, var4, var5);
    }

    public void b(bdc var1, String var2, int var3, int var4, int var5) {
        var1.a(var2, var3, var4, var5);
    }

    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        bpw var9 = bpw.a;
        var9.b();
        var9.a(var1 + 0, var2 + var6, this.e, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.a(var1 + var5, var2 + var6, this.e, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.a(var1 + var5, var2 + 0, this.e, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.a(var1 + 0, var2 + 0, this.e, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.a();
    }

    public void a(int var1, int var2, qu var3, int var4, int var5) {
        bpw var6 = bpw.a;
        var6.b();
        var6.a(var1 + 0, var2 + var5, this.e, var3.c(), var3.f());
        var6.a(var1 + var4, var2 + var5, this.e, var3.d(), var3.f());
        var6.a(var1 + var4, var2 + 0, this.e, var3.d(), var3.e());
        var6.a(var1 + 0, var2 + 0, this.e, var3.c(), var3.e());
        var6.a();
    }

    public static void a(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        float var8 = 1.0F / var6;
        float var9 = 1.0F / var7;
        bpw var10 = bpw.a;
        var10.b();
        var10.a(var0, var1 + var5, 0.0, var2 * var8, (var3 + var5) * var9);
        var10.a(var0 + var4, var1 + var5, 0.0, (var2 + var4) * var8, (var3 + var5) * var9);
        var10.a(var0 + var4, var1, 0.0, (var2 + var4) * var8, var3 * var9);
        var10.a(var0, var1, 0.0, var2 * var8, var3 * var9);
        var10.a();
    }

    public static void a(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        float var10 = 1.0F / var8;
        float var11 = 1.0F / var9;
        bpw var12 = bpw.a;
        var12.b();
        var12.a(var0, var1 + var7, 0.0, var2 * var10, (var3 + var5) * var11);
        var12.a(var0 + var6, var1 + var7, 0.0, (var2 + var4) * var10, (var3 + var5) * var11);
        var12.a(var0 + var6, var1, 0.0, (var2 + var4) * var10, var3 * var11);
        var12.a(var0, var1, 0.0, var2 * var10, var3 * var11);
        var12.a();
    }
}

