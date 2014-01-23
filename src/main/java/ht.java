import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ht extends gf {
    protected int a;
    protected byte b;
    protected byte c;
    protected byte d;
    protected byte e;
    protected byte f;
    protected boolean g;

    public ht() {
    }

    public ht(int var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("id=%d", this.a);
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Environment(EnvType.CLIENT)
    public ru a(ahn var1) {
        return var1.a(this.a);
    }

    @Environment(EnvType.CLIENT)
    public byte c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public byte d() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public byte e() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public byte f() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public byte g() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public boolean h() {
        return this.g;
    }
}

