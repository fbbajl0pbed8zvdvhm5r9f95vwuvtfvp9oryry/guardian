import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class iu extends gf {
    private cw a;

    public iu() {
    }

    public iu(cw var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public boolean a() {
        return false;
    }

    @Override
    public String b() {
        return String.format("pos=" + this.a);
    }

    @Environment(EnvType.CLIENT)
    public cw c() {
        return this.a;
    }
}

