import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akt extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    protected akt() {
        super(ayc.d);
        this.a(ace.c);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.a;
        } else if (var1 == de.a) {
            return ajz.f.c(var1);
        } else {
            return var1 != de.c && var1 != de.e ? this.L : this.b;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a(this.N() + "_front");
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        var3.a(new aku(var1, var2));
        return true;
    }
}

