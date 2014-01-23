import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btl extends bub {
    private static final bwp a = new bwp("textures/entity/zombie/zombie.png");
    private float e;

    public btl(bli var1, float var2, float var3) {
        super(var1, var2 * var3);
        this.e = var3;
    }

    protected void a(yf var1, float var2) {
        GL11.glScalef(this.e, this.e, this.e);
    }

    protected bwp a(yf var1) {
        return a;
    }
}

