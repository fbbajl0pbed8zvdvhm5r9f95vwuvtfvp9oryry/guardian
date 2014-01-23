import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jp extends gf {
    private int a;

    public jp() {
    }

    @Environment(EnvType.CLIENT)
    public jp(int var1) {
        this.a = var1;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
    }

    @Override
    public boolean a() {
        return true;
    }

    public int c() {
        return this.a;
    }
}

