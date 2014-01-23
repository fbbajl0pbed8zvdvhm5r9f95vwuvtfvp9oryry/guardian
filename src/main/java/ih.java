import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ih extends gf {
    private int a;
    private qs b;
    private ahv c;
    private ahx d;

    public ih() {
    }

    public ih(int var1, qs var2, ahx var3, ahv var4) {
        this.a = var1;
        this.b = var2;
        this.c = var4;
        this.d = var3;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
        this.b = qs.a(var1.readUnsignedByte());
        this.c = ahv.a(var1.readUnsignedByte());
        this.d = ahx.a(var1.c(16));
        if (this.d == null) {
            this.d = ahx.b;
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
        var1.writeByte(this.b.a());
        var1.writeByte(this.c.a());
        var1.a(this.d.a());
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public qs d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public ahv e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public ahx f() {
        return this.d;
    }
}

