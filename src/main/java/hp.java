import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hp extends gf {
    private String a;
    private float b;
    private float c;
    private float d;
    private float e;
    private float f;
    private float g;
    private float h;
    private int i;

    public hp() {
    }

    public hp(String var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
        this.f = var6;
        this.g = var7;
        this.h = var8;
        this.i = var9;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(64);
        this.b = var1.readFloat();
        this.c = var1.readFloat();
        this.d = var1.readFloat();
        this.e = var1.readFloat();
        this.f = var1.readFloat();
        this.g = var1.readFloat();
        this.h = var1.readFloat();
        this.i = var1.readInt();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeFloat(this.b);
        var1.writeFloat(this.c);
        var1.writeFloat(this.d);
        var1.writeFloat(this.e);
        var1.writeFloat(this.f);
        var1.writeFloat(this.g);
        var1.writeFloat(this.h);
        var1.writeInt(this.i);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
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
    public double f() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public float g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public float h() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public float i() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public float j() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public int k() {
        return this.i;
    }

    public void a(gi var1) {
        var1.a(this);
    }
}

