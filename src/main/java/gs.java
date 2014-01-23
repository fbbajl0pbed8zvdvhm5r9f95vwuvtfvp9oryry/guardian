import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gs extends gf {
    private cw a;
    private int b;
    private ea c;

    public gs() {
    }

    public gs(cw var1, int var2, ea var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
        this.b = var1.readUnsignedByte();
        this.c = var1.d();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeByte((byte)this.b);
        var1.a(this.c);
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
    public ea e() {
        return this.c;
    }
}

