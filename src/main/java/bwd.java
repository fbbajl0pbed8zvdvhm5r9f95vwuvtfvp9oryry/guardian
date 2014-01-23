import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwd extends bvv {
    private double i;
    private double j;

    public bwd(String var1) {
        super(var1);
    }

    @Override
    public void j() {
        if (!this.a.isEmpty()) {
            bby var1 = bby.B();
            double var2 = 0.0;
            if (var1.f != null && var1.h != null) {
                float var4 = var1.f.c(1.0F);
                var2 = var4;
                if (!var1.f.s.d()) {
                    var2 = Math.random();
                }
            }

            double var7 = var2 - this.i;

            while (var7 < -0.5) {
                var7++;
            }

            while (var7 >= 0.5) {
                var7--;
            }

            if (var7 < -1.0) {
                var7 = -1.0;
            }

            if (var7 > 1.0) {
                var7 = 1.0;
            }

            this.j += var7 * 0.1;
            this.j *= 0.8;
            this.i = this.i + this.j;
            int var6 = (int)((this.i + 1.0) * this.a.size()) % this.a.size();

            while (var6 < 0) {
                var6 = (var6 + this.a.size()) % this.a.size();
            }

            if (var6 != this.g) {
                this.g = var6;
                bwa.a((int[][])this.a.get(this.g), this.e, this.f, this.c, this.d, false, false);
            }
        }
    }
}

