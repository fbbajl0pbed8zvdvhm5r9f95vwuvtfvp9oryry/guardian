import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bpg implements Comparator {
    int a;
    int b;

    public bpg(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    public int a(bps var1, bps var2) {
        int var3 = var1.a - this.a;
        int var4 = var1.c - this.b;
        int var5 = var2.a - this.a;
        int var6 = var2.c - this.b;
        int var7 = var3 * var3 + var4 * var4;
        int var8 = var5 * var5 + var6 * var6;
        return ComparisonChain.start().compare(var8, var7).result();
    }
}

