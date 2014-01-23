import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aye {
    public static final aye[] a = new aye[64];
    public static final aye b = new aye(0, 0);
    public static final aye c = new aye(1, 8368696);
    public static final aye d = new aye(2, 16247203);
    public static final aye e = new aye(3, 10987431);
    public static final aye f = new aye(4, 16711680);
    public static final aye g = new aye(5, 10526975);
    public static final aye h = new aye(6, 10987431);
    public static final aye i = new aye(7, 31744);
    public static final aye j = new aye(8, 16777215);
    public static final aye k = new aye(9, 10791096);
    public static final aye l = new aye(10, 12020271);
    public static final aye m = new aye(11, 7368816);
    public static final aye n = new aye(12, 4210943);
    public static final aye o = new aye(13, 6837042);
    public static final aye p = new aye(14, 16776437);
    public static final aye q = new aye(15, 14188339);
    public static final aye r = new aye(16, 11685080);
    public static final aye s = new aye(17, 6724056);
    public static final aye t = new aye(18, 15066419);
    public static final aye u = new aye(19, 8375321);
    public static final aye v = new aye(20, 15892389);
    public static final aye w = new aye(21, 5000268);
    public static final aye x = new aye(22, 10066329);
    public static final aye y = new aye(23, 5013401);
    public static final aye z = new aye(24, 8339378);
    public static final aye A = new aye(25, 3361970);
    public static final aye B = new aye(26, 6704179);
    public static final aye C = new aye(27, 6717235);
    public static final aye D = new aye(28, 10040115);
    public static final aye E = new aye(29, 1644825);
    public static final aye F = new aye(30, 16445005);
    public static final aye G = new aye(31, 6085589);
    public static final aye H = new aye(32, 4882687);
    public static final aye I = new aye(33, 55610);
    public static final aye J = new aye(34, 1381407);
    public static final aye K = new aye(35, 7340544);
    public final int L;
    public final int M;

    private aye(int var1, int var2) {
        if (var1 >= 0 && var1 <= 63) {
            this.M = var1;
            this.L = var2;
            a[var1] = this;
        } else {
            throw new IndexOutOfBoundsException("Map colour ID must be between 0 and 63 (inclusive)");
        }
    }

    public static aye a(int var0) {
        switch (ako.c(var0)) {
            case 0:
                return E;
            case 1:
                return D;
            case 2:
                return C;
            case 3:
                return B;
            case 4:
                return A;
            case 5:
                return z;
            case 6:
                return y;
            case 7:
                return x;
            case 8:
                return w;
            case 9:
                return v;
            case 10:
                return u;
            case 11:
                return t;
            case 12:
                return s;
            case 13:
                return r;
            case 14:
                return q;
            case 15:
                return j;
            default:
                return b;
        }
    }

    @Environment(EnvType.CLIENT)
    public int b(int var1) {
        short var2 = 220;
        if (var1 == 3) {
            var2 = 135;
        }

        if (var1 == 2) {
            var2 = 255;
        }

        if (var1 == 1) {
            var2 = 220;
        }

        if (var1 == 0) {
            var2 = 180;
        }

        int var3 = (this.L >> 16 & 0xFF) * var2 / 255;
        int var4 = (this.L >> 8 & 0xFF) * var2 / 255;
        int var5 = (this.L & 0xFF) * var2 / 255;
        return 0xFF000000 | var3 << 16 | var4 << 8 | var5;
    }
}

