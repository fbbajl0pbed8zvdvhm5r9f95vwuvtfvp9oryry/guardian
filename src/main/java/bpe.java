import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bpe implements Comparator {
    private sr a;

    public bpe(sr var1) {
        this.a = var1;
    }

    public int a(bpd var1, bpd var2) {
        if (var1.l && !var2.l) {
            return 1;
        } else if (var2.l && !var1.l) {
            return -1;
        } else {
            double var3 = var1.a((ru)this.a);
            double var5 = var2.a((ru)this.a);
            if (var3 < var5) {
                return 1;
            } else if (var3 > var5) {
                return -1;
            } else {
                return var1.s < var2.s ? 1 : -1;
            }
        }
    }
}

