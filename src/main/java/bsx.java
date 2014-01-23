import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bsx extends bub {
    private static final bwp a = new bwp("textures/entity/chicken.png");

    public bsx(bli var1, float var2) {
        super(var1, var2);
    }

    public void a(wf var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(wf var1) {
        return a;
    }

    protected float a(wf var1, float var2) {
        float var3 = var1.bu + (var1.br - var1.bu) * var2;
        float var4 = var1.bt + (var1.bs - var1.bt) * var2;
        return (py.a(var3) + 1.0F) * var4;
    }
}

