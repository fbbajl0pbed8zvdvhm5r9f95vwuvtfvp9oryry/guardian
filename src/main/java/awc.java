import java.util.List;
import java.util.Random;

public class awc extends avx {
    @Override
    public void a(awr var1, List var2, Random var3) {
        if (this.g != de.c && this.g != de.f) {
            this.b((awg)var1, var2, var3, 1, 1);
        } else {
            this.c((awg)var1, var2, var3, 1, 1);
        }
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 4, 4, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 1, 0);
        if (this.g != de.c && this.g != de.f) {
            this.a(var1, var3, 0, 1, 1, 0, 3, 3, ajz.a, ajz.a, false);
        } else {
            this.a(var1, var3, 4, 1, 1, 4, 3, 3, ajz.a, ajz.a, false);
        }

        return true;
    }
}

