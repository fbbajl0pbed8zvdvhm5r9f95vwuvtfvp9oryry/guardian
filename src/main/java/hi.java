import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hi extends gf {
    private double a;
    private double b;
    private double c;
    private float d;
    private List e;
    private float f;
    private float g;
    private float h;

    public hi() {
    }

    public hi(double var1, double var3, double var5, float var7, List var8, bbg var9) {
        this.a = var1;
        this.b = var3;
        this.c = var5;
        this.d = var7;
        this.e = Lists.newArrayList(var8);
        if (var9 != null) {
            this.f = (float)var9.a;
            this.g = (float)var9.b;
            this.h = (float)var9.c;
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readFloat();
        this.b = var1.readFloat();
        this.c = var1.readFloat();
        this.d = var1.readFloat();
        int var2 = var1.readInt();
        this.e = Lists.newArrayListWithCapacity(var2);
        int var3 = (int)this.a;
        int var4 = (int)this.b;
        int var5 = (int)this.c;

        for (int var6 = 0; var6 < var2; var6++) {
            int var7 = var1.readByte() + var3;
            int var8 = var1.readByte() + var4;
            int var9 = var1.readByte() + var5;
            this.e.add(new cw(var7, var8, var9));
        }

        this.f = var1.readFloat();
        this.g = var1.readFloat();
        this.h = var1.readFloat();
    }

    @Override
    public void b(fk var1) {
        var1.writeFloat((float)this.a);
        var1.writeFloat((float)this.b);
        var1.writeFloat((float)this.c);
        var1.writeFloat(this.d);
        var1.writeInt(this.e.size());
        int var2 = (int)this.a;
        int var3 = (int)this.b;
        int var4 = (int)this.c;

        for (cw var6 : this.e) {
            int var7 = var6.n() - var2;
            int var8 = var6.o() - var3;
            int var9 = var6.p() - var4;
            var1.writeByte(var7);
            var1.writeByte(var8);
            var1.writeByte(var9);
        }

        var1.writeFloat(this.f);
        var1.writeFloat(this.g);
        var1.writeFloat(this.h);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public float c() {
        return this.f;
    }

    @Environment(EnvType.CLIENT)
    public float d() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public float e() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public double f() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public double g() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public double h() {
        return this.c;
    }

    @Environment(EnvType.CLIENT)
    public float i() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public List j() {
        return this.e;
    }
}

