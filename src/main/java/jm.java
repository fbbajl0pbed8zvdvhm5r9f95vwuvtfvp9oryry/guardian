import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jm extends gf {
    private String a;
    private int b;
    private byte[] c;

    public jm() {
    }

    @Environment(EnvType.CLIENT)
    public jm(String var1, ByteBuf var2) {
        this(var1, var2.array());
    }

    @Environment(EnvType.CLIENT)
    public jm(String var1, byte[] var2) {
        this.a = var1;
        this.c = var2;
        if (var2 != null) {
            this.b = var2.length;
            if (this.b >= 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(20);
        this.b = var1.readShort();
        if (this.b > 0 && this.b < 32767) {
            this.c = new byte[this.b];
            var1.readBytes(this.c);
        }
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeShort((short)this.b);
        if (this.c != null) {
            var1.writeBytes(this.c);
        }
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public String c() {
        return this.a;
    }

    public byte[] e() {
        return this.c;
    }
}

