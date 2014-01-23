import java.util.List;

public class anm extends ajp {
    private ann a;

    protected anm(String var1, ayc var2, ann var3) {
        super(var1, var2);
        this.a = var3;
    }

    @Override
    protected int d(int var1) {
        return var1 > 0 ? 1 : 0;
    }

    @Override
    protected int c(int var1) {
        return var1 == 1 ? 15 : 0;
    }

    @Override
    protected int d(ahn var1, cw var2) {
        List var3 = null;
        if (this.a == ann.a) {
            var3 = var1.b(null, this.a(var2));
        }

        if (this.a == ann.b) {
            var3 = var1.a(sr.class, this.a(var2));
        }

        if (this.a == ann.c) {
            var3 = var1.a(zh.class, this.a(var2));
        }

        if (var3 != null && !var3.isEmpty()) {
            for (ru var5 : var3) {
                if (!var5.az()) {
                    return 15;
                }
            }
        }

        return 0;
    }
}

