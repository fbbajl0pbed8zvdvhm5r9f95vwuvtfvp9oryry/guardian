import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsz extends bub {
    private static final bwp a = new bwp("textures/entity/creeper/creeper_armor.png");
    private static final bwp e = new bwp("textures/entity/creeper/creeper.png");
    private bli f = new bky(2.0F);

    public bsz() {
        super(new bky(), 0.5F);
    }

    protected void a(ya var1, float var2) {
        float var3 = var1.a(var2);
        float var4 = 1.0F + py.a(var3 * 100.0F) * var3 * 0.01F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 *= var3;
        var3 *= var3;
        float var5 = (1.0F + var3 * 0.4F) * var4;
        float var6 = (1.0F + var3 * 0.1F) / var4;
        GL11.glScalef(var5, var6, var5);
    }

    protected int a(ya var1, float var2, float var3) {
        float var4 = var1.a(var3);
        if ((int)(var4 * 10.0F) % 2 == 0) {
            return 0;
        }

        int var5 = (int)(var4 * 0.2F * 255.0F);
        if (var5 < 0) {
            var5 = 0;
        }

        if (var5 > 255) {
            var5 = 255;
        }

        return var5 << 24 | 16777215;
    }

    protected int a(ya var1, int var2, float var3) {
        if (var1.ca()) {
            if (var1.aq()) {
                GL11.glDepthMask(false);
            } else {
                GL11.glDepthMask(true);
            }

            if (var2 == 1) {
                float var4 = var1.aa + var3;
                this.a(a);
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                float var5 = var4 * 0.01F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.a(this.f);
                GL11.glMatrixMode(5888);
                GL11.glEnable(3042);
                float var7 = 0.5F;
                GL11.glColor4f(var7, var7, var7, 1.0F);
                GL11.glDisable(2896);
                GL11.glBlendFunc(1, 1);
                return 1;
            }

            if (var2 == 2) {
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glEnable(2896);
                GL11.glDisable(3042);
            }
        }

        return 0;
    }

    protected int b(ya var1, int var2, float var3) {
        return 0;
    }

    protected bwp a(ya var1) {
        return e;
    }
}

