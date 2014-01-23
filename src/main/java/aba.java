import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

class aba extends abk {
    aba(aay var1, qq var2, int var3, int var4, int var5, wh var6) {
        super(var2, var3, var4, var5);
        this.b = var1;
        this.a = var6;
    }

    @Override
    public boolean a(ado var1) {
        return super.a(var1) && this.a.cC() && wh.a(var1.b());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b() {
        return this.a.cC();
    }
}

