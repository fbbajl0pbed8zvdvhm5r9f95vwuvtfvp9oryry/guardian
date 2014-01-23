import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jx extends gf {
    private int a;
    private jy b;
    private int c;

    public jx() {
    }

    @Environment(EnvType.CLIENT)
    public jx(ru var1, jy var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public jx(ru var1, jy var2, int var3) {
        this.a = var1.A();
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = jy.a(var1.readUnsignedByte());
        this.c = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeByte(jy.a(this.b));
        var1.b(this.c);
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public jy d() {
        return this.b;
    }

    public int e() {
        return this.c;
    }
}

