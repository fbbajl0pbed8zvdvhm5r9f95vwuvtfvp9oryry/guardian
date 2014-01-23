import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class he extends gf {
    private int a;
    private int b;
    private ado c;

    public he() {
    }

    public he(int var1, int var2, ado var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3 == null ? null : var3.m();
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
        this.b = var1.readShort();
        this.c = var1.e();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.a(this.c);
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
    public ado e() {
        return this.c;
    }
}

