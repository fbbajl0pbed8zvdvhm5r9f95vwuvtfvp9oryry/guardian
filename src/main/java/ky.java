import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ky extends gf {
    private long a;

    public ky() {
    }

    @Environment(EnvType.CLIENT)
    public ky(long var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readLong();
    }

    @Override
    public void b(fk var1) {
        var1.writeLong(this.a);
    }

    public void a(kx var1) {
        var1.a(this);
    }

    @Override
    public boolean a() {
        return true;
    }

    public long c() {
        return this.a;
    }
}

