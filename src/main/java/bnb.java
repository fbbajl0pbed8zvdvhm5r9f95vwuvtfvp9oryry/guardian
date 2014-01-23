import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnb {
    public final String a;
    private final String c;
    public int b;

    public bnb(String var1) {
        this.a = var1;
        this.c = var1.toLowerCase();
    }
}

