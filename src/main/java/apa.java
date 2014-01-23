import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apa extends aju {
    protected boolean P;

    protected apa(ayc var1, boolean var2) {
        super(var1);
        this.P = var2;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        aju var4 = var1.c(var2);
        return !this.P && var4 == this ? false : super.a(var1, var2, var3);
    }
}

