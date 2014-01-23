import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bud extends bub {
    private static final bwp a = new bwp("textures/entity/cat/black.png");
    private static final bwp e = new bwp("textures/entity/cat/ocelot.png");
    private static final bwp f = new bwp("textures/entity/cat/red.png");
    private static final bwp g = new bwp("textures/entity/cat/siamese.png");

    public bud(bli var1, float var2) {
        super(var1, var2);
    }

    public void a(wm var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(wm var1) {
        switch (var1.ch()) {
            case 0:
            default:
                return e;
            case 1:
                return a;
            case 2:
                return f;
            case 3:
                return g;
        }
    }

    protected void a(wm var1, float var2) {
        super.a(var1, var2);
        if (var1.ca()) {
            GL11.glScalef(0.8F, 0.8F, 0.8F);
        }
    }
}

