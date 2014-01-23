import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gx extends gf {
    private fv a;
    private byte b;

    public gx() {
    }

    public gx(fv var1) {
        this(var1, (byte)1);
    }

    public gx(fv var1, byte var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = fw.a(var1.c(32767));
        this.b = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.a(fw.a(this.a));
        var1.writeByte(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("message='%s'", this.a);
    }

    @Environment(EnvType.CLIENT)
    public fv c() {
        return this.a;
    }

    public boolean d() {
        return this.b == 1 || this.b == 2;
    }

    @Environment(EnvType.CLIENT)
    public byte e() {
        return this.b;
    }
}

