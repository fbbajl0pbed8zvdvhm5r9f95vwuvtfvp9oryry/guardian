import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class iy extends gf {
    private int a;
    private int b;
    private int c;
    private int d;
    private byte e;
    private byte f;

    public iy() {
    }

    public iy(ru var1) {
        this.a = var1.A();
        this.b = py.c(var1.s * 32.0);
        this.c = py.c(var1.t * 32.0);
        this.d = py.c(var1.u * 32.0);
        this.e = (byte)(var1.y * 256.0F / 360.0F);
        this.f = (byte)(var1.z * 256.0F / 360.0F);
    }

    public iy(int var1, int var2, int var3, int var4, byte var5, byte var6) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
        this.f = var6;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readByte();
        this.f = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeByte(this.e);
        var1.writeByte(this.f);
    }

    public void a(gi var1) {
        var1.a(this);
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

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public byte g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public byte h() {
        return this.f;
    }
}

