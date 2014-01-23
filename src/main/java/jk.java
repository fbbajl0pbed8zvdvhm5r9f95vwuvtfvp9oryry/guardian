import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jk extends gf {
    private int a;
    private int b;
    private int c;
    private short d;
    private ado e;
    private int f;

    public jk() {
    }

    @Environment(EnvType.CLIENT)
    public jk(int var1, int var2, int var3, int var4, ado var5, short var6) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.e = var5 != null ? var5.m() : null;
        this.d = var6;
        this.f = var4;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
        this.b = var1.readShort();
        this.c = var1.readByte();
        this.d = var1.readShort();
        this.f = var1.readByte();
        this.e = var1.e();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b);
        var1.writeByte(this.c);
        var1.writeShort(this.d);
        var1.writeByte(this.f);
        var1.a(this.e);
    }

    @Override
    public String b() {
        return this.e != null
            ? String.format(
                "id=%d, slot=%d, button=%d, type=%d, itemid=%d, itemcount=%d, itemaux=%d",
                this.a,
                this.b,
                this.c,
                this.f,
                adm.b(this.e.b()),
                this.e.b,
                this.e.k()
            )
            : String.format("id=%d, slot=%d, button=%d, type=%d, itemid=-1", this.a, this.b, this.c, this.f);
    }

    public int c() {
        return this.a;
    }

    public int d() {
        return this.b;
    }

    public int e() {
        return this.c;
    }

    public short f() {
        return this.d;
    }

    public ado g() {
        return this.e;
    }

    public int h() {
        return this.f;
    }
}

