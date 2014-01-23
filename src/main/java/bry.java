import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bry extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        int var3 = this.a.g(var2);
        int var4 = var3 & 12;
        if (var4 == 4) {
            this.n = 1;
            this.o = 1;
            this.r = 1;
            this.s = 1;
        } else if (var4 == 8) {
            this.p = 1;
            this.q = 1;
        }

        boolean var5 = this.c(var1, var2);
        this.p = 0;
        this.n = 0;
        this.o = 0;
        this.q = 0;
        this.r = 0;
        this.s = 0;
        return var5;
    }
}

