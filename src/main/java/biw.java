import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class biw implements Comparator {
    private final String b;

    private biw(biu var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    public int a(car var1, car var2) {
        if (var1.e.equals(var2.e)) {
            if (var1.a < var2.a) {
                return 1;
            } else {
                return var1.a > var2.a ? -1 : 0;
            }
        } else {
            if (var1.e.equals(this.b)) {
                return -1;
            }

            if (var2.e.equals(this.b)) {
                return 1;
            }

            if (var1.d.equals("CLOSED") || var2.d.equals("CLOSED")) {
                if (var1.d.equals("CLOSED")) {
                    return 1;
                }

                if (var2.d.equals("CLOSED")) {
                    return 0;
                }
            }

            if (var1.a < var2.a) {
                return 1;
            } else {
                return var1.a > var2.a ? -1 : 0;
            }
        }
    }
}

