import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jz extends gf {
    private float a;
    private float b;
    private boolean c;
    private boolean d;

    public jz() {
    }

    @Environment(EnvType.CLIENT)
    public jz(float var1, float var2, boolean var3, boolean var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readFloat();
        this.b = var1.readFloat();
        byte var2 = var1.readByte();
        this.c = (var2 & 1) > 0;
        this.d = (var2 & 2) > 0;
    }

    @Override
    public void b(fk var1) {
        var1.writeFloat(this.a);
        var1.writeFloat(this.b);
        byte var2 = 0;
        if (this.c) {
            var2 = (byte)(var2 | 1);
        }

        if (this.d) {
            var2 = (byte)(var2 | 2);
        }

        var1.writeByte(var2);
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public float c() {
        return this.a;
    }

    public float d() {
        return this.b;
    }

    public boolean e() {
        return this.c;
    }

    public boolean f() {
        return this.d;
    }
}

