import java.util.Comparator;

public class vp implements Comparator {
    private final ru a;

    public vp(ru var1) {
        this.a = var1;
    }

    public int a(ru var1, ru var2) {
        double var3 = this.a.f(var1);
        double var5 = this.a.f(var2);
        if (var3 < var5) {
            return -1;
        } else {
            return var3 > var5 ? 1 : 0;
        }
    }
}

