import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hx extends gf {
    private cw a;

    public hx() {
    }

    public hx(cw var1) {
        this.a = var1;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
    }

    @Environment(EnvType.CLIENT)
    public cw c() {
        return this.a;
    }
}

