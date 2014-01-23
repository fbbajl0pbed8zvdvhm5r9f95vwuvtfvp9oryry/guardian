import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gt extends gf {
    private cw a;
    private int b;
    private int c;
    private aju d;

    public gt() {
    }

    public gt(cw var1, aju var2, int var3, int var4) {
        this.a = var1;
        this.b = var3;
        this.c = var4;
        this.d = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
        this.b = var1.readUnsignedByte();
        this.c = var1.readUnsignedByte();
        this.d = aju.e(var1.b() & 4095);
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeByte(this.b);
        var1.writeByte(this.c);
        var1.b(aju.b(this.d) & 4095);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public cw c() {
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

    @Environment(EnvType.CLIENT)
    public aju f() {
        return this.d;
    }
}

