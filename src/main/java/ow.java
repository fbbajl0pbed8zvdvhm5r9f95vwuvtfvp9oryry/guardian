import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ow extends oy {
    private final adm a;

    public ow(String var1, fv var2, adm var3) {
        super(var1, var2);
        this.a = var3;
    }

    @Environment(EnvType.CLIENT)
    public adm a() {
        return this.a;
    }
}

