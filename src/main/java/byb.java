import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class byb extends bya {
    private final xk k;
    private float l = 0.0F;

    public byb(xk var1) {
        super(new bwp("minecraft:minecart.base"));
        this.k = var1;
        this.g = true;
        this.h = 0;
    }

    @Override
    public void a() {
        if (this.k.K) {
            this.j = true;
        } else {
            this.d = (float)this.k.s;
            this.e = (float)this.k.t;
            this.f = (float)this.k.u;
            float var1 = py.a(this.k.v * this.k.v + this.k.x * this.k.x);
            if (var1 >= 0.01) {
                this.l = py.a(this.l + 0.0025F, 0.0F, 1.0F);
                this.b = 0.0F + py.a(var1, 0.0F, 0.5F) * 0.7F;
            } else {
                this.l = 0.0F;
                this.b = 0.0F;
            }
        }
    }
}

