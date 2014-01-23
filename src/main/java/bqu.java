import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqu extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((all)var1, var2);
    }

    private boolean a(all var1, cw var2) {
        int var3 = this.a.g(var2);
        de var4 = de.b(var3 & 3);
        if (var4 == de.d) {
            this.r = 3;
        } else if (var4 == de.f) {
            this.r = 1;
        } else if (var4 == de.e) {
            this.r = 2;
        }

        if (!all.b(var3)) {
            this.a(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.c(var1, var2);
            this.r = 0;
            return true;
        } else {
            this.e = true;
            this.a(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.c(var1, var2);
            this.a(var1.h());
            this.a(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
            this.c(var1, var2);
            this.e = false;
            this.a();
            this.r = 0;
            return true;
        }
    }
}

