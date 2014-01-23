import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adr extends abs {
    private final amk b;

    public adr(amk var1) {
        super(var1);
        this.b = var1;
        this.f(0);
        this.a(true);
    }

    @Override
    public int a(int var1) {
        return var1 | 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.b.a(de.a, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        return this.b.h(var1.k());
    }

    @Override
    public String a(ado var1) {
        int var2 = var1.k();
        if (var2 < 0 || var2 >= this.b.h().length) {
            var2 = 0;
        }

        return super.a() + "." + this.b.h()[var2];
    }
}

