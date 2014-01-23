import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class byc extends bya {
    private final zh k;
    private final xk l;

    public byc(zh var1, xk var2) {
        super(new bwp("minecraft:minecart.inside"));
        this.k = var1;
        this.l = var2;
        this.i = byk.a;
        this.g = true;
        this.h = 0;
    }

    @Override
    public void a() {
        if (!this.l.K && this.k.an() && this.k.m == this.l) {
            float var1 = py.a(this.l.v * this.l.v + this.l.x * this.l.x);
            if (var1 >= 0.01) {
                this.b = 0.0F + py.a(var1, 0.0F, 1.0F) * 0.75F;
            } else {
                this.b = 0.0F;
            }
        } else {
            this.j = true;
        }
    }
}

