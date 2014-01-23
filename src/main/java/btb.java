import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btb extends btf {
    private static final bwp a = new bwp("textures/entity/endercrystal/endercrystal.png");
    private bli e;

    public btb() {
        this.c = 0.5F;
        this.e = new bmi(0.0F, true);
    }

    public void a(wy var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = var1.a + var9;
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        this.a(a);
        float var11 = py.a(var10 * 0.2F) / 2.0F + 0.5F;
        var11 = var11 * var11 + var11;
        this.e.a(var1, 0.0F, var10 * 3.0F, var11 * 0.2F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    protected bwp a(wy var1) {
        return a;
    }
}

