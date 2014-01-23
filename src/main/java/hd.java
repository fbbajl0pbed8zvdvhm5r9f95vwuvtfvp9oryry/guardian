import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hd extends gf {
    private int a;
    private int b;
    private int c;

    public hd() {
    }

    public hd(int var1, int var2, int var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readUnsignedByte();
        this.b = var1.readShort();
        this.c = var1.readShort();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.writeShort(this.c);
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
    public int e() {
        return this.c;
    }
}

