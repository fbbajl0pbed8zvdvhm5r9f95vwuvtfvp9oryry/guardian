import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gm extends gf {
    private int a;
    private int b;
    private int c;
    private int d;
    private int e;
    private int f;
    private int g;
    private int h;
    private byte i;
    private byte j;
    private byte k;
    private ta l;
    private List m;

    public gm() {
    }

    public gm(sr var1) {
        this.a = var1.A();
        this.b = (byte)sc.a(var1);
        this.c = var1.as.a(var1.s);
        this.d = py.c(var1.t * 32.0);
        this.e = var1.as.a(var1.u);
        this.i = (byte)(var1.y * 256.0F / 360.0F);
        this.j = (byte)(var1.z * 256.0F / 360.0F);
        this.k = (byte)(var1.aO * 256.0F / 360.0F);
        double var2 = 3.9;
        double var4 = var1.v;
        double var6 = var1.w;
        double var8 = var1.x;
        if (var4 < -var2) {
            var4 = -var2;
        }

        if (var6 < -var2) {
            var6 = -var2;
        }

        if (var8 < -var2) {
            var8 = -var2;
        }

        if (var4 > var2) {
            var4 = var2;
        }

        if (var6 > var2) {
            var6 = var2;
        }

        if (var8 > var2) {
            var8 = var2;
        }

        this.f = (int)(var4 * 8000.0);
        this.g = (int)(var6 * 8000.0);
        this.h = (int)(var8 * 8000.0);
        this.l = var1.C();
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = var1.readByte() & 255;
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readInt();
        this.i = var1.readByte();
        this.j = var1.readByte();
        this.k = var1.readByte();
        this.f = var1.readShort();
        this.g = var1.readShort();
        this.h = var1.readShort();
        this.m = ta.b(var1);
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        var1.writeByte(this.b & 0xFF);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeInt(this.e);
        var1.writeByte(this.i);
        var1.writeByte(this.j);
        var1.writeByte(this.k);
        var1.writeShort(this.f);
        var1.writeShort(this.g);
        var1.writeShort(this.h);
        this.l.a(var1);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public List c() {
        if (this.m == null) {
            this.m = this.l.c();
        }

        return this.m;
    }

    @Override
    public String b() {
        return String.format(
            "id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f, xd=%.2f, yd=%.2f, zd=%.2f",
            this.a,
            this.b,
            this.c / 32.0F,
            this.d / 32.0F,
            this.e / 32.0F,
            this.f / 8000.0F,
            this.g / 8000.0F,
            this.h / 8000.0F
        );
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public int h() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public int i() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public int j() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public int k() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public byte l() {
        return this.i;
    }

    @Environment(EnvType.CLIENT)
    public byte m() {
        return this.j;
    }

    @Environment(EnvType.CLIENT)
    public byte n() {
        return this.k;
    }
}

