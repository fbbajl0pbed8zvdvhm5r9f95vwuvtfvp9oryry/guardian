import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buu extends bub {
    private static final bwp a = new bwp("textures/entity/wither/wither_invulnerable.png");
    private static final bwp e = new bwp("textures/entity/wither/wither.png");
    private int f = ((bme)this.h).a();

    public buu() {
        super(new bme(), 1.0F);
    }

    public void a(xb var1, double var2, double var4, double var6, float var8, float var9) {
        bpc.a(var1, true);
        int var10 = ((bme)this.h).a();
        if (var10 != this.f) {
            this.f = var10;
            this.h = new bme();
        }

        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(xb var1) {
        int var2 = var1.cb();
        return var2 > 0 && (var2 > 80 || var2 / 5 % 2 != 1) ? a : e;
    }

    protected void a(xb var1, float var2) {
        int var3 = var1.cb();
        if (var3 > 0) {
            float var4 = 2.0F - (var3 - var2) / 220.0F * 0.5F;
            GL11.glScalef(var4, var4, var4);
        } else {
            GL11.glScalef(2.0F, 2.0F, 2.0F);
        }
    }

    protected int a(xb var1, int var2, float var3) {
        if (var1.cc()) {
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
                float var5 = py.b(var4 * 0.02F) * 3.0F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.a(this.h);
                GL11.glMatrixMode(5888);
                GL11.glEnable(3042);
                float var7 = 0.5F;
                GL11.glColor4f(var7, var7, var7, 1.0F);
                GL11.glDisable(2896);
                GL11.glBlendFunc(1, 1);
                GL11.glTranslatef(0.0F, -0.01F, 0.0F);
                GL11.glScalef(1.1F, 1.1F, 1.1F);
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

    protected int b(xb var1, int var2, float var3) {
        return 0;
    }
}

