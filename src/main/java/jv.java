import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jv extends gf {
    private cw a;
    private de b;
    private jw c;

    public jv() {
    }

    @Environment(EnvType.CLIENT)
    public jv(jw var1, cw var2, de var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    @Override
    public void a(fk var1) {
        this.c = jw.a(var1.readUnsignedByte());
        this.a = var1.a();
        this.b = de.a(var1.readUnsignedByte());
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(jw.a(this.c));
        var1.a(this.a);
        var1.writeByte(this.b.a());
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public cw c() {
        return this.a;
    }

    public de d() {
        return this.b;
    }

    public jw e() {
        return this.c;
    }
}

