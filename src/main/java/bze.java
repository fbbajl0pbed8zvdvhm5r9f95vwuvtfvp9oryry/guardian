import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bze implements bzk {
    private final List a = Lists.newArrayList();
    private final Random b = new Random();
    private final bwp c;
    private final bye d;
    private double e;
    private double f;

    public bze(bwp var1, double var2, double var4, bye var6) {
        this.c = var1;
        this.f = var4;
        this.e = var2;
        this.d = var6;
    }

    @Override
    public int a() {
        int var1 = 0;

        for (bzk var3 : this.a) {
            var1 += var3.a();
        }

        return var1;
    }

    public byy b() {
        int var1 = this.a();
        if (!this.a.isEmpty() && var1 != 0) {
            int var2 = this.b.nextInt(var1);

            for (bzk var4 : this.a) {
                var2 -= var4.a();
                if (var2 < 0) {
                    byy var5 = (byy)var4.g();
                    var5.a(var5.b() * this.e);
                    var5.b(var5.c() * this.f);
                    return var5;
                }
            }

            return bzf.a;
        } else {
            return bzf.a;
        }
    }

    public void a(bzk var1) {
        this.a.add(var1);
    }

    public bwp c() {
        return this.c;
    }

    public bye d() {
        return this.d;
    }
}

