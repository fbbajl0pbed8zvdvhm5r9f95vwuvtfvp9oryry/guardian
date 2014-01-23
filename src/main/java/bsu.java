import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bsu extends bub {
    private static final bwp a = new bwp("textures/entity/blaze.png");
    private int e = ((bks)this.h).a();

    public bsu() {
        super(new bks(), 0.5F);
    }

    public void a(xy var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((bks)this.h).a();
        if (var10 != this.e) {
            this.e = var10;
            this.h = new bks();
        }

        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(xy var1) {
        return a;
    }
}

