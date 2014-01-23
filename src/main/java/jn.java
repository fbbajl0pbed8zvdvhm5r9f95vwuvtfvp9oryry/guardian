import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jn extends gf {
    private int a;
    private jo b;

    public jn() {
    }

    @Environment(EnvType.CLIENT)
    public jn(ru var1, jo var2) {
        this.a = var1.A();
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = jo.a()[var1.readUnsignedByte() % jo.a().length];
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeByte(jo.a(this.b));
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public ru a(ahn var1) {
        return var1.a(this.a);
    }

    public jo c() {
        return this.b;
    }
}

