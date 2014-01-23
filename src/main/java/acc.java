import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class acc extends abs {
    private final aju b;
    private String[] c;

    public acc(aju var1, boolean var2) {
        super(var1);
        this.b = var1;
        if (var2) {
            this.f(0);
            this.a(true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        return this.b.h(var1.k());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.b.a(de.a, var1);
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    public acc a(String[] var1) {
        this.c = var1;
        return this;
    }

    @Override
    public String a(ado var1) {
        if (this.c == null) {
            return super.a(var1);
        }

        int var2 = var1.k();
        return var2 >= 0 && var2 < this.c.length ? super.a(var1) + "." + this.c[var2] : super.a(var1);
    }
}

