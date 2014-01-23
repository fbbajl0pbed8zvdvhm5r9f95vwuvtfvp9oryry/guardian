import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jr extends jq {
    public jr() {
        this.h = true;
    }

    @Environment(EnvType.CLIENT)
    public jr(double var1, double var3, double var5, double var7, boolean var9) {
        this.a = var1;
        this.b = var3;
        this.d = var5;
        this.c = var7;
        this.g = var9;
        this.h = true;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readDouble();
        this.b = var1.readDouble();
        this.d = var1.readDouble();
        this.c = var1.readDouble();
        super.a(var1);
    }

    @Override
    public void b(fk var1) {
        var1.writeDouble(this.a);
        var1.writeDouble(this.b);
        var1.writeDouble(this.d);
        var1.writeDouble(this.c);
        super.b(var1);
    }
}

