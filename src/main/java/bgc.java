import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class bgc extends bdr {
    private final bgg k;
    private final bby l;
    private final bds[] m;
    private int n = 0;

    public bgc(bgg var1, bby var2) {
        super(var2, var1.l, var1.m, 63, var1.m - 32, 20);
        this.k = var1;
        this.l = var2;
        bbv[] var3 = ArrayUtils.clone(var2.u.as);
        this.m = new bds[var3.length + bbv.c().size()];
        Arrays.sort(var3);
        int var4 = 0;
        String var5 = null;

        for (bbv var9 : var3) {
            String var10 = var9.e();
            if (!var10.equals(var5)) {
                var5 = var10;
                this.m[var4++] = new bge(this, var10);
            }

            int var11 = var2.l.a(bxe.a(var9.g()));
            if (var11 > this.n) {
                this.n = var11;
            }

            this.m[var4++] = new bgf(this, var9, null);
        }
    }

    @Override
    protected int b() {
        return this.m.length;
    }

    @Override
    public bds b(int var1) {
        return this.m[var1];
    }

    @Override
    protected int d() {
        return super.d() + 15;
    }

    @Override
    public int c() {
        return super.c() + 32;
    }
}

