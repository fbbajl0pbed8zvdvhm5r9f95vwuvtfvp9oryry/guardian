import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdu extends bdr {
    private final List k = Lists.newArrayList();

    public bdu(bby var1, int var2, int var3, int var4, int var5, int var6, bcu... var7) {
        super(var1, var2, var3, var4, var5, var6);
        this.i = false;

        for (byte var8 = 0; var8 < var7.length; var8 += 2) {
            bcu var9 = var7[var8];
            bcu var10 = var8 < var7.length - 1 ? var7[var8 + 1] : null;
            bdj var11 = this.a(var1, var2 / 2 - 155, 0, var9);
            bdj var12 = this.a(var1, var2 / 2 - 155 + 160, 0, var10);
            this.k.add(new bdv(var11, var12));
        }
    }

    private bdj a(bby var1, int var2, int var3, bcu var4) {
        if (var4 == null) {
            return null;
        }

        int var5 = var4.c();
        return var4.a() ? new bdx(var5, var2, var3, var4) : new bdt(var5, var2, var3, var4, var1.u.c(var4));
    }

    public bdv c(int var1) {
        return (bdv)this.k.get(var1);
    }

    @Override
    protected int b() {
        return this.k.size();
    }

    @Override
    public int c() {
        return 400;
    }

    @Override
    protected int d() {
        return super.d() + 32;
    }
}

