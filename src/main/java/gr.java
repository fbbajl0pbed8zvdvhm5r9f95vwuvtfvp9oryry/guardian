import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gr extends gf {
    private int a;
    private cw b;
    private int c;

    public gr() {
    }

    public gr(int var1, cw var2, int var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.a();
        this.c = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.a(this.b);
        var1.writeByte(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public cw d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }
}

