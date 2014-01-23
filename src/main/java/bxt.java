import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxt implements bxj {
    private final Collection a;

    public bxt(Collection var1) {
        this.a = var1;
    }

    public Collection a() {
        return this.a;
    }
}

