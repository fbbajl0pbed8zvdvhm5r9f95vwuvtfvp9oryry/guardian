import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class qa implements Comparable {
    public double a;
    public double b;
    public String c;

    public qa(String var1, double var2, double var4) {
        this.c = var1;
        this.a = var2;
        this.b = var4;
    }

    public int a(qa var1) {
        if (var1.a < this.a) {
            return -1;
        } else {
            return var1.a > this.a ? 1 : var1.c.compareTo(this.c);
        }
    }

    @Environment(EnvType.CLIENT)
    public int a() {
        return (this.c.hashCode() & 11184810) + 4473924;
    }
}

