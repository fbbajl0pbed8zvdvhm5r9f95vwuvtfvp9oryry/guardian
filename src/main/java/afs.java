import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;

public class afs implements afq {
    private final ado a;
    private final List b;

    public afs(ado var1, List var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public ado b() {
        return this.a;
    }

    @Override
    public boolean a(aao var1, ahn var2) {
        ArrayList var3 = Lists.newArrayList(this.b);

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 3; var5++) {
                ado var6 = var1.c(var5, var4);
                if (var6 != null) {
                    boolean var7 = false;

                    for (ado var9 : var3) {
                        if (var6.b() == var9.b() && (var9.k() == 32767 || var6.k() == var9.k())) {
                            var7 = true;
                            var3.remove(var9);
                            break;
                        }
                    }

                    if (!var7) {
                        return false;
                    }
                }
            }
        }

        return var3.isEmpty();
    }

    @Override
    public ado a(aao var1) {
        return this.a.m();
    }

    @Override
    public int a() {
        return this.b.size();
    }
}

