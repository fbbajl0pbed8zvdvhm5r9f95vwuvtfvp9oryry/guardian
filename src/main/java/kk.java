import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kk extends gf {
    private fv a;

    public kk() {
    }

    public kk(fv var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = fw.a(var1.c(32767));
    }

    @Override
    public void b(fk var1) {
        var1.a(fw.a(this.a));
    }

    public void a(kh var1) {
        var1.a(this);
    }

    @Override
    public boolean a() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public fv c() {
        return this.a;
    }
}

