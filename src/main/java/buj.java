import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class buj extends bub {
    private static final bwp a = new bwp("textures/entity/silverfish.png");

    public buj() {
        super(new blr(), 0.3F);
    }

    protected float a(yl var1) {
        return 180.0F;
    }

    public void a(yl var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp b(yl var1) {
        return a;
    }

    protected int a(yl var1, int var2, float var3) {
        return 0;
    }
}

