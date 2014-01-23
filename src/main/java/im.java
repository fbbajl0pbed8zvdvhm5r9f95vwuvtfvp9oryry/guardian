import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class im extends gf {
    private int a;
    private int b;
    private int c;

    public im() {
    }

    public im(int var1, ru var2, ru var3) {
        this.a = var1;
        this.b = var2.A();
        this.c = var3 != null ? var3.A() : -1;
    }

    @Override
    public void a(fk var1) {
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.a = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeByte(this.a);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }
}

