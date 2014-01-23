import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hr extends gf {
    private int a;
    private boolean b;
    private ahv c;
    private int d;
    private qs e;
    private int f;
    private ahx g;

    public hr() {
    }

    public hr(int var1, ahv var2, boolean var3, int var4, qs var5, int var6, ahx var7) {
        this.a = var1;
        this.d = var4;
        this.e = var5;
        this.c = var2;
        this.f = var6;
        this.b = var3;
        this.g = var7;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
        int var2 = var1.readUnsignedByte();
        this.b = (var2 & 8) == 8;
        var2 &= -9;
        this.c = ahv.a(var2);
        this.d = var1.readByte();
        this.e = qs.a(var1.readUnsignedByte());
        this.f = var1.readUnsignedByte();
        this.g = ahx.a(var1.c(16));
        if (this.g == null) {
            this.g = ahx.b;
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
        int var2 = this.c.a();
        if (this.b) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.d);
        var1.writeByte(this.e.a());
        var1.writeByte(this.f);
        var1.a(this.g.a());
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("eid=%d, gameType=%d, hardcore=%b, dimension=%d, difficulty=%s, maxplayers=%d", this.a, this.c.a(), this.b, this.d, this.e, this.f);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public boolean d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public ahv e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public qs g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public int h() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public ahx i() {
        return this.g;
    }
}

