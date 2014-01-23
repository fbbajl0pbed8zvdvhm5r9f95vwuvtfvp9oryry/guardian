import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gu extends gf {
    private cw a;
    private aju b;
    private int c;

    public gu() {
    }

    public gu(ahn var1, cw var2) {
        this.a = var2;
        this.b = var1.c(var2);
        this.c = var1.g(var2);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
        this.b = aju.e(var1.b());
        this.c = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.b(aju.b(this.b));
        var1.writeByte(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("type=%d, data=%d, pos=%s", aju.b(this.b), this.c, this.a);
    }

    @Environment(EnvType.CLIENT)
    public aju c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public cw d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }
}

