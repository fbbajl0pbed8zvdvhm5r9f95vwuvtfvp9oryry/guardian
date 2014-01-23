import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;

public class axj extends axo {
    public aim a;
    public boolean b;
    public int c;
    public axd d;
    public List e;
    public List i = Lists.newArrayList();
    public List j = Lists.newArrayList();

    public axj() {
    }

    public axj(aim var1, int var2, Random var3, int var4, int var5, List var6, int var7) {
        super(null, 0, var3, var4, var5);
        this.a = var1;
        this.e = var6;
        this.c = var7;
        aif var8 = var1.a(new cw(var4, 0, var5), aif.ac);
        this.b = var8 == aif.q || var8 == aif.F;
    }

    public aim e() {
        return this.a;
    }
}

