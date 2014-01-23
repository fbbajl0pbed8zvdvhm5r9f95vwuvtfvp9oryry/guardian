import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cbe extends cbd {
    public final int e;

    public cbe(int var1) {
        super(503, "Retry operation", -1, "");
        this.e = var1;
    }
}

