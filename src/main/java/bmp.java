import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bmp {
    public final int a;
    public final int b;

    public bmp(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }
}

