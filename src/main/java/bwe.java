import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwe extends bvv {
    public double i;
    public double j;

    public bwe(String var1) {
        super(var1);
    }

    @Override
    public void j() {
        bby var1 = bby.B();
        if (var1.f != null && var1.h != null) {
            this.a(var1.f, var1.h.s, var1.h.u, var1.h.y, false, false);
        } else {
            this.a(null, 0.0, 0.0, 0.0, true, false);
        }
    }

    public void a(ahn var1, double var2, double var4, double var6, boolean var8, boolean var9) {
        if (!this.a.isEmpty()) {
            double var10 = 0.0;
            if (var1 != null && !var8) {
                cw var12 = var1.L();
                double var13 = var12.n() - var2;
                double var15 = var12.p() - var4;
                var6 %= 360.0;
                var10 = -((var6 - 90.0) * Math.PI / 180.0 - Math.atan2(var15, var13));
                if (!var1.s.d()) {
                    var10 = Math.random() * (float) Math.PI * 2.0;
                }
            }

            if (var9) {
                this.i = var10;
            } else {
                double var18 = var10 - this.i;

                while (var18 < -Math.PI) {
                    var18 += Math.PI * 2;
                }

                while (var18 >= Math.PI) {
                    var18 -= Math.PI * 2;
                }

                if (var18 < -1.0) {
                    var18 = -1.0;
                }

                if (var18 > 1.0) {
                    var18 = 1.0;
                }

                this.j += var18 * 0.1;
                this.j *= 0.8;
                this.i = this.i + this.j;
            }

            int var19 = (int)((this.i / (Math.PI * 2) + 1.0) * this.a.size()) % this.a.size();

            while (var19 < 0) {
                var19 = (var19 + this.a.size()) % this.a.size();
            }

            if (var19 != this.g) {
                this.g = var19;
                bwa.a((int[][])this.a.get(this.g), this.e, this.f, this.c, this.d, false, false);
            }
        }
    }
}

