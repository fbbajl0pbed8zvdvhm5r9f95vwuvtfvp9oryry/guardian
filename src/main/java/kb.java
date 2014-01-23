import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kb extends gf {
    private int a;
    private ado b;

    public kb() {
    }

    @Environment(EnvType.CLIENT)
    public kb(int var1, ado var2) {
        this.a = var1;
        this.b = var2 != null ? var2.m() : null;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readShort();
        this.b = var1.e();
    }

    @Override
    public void b(fk var1) {
        var1.writeShort(this.a);
        var1.a(this.b);
    }

    public int c() {
        return this.a;
    }

    public ado d() {
        return this.b;
    }
}

