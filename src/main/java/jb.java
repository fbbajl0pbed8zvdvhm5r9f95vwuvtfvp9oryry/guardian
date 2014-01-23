import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jb extends gf {
    private int a;
    private byte b;
    private byte c;
    private int d;

    public jb() {
    }

    public jb(int var1, rq var2) {
        this.a = var1;
        this.b = (byte)(var2.a() & 0xFF);
        this.c = (byte)(var2.c() & 0xFF);
        if (var2.b() > 32767) {
            this.d = 32767;
        } else {
            this.d = var2.b();
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readByte();
        this.c = var1.readByte();
        this.d = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeByte(this.b);
        var1.writeByte(this.c);
        var1.b(this.d);
    }

    @Environment(EnvType.CLIENT)
    public boolean c() {
        return this.d == 32767;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public byte e() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public byte f() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.d;
    }
}

