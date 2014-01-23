import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;

public class hq extends gf {
    private String a;
    private int b;
    private int c = Integer.MAX_VALUE;
    private int d;
    private float e;
    private int f;

    public hq() {
    }

    public hq(String var1, double var2, double var4, double var6, float var8, float var9) {
        Validate.notNull(var1, "name");
        this.a = var1;
        this.b = (int)(var2 * 8.0);
        this.c = (int)(var4 * 8.0);
        this.d = (int)(var6 * 8.0);
        this.e = var8;
        this.f = (int)(var9 * 63.0F);
        if (this.f < 0) {
            this.f = 0;
        }

        if (this.f > 255) {
            this.f = 255;
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(256);
        this.b = var1.readInt();
        this.c = var1.readInt();
        this.d = var1.readInt();
        this.e = var1.readFloat();
        this.f = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeInt(this.b);
        var1.writeInt(this.c);
        var1.writeInt(this.d);
        var1.writeFloat(this.e);
        var1.writeByte(this.f);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public double d() {
        return this.b / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double e() {
        return this.c / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double f() {
        return this.d / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public float g() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public float h() {
        return this.f / 63.0F;
    }

    public void a(gi var1) {
        var1.a(this);
    }
}

