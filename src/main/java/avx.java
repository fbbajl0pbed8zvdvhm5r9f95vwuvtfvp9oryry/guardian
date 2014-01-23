import java.util.List;
import java.util.Random;

public class avx extends awj {
    public avx() {
    }

    public avx(int var1, Random var2, atz var3, de var4) {
        super(var1);
        this.g = var4;
        this.d = this.a(var2);
        this.f = var3;
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        if (this.g != de.c && this.g != de.f) {
            this.c((awg)var1, var2, var3, 1, 1);
        } else {
            this.b((awg)var1, var2, var3, 1, 1);
        }
    }

    public static avx a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        atz var7 = atz.a(var2, var3, var4, -1, -1, 0, 5, 5, 5, var5);
        return a(var7) && awr.a(var0, var7) == null ? new avx(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.a(var1, var3)) {
            return false;
        }

        this.a(var1, var3, 0, 0, 0, 4, 4, 4, true, var2, avq.c());
        this.a(var1, var2, var3, this.d, 1, 1, 0);
        if (this.g != de.c && this.g != de.f) {
            this.a(var1, var3, 4, 1, 1, 4, 3, 3, ajz.a, ajz.a, false);
        } else {
            this.a(var1, var3, 0, 1, 1, 0, 3, 3, ajz.a, ajz.a, false);
        }

        return true;
    }
}

