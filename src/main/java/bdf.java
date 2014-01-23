import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdf {
    private static final bwp a = new bwp("textures/map/map_icons.png");
    private final bvx b;
    private final Map c = Maps.newHashMap();

    public bdf(bvx var1) {
        this.b = var1;
    }

    public void a(azr var1) {
        bdh.a(this.b(var1));
    }

    public void a(azr var1, boolean var2) {
        bdh.a(this.b(var1), var2);
    }

    private bdh b(azr var1) {
        bdh var2 = (bdh)this.c.get(var1.h);
        if (var2 == null) {
            var2 = new bdh(this, var1, null);
            this.c.put(var1.h, var2);
        }

        return var2;
    }

    public void a() {
        for (bdh var2 : this.c.values()) {
            this.b.c(bdh.b(var2));
        }

        this.c.clear();
    }
}

