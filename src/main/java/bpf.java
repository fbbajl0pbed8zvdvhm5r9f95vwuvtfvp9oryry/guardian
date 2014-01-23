import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bpf implements Comparator {
    private double a;
    private double b;
    private double c;

    public bpf(ru var1) {
        this.a = -var1.s;
        this.b = -var1.t;
        this.c = -var1.u;
    }

    public int a(bpd var1, bpd var2) {
        double var3 = var1.n + this.a;
        double var5 = var1.o + this.b;
        double var7 = var1.p + this.c;
        double var9 = var2.n + this.a;
        double var11 = var2.o + this.b;
        double var13 = var2.p + this.c;
        return (int)((var3 * var3 + var5 * var5 + var7 * var7 - (var9 * var9 + var11 * var11 + var13 * var13)) * 1024.0);
    }
}

