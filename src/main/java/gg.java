import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gg extends gf {
    private double a;
    private double b;
    private double c;
    private float d;
    private float e;
    private Set f;

    public gg() {
    }

    public gg(double var1, double var3, double var5, float var7, float var8, Set var9) {
        this.a = var1;
        this.b = var3;
        this.c = var5;
        this.d = var7;
        this.e = var8;
        this.f = var9;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readDouble();
        this.b = var1.readDouble();
        this.c = var1.readDouble();
        this.d = var1.readFloat();
        this.e = var1.readFloat();
        this.f = gh.a(var1.readUnsignedByte());
    }

    @Override
    public void b(fk var1) {
        var1.writeDouble(this.a);
        var1.writeDouble(this.b);
        var1.writeDouble(this.c);
        var1.writeFloat(this.d);
        var1.writeFloat(this.e);
        var1.writeByte(gh.a(this.f));
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public double c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public double d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public double e() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public float f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public float g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public Set h() {
        return this.f;
    }
}

