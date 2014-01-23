import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class iv extends gf {
    private long a;
    private long b;

    public iv() {
    }

    public iv(long var1, long var3, boolean var5) {
        this.a = var1;
        this.b = var3;
        if (!var5) {
            this.b = -this.b;
            if (this.b == 0L) {
                this.b = -1L;
            }
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readLong();
        this.b = var1.readLong();
    }

    @Override
    public void b(fk var1) {
        var1.writeLong(this.a);
        var1.writeLong(this.b);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return String.format("time=%d,dtime=%d", this.a, this.b);
    }

    @Environment(EnvType.CLIENT)
    public long c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public long d() {
        return this.b;
    }
}

