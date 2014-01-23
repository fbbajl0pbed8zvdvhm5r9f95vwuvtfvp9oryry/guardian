import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jt extends jq {
    public jt() {
        this.i = true;
    }

    @Environment(EnvType.CLIENT)
    public jt(float var1, float var2, boolean var3) {
        this.e = var1;
        this.f = var2;
        this.g = var3;
        this.i = true;
    }

    @Override
    public void a(fk var1) {
        this.e = var1.readFloat();
        this.f = var1.readFloat();
        super.a(var1);
    }

    @Override
    public void b(fk var1) {
        var1.writeFloat(this.e);
        var1.writeFloat(this.f);
        super.b(var1);
    }
}

