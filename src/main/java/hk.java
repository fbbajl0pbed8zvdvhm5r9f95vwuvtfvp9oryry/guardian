import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hk extends gf {
    private int a;

    public hk() {
    }

    public hk(int var1) {
        this.a = var1;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readInt();
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a);
    }

    @Override
    public boolean a() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }
}

