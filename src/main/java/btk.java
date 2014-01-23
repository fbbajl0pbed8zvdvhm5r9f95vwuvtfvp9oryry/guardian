import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btk extends bub {
    private static final bwp a = new bwp("textures/entity/ghast/ghast.png");
    private static final bwp e = new bwp("textures/entity/ghast/ghast_shooting.png");

    public btk() {
        super(new bla(), 0.5F);
    }

    protected bwp a(ye var1) {
        return var1.bQ() ? e : a;
    }

    protected void a(ye var1, float var2) {
        float var3 = (var1.bo + (var1.bp - var1.bo) * var2) / 20.0F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        var3 = 1.0F / (var3 * var3 * var3 * var3 * var3 * 2.0F + 1.0F);
        float var4 = (8.0F + var3) / 2.0F;
        float var5 = (8.0F + 1.0F / var3) / 2.0F;
        GL11.glScalef(var5, var4, var5);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

