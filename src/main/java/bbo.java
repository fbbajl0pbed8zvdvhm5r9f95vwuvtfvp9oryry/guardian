import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class bbo {
    public boolean a(bbo var1) {
        return var1 == null ? false : this == var1;
    }

    public abstract String b();

    public abstract String d(String string);

    @Environment(EnvType.CLIENT)
    public abstract boolean h();

    public abstract boolean g();
}

