import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ik extends gf {
    private int a;
    private String b;

    public ik() {
    }

    public ik(int var1, bbh var2) {
        this.a = var1;
        if (var2 == null) {
            this.b = "";
        } else {
            this.b = var2.b();
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
        this.b = var1.c(16);
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.a(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public String d() {
        return this.b;
    }
}

