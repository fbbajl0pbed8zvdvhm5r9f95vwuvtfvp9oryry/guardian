import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class iq extends gf {
    private float a;
    private int b;
    private float c;

    public iq() {
    }

    public iq(float var1, int var2, float var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readFloat();
        this.b = var1.b();
        this.c = var1.readFloat();
    }

    @Override
    public void b(fk var1) {
        var1.writeFloat(this.a);
        var1.b(this.b);
        var1.writeFloat(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public float c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public float e() {
        return this.c;
    }
}

