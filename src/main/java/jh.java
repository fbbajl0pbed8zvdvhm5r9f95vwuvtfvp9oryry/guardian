import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jh extends gf {
    private String a;
    private int b;
    private zk c;
    private boolean d;
    private int e;

    public jh() {
    }

    @Environment(EnvType.CLIENT)
    public jh(String var1, int var2, zk var3, boolean var4, int var5) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(7);
        this.b = var1.readByte();
        this.c = zk.a(var1.readByte());
        this.d = var1.readBoolean();
        this.e = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeByte(this.b);
        var1.writeByte(this.c.a());
        var1.writeBoolean(this.d);
        var1.writeByte(this.e);
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public String c() {
        return this.a;
    }

    public zk e() {
        return this.c;
    }

    public boolean f() {
        return this.d;
    }

    public int g() {
        return this.e;
    }

    @Override
    public String b() {
        return String.format("lang='%s', view=%d, chat=%s, col=%b, modelCustomisation=%b", this.a, this.b, this.c, this.d, this.e);
    }
}

