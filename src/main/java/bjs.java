import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjs extends bdr {
    private final bjn k;
    private final List l = Lists.newArrayList();
    private final List m = Lists.newArrayList();
    private final bds n = new bjo();
    private int o = -1;

    public bjs(bjn var1, bby var2, int var3, int var4, int var5, int var6, int var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.k = var1;
    }

    @Override
    public bds b(int var1) {
        if (var1 < this.l.size()) {
            return (bds)this.l.get(var1);
        }

        var1 -= this.l.size();
        return var1 == 0 ? this.n : (bds)this.m.get(--var1);
    }

    @Override
    protected int b() {
        return this.l.size() + 1 + this.m.size();
    }

    public void c(int var1) {
        this.o = var1;
    }

    @Override
    protected boolean a(int var1) {
        return var1 == this.o;
    }

    public int k() {
        return this.o;
    }

    public void a(bne var1) {
        this.l.clear();

        for (int var2 = 0; var2 < var1.c(); var2++) {
            this.l.add(new bjq(this.k, var1.a(var2)));
        }
    }

    public void a(List var1) {
        this.m.clear();

        for (byr var3 : var1) {
            this.m.add(new bjp(this.k, var3));
        }
    }

    @Override
    protected int d() {
        return super.d() + 30;
    }

    @Override
    public int c() {
        return super.c() + 85;
    }
}

