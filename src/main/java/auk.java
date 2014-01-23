import java.util.List;
import java.util.Random;

public class auk extends awu {
    public auk() {
    }

    public auk(ahn var1, Random var2, int var3, int var4) {
        super(var3, var4);
        ave var5 = new ave(var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.a.add(var5);
        var5.a(var5, this.a, var2);
        List var6 = var5.e;

        while (!var6.isEmpty()) {
            int var7 = var2.nextInt(var6.size());
            awr var8 = (awr)var6.remove(var7);
            var8.a(var5, this.a, var2);
        }

        this.c();
        this.a(var1, var2, 48, 70);
    }
}

