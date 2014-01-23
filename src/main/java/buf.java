import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class buf extends bub {
    private static final bwp a = new bwp("textures/entity/pig/pig_saddle.png");
    private static final bwp e = new bwp("textures/entity/pig/pig.png");

    public buf(bli var1, bli var2, float var3) {
        super(var1, var3);
        this.a(var2);
    }

    protected int a(wn var1, int var2, float var3) {
        if (var2 == 0 && var1.ca()) {
            this.a(a);
            return 1;
        } else {
            return 0;
        }
    }

    protected bwp a(wn var1) {
        return e;
    }
}

