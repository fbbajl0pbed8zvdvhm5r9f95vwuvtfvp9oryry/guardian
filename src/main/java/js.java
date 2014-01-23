import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class js extends jq {
    public js() {
        this.h = true;
        this.i = true;
    }

    @Environment(EnvType.CLIENT)
    public js(double var1, double var3, double var5, double var7, float var9, float var10, boolean var11) {
        this.a = var1;
        this.b = var3;
        this.d = var5;
        this.c = var7;
        this.e = var9;
        this.f = var10;
        this.g = var11;
        this.i = true;
        this.h = true;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readDouble();
        this.b = var1.readDouble();
        this.d = var1.readDouble();
        this.c = var1.readDouble();
        this.e = var1.readFloat();
        this.f = var1.readFloat();
        super.a(var1);
    }

    @Override
    public void b(fk var1) {
        var1.writeDouble(this.a);
        var1.writeDouble(this.b);
        var1.writeDouble(this.d);
        var1.writeDouble(this.c);
        var1.writeFloat(this.e);
        var1.writeFloat(this.f);
        super.b(var1);
    }
}

