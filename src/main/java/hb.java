import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hb extends gf {
    private int a;
    private String b;
    private fv c;
    private int d;
    private int e;

    public hb() {
    }

    public hb(int var1, String var2, fv var3) {
        this(var1, var2, var3, 0);
    }

    public hb(int var1, String var2, fv var3, int var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    public hb(int var1, String var2, fv var3, int var4, int var5) {
        this(var1, var2, var3, var4);
        this.e = var5;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readUnsignedByte();
        this.b = var1.c(32);
        this.c = fw.a(var1.c(32767));
        this.d = var1.readUnsignedByte();
        if (this.b.equals("EntityHorse")) {
            this.e = var1.readInt();
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.a(this.b);
        var1.a(fw.a(this.c));
        var1.writeByte(this.d);
        if (this.b.equals("EntityHorse")) {
            var1.writeInt(this.e);
        }
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public String d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public fv e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public int g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public boolean h() {
        return this.d > 0;
    }
}

