import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gp extends gf {
    private int a;
    private int b;

    public gp() {
    }

    public gp(ru var1, int var2) {
        this.a = var1.A();
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeByte(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("id=%d, type=%d", this.a, this.b);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.b;
    }
}

