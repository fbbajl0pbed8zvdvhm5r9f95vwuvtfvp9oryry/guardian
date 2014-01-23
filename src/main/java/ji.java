import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ji extends gf {
    private int a;
    private short b;
    private boolean c;

    public ji() {
    }

    @Environment(EnvType.CLIENT)
    public ji(int var1, short var2, boolean var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
        this.b = var1.readShort();
        this.c = var1.readByte() != 0;
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.writeByte(this.c ? 1 : 0);
    }

    @Override
    public String b() {
        return String.format("id=%d, uid=%d, accepted=%b", this.a, this.b, this.c);
    }

    public int c() {
        return this.a;
    }

    public short d() {
        return this.b;
    }
}

