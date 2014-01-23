import java.util.List;
import java.util.Random;

public class avp extends awu {
    public avp() {
    }

    public avp(ahn var1, Random var2, int var3, int var4) {
        super(var3, var4);
        avq.b();
        awg var5 = new awg(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.a.add(var5);
        var5.a(var5, this.a, var2);
        List var6 = var5.c;

        while (!var6.isEmpty()) {
            int var7 = var2.nextInt(var6.size());
            awr var8 = (awr)var6.remove(var7);
            var8.a(var5, this.a, var2);
        }

        this.c();
        this.a(var1, var2, 10);
    }
}

