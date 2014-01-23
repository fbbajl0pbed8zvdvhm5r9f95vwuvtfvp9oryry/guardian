import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hh extends gf {
    private int a;
    private byte b;

    public hh() {
    }

    public hh(ru var1, byte var2) {
        this.a = var1.A();
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
        this.b = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
        var1.writeByte(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public ru a(ahn var1) {
        return var1.a(this.a);
    }

    @Environment(EnvType.CLIENT)
    public byte c() {
        return this.b;
    }
}

