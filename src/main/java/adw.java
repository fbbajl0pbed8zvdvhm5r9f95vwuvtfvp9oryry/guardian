import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adw extends abs {
    protected final aju b;
    protected final String[] c;

    public adw(aju var1, aju var2, String[] var3) {
        super(var1);
        this.b = var2;
        this.c = var3;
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

    @Override
    public String a(ado var1) {
        int var2 = var1.k();
        if (var2 < 0 || var2 >= this.c.length) {
            var2 = 0;
        }

        return super.a() + "." + this.c[var2];
    }
}

