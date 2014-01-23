import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amd extends aoa {
    public amd() {
        super(ayc.b);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected qu b(int var1) {
        return this.L;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.N = var1.a(this.N() + "_top");
        this.L = var1.a(this.N() + "_side");
    }
}

