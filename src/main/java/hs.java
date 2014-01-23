import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hs extends gf {
    private int a;
    private byte[] b;

    public hs() {
    }

    public hs(int var1, byte[] var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.b);
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeShort(this.b.length);
        var1.writeBytes(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("id=%d, length=%d", this.a, this.b.length);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public byte[] d() {
        return this.b;
    }
}

