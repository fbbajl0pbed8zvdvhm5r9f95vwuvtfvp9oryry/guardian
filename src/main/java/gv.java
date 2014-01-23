import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gv extends gf {
    private qs a;
    private boolean b;

    public gv() {
    }

    public gv(qs var1, boolean var2) {
        this.a = var1;
        this.b = var2;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = qs.a(var1.readUnsignedByte());
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a.a());
    }

    @Environment(EnvType.CLIENT)
    public boolean c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public qs d() {
        return this.a;
    }
}

