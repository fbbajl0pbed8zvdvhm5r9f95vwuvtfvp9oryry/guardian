import java.util.Collection;
import java.util.Random;

public class qm {
    public static int a(Collection var0) {
        int var1 = 0;

        for (qn var3 : var0) {
            var1 += var3.a;
        }

        return var1;
    }

    public static qn a(Random var0, Collection var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (qn var5 : var1) {
            var3 -= var5.a;
            if (var3 < 0) {
                return var5;
            }
        }

        return null;
    }

    public static qn a(Random var0, Collection var1) {
        return a(var0, var1, a(var1));
    }

    public static int a(qn[] var0) {
        int var1 = 0;

        for (qn var5 : var0) {
            var1 += var5.a;
        }

        return var1;
    }

    public static qn a(Random var0, qn[] var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (qn var7 : var1) {
            var3 -= var7.a;
            if (var3 < 0) {
                return var7;
            }
        }

        return null;
    }

    public static qn a(Random var0, qn[] var1) {
        return a(var0, var1, a(var1));
    }
}

