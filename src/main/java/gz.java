import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gz extends gf {
    private int a;
    private short b;
    private boolean c;

    public gz() {
    }

    public gz(int var1, short var2, boolean var3) {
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
        this.c = var1.readBoolean();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.writeBoolean(this.c);
    }

    @Override
    public String b() {
        return String.format("id=%d, uid=%d, accepted=%b", this.a, this.b, this.c);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public short d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public boolean e() {
        return this.c;
    }
}

