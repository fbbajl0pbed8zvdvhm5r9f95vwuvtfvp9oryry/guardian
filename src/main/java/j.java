import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.Callable;

public class j {
    private final b a;
    private final String b;
    private final List c = Lists.newArrayList();
    private StackTraceElement[] d = new StackTraceElement[0];

    public j(b var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    public static String a(double var0, double var2, double var4) {
        return String.format("%.2f,%.2f,%.2f - %s", var0, var2, var4, a(new cw(var0, var2, var4)));
    }

    public static String a(cw var0) {
        int var1 = var0.n();
        int var2 = var0.o();
        int var3 = var0.p();
        StringBuilder var4 = new StringBuilder();

        try {
            var4.append(String.format("World: (%d,%d,%d)", var1, var2, var3));
        } catch (Throwable var17) {
            var4.append("(Error finding world loc)");
        }

        var4.append(", ");

        try {
            int var5 = var1 >> 4;
            int var6 = var3 >> 4;
            int var7 = var1 & 15;
            int var8 = var2 >> 4;
            int var9 = var3 & 15;
            int var10 = var5 << 4;
            int var11 = var6 << 4;
            int var12 = (var5 + 1 << 4) - 1;
            int var13 = (var6 + 1 << 4) - 1;
            var4.append(
                String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", var7, var8, var9, var5, var6, var10, var11, var12, var13)
            );
        } catch (Throwable var16) {
            var4.append("(Error finding chunk loc)");
        }

        var4.append(", ");

        try {
            int var18 = var1 >> 9;
            int var19 = var3 >> 9;
            int var20 = var18 << 5;
            int var21 = var19 << 5;
            int var22 = (var18 + 1 << 5) - 1;
            int var23 = (var19 + 1 << 5) - 1;
            int var24 = var18 << 9;
            int var25 = var19 << 9;
            int var26 = (var18 + 1 << 9) - 1;
            int var14 = (var19 + 1 << 9) - 1;
            var4.append(
                String.format(
                    "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)",
                    var18,
                    var19,
                    var20,
                    var21,
                    var22,
                    var23,
                    var24,
                    var25,
                    var26,
                    var14
                )
            );
        } catch (Throwable var15) {
            var4.append("(Error finding world loc)");
        }

        return var4.toString();
    }

    public void a(String var1, Callable var2) {
        try {
            this.a(var1, var2.call());
        } catch (Throwable var4) {
            this.a(var1, var4);
        }
    }

    public void a(String var1, Object var2) {
        this.c.add(new n(var1, var2));
    }

    public void a(String var1, Throwable var2) {
        this.a(var1, (Object)var2);
    }

    public int a(int var1) {
        StackTraceElement[] var2 = Thread.currentThread().getStackTrace();
        if (var2.length <= 0) {
            return 0;
        }

        this.d = new StackTraceElement[var2.length - 3 - var1];
        System.arraycopy(var2, 3 + var1, this.d, 0, this.d.length);
        return this.d.length;
    }

    public boolean a(StackTraceElement var1, StackTraceElement var2) {
        if (this.d.length != 0 && var1 != null) {
            StackTraceElement var3 = this.d[0];
            if (var3.isNativeMethod() == var1.isNativeMethod()
                && var3.getClassName().equals(var1.getClassName())
                && var3.getFileName().equals(var1.getFileName())
                && var3.getMethodName().equals(var1.getMethodName())) {
                if (var2 != null != this.d.length > 1) {
                    return false;
                }

                if (var2 != null && !this.d[1].equals(var2)) {
                    return false;
                }

                this.d[0] = var1;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void b(int var1) {
        StackTraceElement[] var2 = new StackTraceElement[this.d.length - var1];
        System.arraycopy(this.d, 0, var2, 0, var2.length);
        this.d = var2;
    }

    public void a(StringBuilder var1) {
        var1.append("-- ").append(this.b).append(" --\n");
        var1.append("Details:");

        for (n var3 : this.c) {
            var1.append("\n\t");
            var1.append(var3.a());
            var1.append(": ");
            var1.append(var3.b());
        }

        if (this.d != null && this.d.length > 0) {
            var1.append("\nStacktrace:");

            for (StackTraceElement var5 : this.d) {
                var1.append("\n\tat ");
                var1.append(var5.toString());
            }
        }
    }

    public StackTraceElement[] a() {
        return this.d;
    }

    public static void a(j var0, cw var1, aju var2, int var3) {
        int var4 = aju.b(var2);
        var0.a("Block type", new k(var4, var2));
        var0.a("Block data value", new l(var3));
        var0.a("Block location", new m(var1));
    }
}

