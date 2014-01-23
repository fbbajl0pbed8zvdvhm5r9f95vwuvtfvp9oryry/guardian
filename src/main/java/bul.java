import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bul extends bub {
    private static final bwp a = new bwp("textures/entity/slime/slime.png");
    private bli e;

    public bul(bli var1, bli var2, float var3) {
        super(var1, var3);
        this.e = var2;
    }

    protected int a(yn var1, int var2, float var3) {
        if (var1.aq()) {
            return 0;
        }

        if (var2 == 0) {
            this.a(this.e);
            GL11.glEnable(2977);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            return 1;
        }

        if (var2 == 1) {
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        return 0;
    }

    protected void a(yn var1, float var2) {
        float var3 = var1.bY();
        float var4 = (var1.bm + (var1.b - var1.bm) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        GL11.glScalef(var5 * var3, 1.0F / var5 * var3, var5 * var3);
    }

    protected bwp a(yn var1) {
        return a;
    }
}

