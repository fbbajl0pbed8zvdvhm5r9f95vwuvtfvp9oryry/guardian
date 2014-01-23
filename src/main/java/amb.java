import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amb extends aju {
    private boolean a;
    private String b;

    protected amb(String var1, ayc var2, boolean var3) {
        super(var2);
        this.a = var3;
        this.b = var1;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        aju var4 = var1.c(var2);
        if (this == ajz.w || this == ajz.co) {
            if (var1.g(var2) != var1.g(var2.a(var3.c()))) {
                return true;
            }

            if (var4 == this) {
                return false;
            }
        }

        return !this.a && var4 == this ? false : super.a(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.b);
    }
}

