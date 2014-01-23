import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buk extends btn {
    private static final bwp j = new bwp("textures/entity/skeleton/skeleton.png");
    private static final bwp k = new bwp("textures/entity/skeleton/wither_skeleton.png");

    public buk() {
        super(new blt(), 0.5F);
    }

    protected void a(ym var1, float var2) {
        if (var1.cc() == 1) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    protected void d() {
        GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
    }

    protected bwp a(ym var1) {
        return var1.cc() == 1 ? k : j;
    }
}

