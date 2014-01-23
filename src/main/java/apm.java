import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apm extends ama {
    public static final String[] b = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};

    public apm(boolean var1) {
        super(var1, ayc.d);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return ajz.f.a(var1, var2 & 7);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.bx);
    }

    @Override
    protected ado i(int var1) {
        return new ado(adm.a(ajz.bx), 2, var1 & 7);
    }

    @Override
    public String b(int var1) {
        if (var1 < 0 || var1 >= b.length) {
            var1 = 0;
        }

        return super.a() + "." + b[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        if (var1 != adm.a(ajz.bw)) {
            for (int var4 = 0; var4 < b.length; var4++) {
                var3.add(new ado(var1, 1, var4));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

