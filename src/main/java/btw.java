import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btw extends btf {
    private static final bwp a = new bwp("textures/entity/lead_knot.png");
    private blg e = new blg();

    public void a(sq var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var10 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        this.b(var1);
        this.e.a(var1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var10);
        GL11.glPopMatrix();
    }

    protected bwp a(sq var1) {
        return a;
    }
}

