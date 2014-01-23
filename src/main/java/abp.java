import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class abp extends abs {
    private aju b;

    public abp(aju var1, aju var2) {
        super(var1);
        this.b = var2;
        this.f(0);
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.b.a(de.c, var1);
    }

    @Override
    public int a(int var1) {
        return var1;
    }
}

