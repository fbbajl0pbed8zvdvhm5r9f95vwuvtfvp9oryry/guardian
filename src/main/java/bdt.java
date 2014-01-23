import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdt extends bdj {
    private final bcu o;

    public bdt(int var1, int var2, int var3, String var4) {
        this(var1, var2, var3, null, var4);
    }

    public bdt(int var1, int var2, int var3, int var4, int var5, String var6) {
        super(var1, var2, var3, var4, var5, var6);
        this.o = null;
    }

    public bdt(int var1, int var2, int var3, bcu var4, String var5) {
        super(var1, var2, var3, 150, 20, var5);
        this.o = var4;
    }

    public bcu c() {
        return this.o;
    }
}

