import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btv extends bub {
    private static final bwp a = new bwp("textures/entity/slime/magmacube.png");

    public btv() {
        super(new blf(), 0.25F);
    }

    protected bwp a(yg var1) {
        return a;
    }

    protected void a(yg var1, float var2) {
        int var3 = var1.bY();
        float var4 = (var1.bm + (var1.b - var1.bm) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        float var6 = var3;
        GL11.glScalef(var5 * var6, 1.0F / var5 * var6, var5 * var6);
    }
}

