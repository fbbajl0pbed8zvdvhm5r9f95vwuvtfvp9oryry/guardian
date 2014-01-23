import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ho extends gf {
    private int a;
    private cw b;
    private int c;
    private boolean d;

    public ho() {
    }

    public ho(int var1, cw var2, int var3, boolean var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
        this.b = var1.a();
        this.c = var1.readInt();
        this.d = var1.readBoolean();
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
        var1.a(this.b);
        var1.writeInt(this.c);
        var1.writeBoolean(this.d);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean c() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public cw f() {
        return this.b;
    }
}

