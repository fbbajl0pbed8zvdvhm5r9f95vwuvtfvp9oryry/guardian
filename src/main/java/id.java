import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class id extends gf {
    private int a;
    private cw b;

    public id() {
    }

    public id(zh var1, cw var2) {
        this.a = var1.A();
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.a();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.a(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public zh a(ahn var1) {
        return (zh)var1.a(this.a);
    }

    @Environment(EnvType.CLIENT)
    public cw c() {
        return this.b;
    }
}

