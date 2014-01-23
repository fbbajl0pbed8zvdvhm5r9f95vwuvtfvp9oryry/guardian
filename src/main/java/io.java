import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class io extends gf {
    private int a;
    private int b;
    private ado c;

    public io() {
    }

    public io(int var1, int var2, ado var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3 == null ? null : var3.m();
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readShort();
        this.c = var1.e();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeShort(this.b);
        var1.a(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public ado c() {
        return this.c;
    }

    @Override
    public String b() {
        return String.format("entity=%d, slot=%d, item=%s", this.a, this.b, this.c);
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.b;
    }
}

