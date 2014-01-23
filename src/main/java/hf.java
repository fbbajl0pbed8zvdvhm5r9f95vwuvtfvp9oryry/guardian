import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hf extends gf {
    private String a;
    private byte[] b;

    public hf() {
    }

    public hf(String var1, ByteBuf var2) {
        this(var1, var2.array());
    }

    public hf(String var1, byte[] var2) {
        this.a = var1;
        this.b = var2;
        if (var2.length >= 32767) {
            throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(20);
        this.b = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.b);
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeShort(this.b.length);
        var1.writeBytes(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public byte[] d() {
        return this.b;
    }
}

