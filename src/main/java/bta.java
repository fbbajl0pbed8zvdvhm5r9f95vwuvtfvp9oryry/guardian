import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bta extends btf {
    @Override
    public void a(ru var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        a(var1.C, var2 - var1.S, var4 - var1.T, var6 - var1.U);
        GL11.glPopMatrix();
    }

    @Override
    protected bwp a(ru var1) {
        return null;
    }
}

