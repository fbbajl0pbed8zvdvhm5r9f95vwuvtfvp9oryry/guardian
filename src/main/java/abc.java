import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

class abc extends abk {
    abc(abb var1, qq var2, int var3, int var4, int var5, int var6) {
        super(var2, var3, var4, var5);
        this.b = var1;
        this.a = var6;
    }

    @Override
    public int a() {
        return 1;
    }

    @Override
    public boolean a(ado var1) {
        if (var1 == null) {
            return false;
        } else if (var1.b() instanceof abm) {
            return ((abm)var1.b()).b == this.a;
        } else {
            return var1.b() != adm.a(ajz.aK) && var1.b() != adp.bL ? false : this.a == 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu c() {
        return abm.b(this.a);
    }
}

