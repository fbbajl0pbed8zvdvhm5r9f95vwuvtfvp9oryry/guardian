import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bux extends btn {
    private static final bwp n = new bwp("textures/entity/zombie/zombie.png");
    private static final bwp o = new bwp("textures/entity/zombie/zombie_villager.png");
    private bld p;
    private bmc q;
    protected bld j;
    protected bld k;
    protected bld l;
    protected bld m;
    private int r = 1;

    public bux() {
        super(new bmg(), 0.5F, 1.0F);
        this.p = this.a;
        this.j = new bmg(1.0F, true);
        this.k = new bmg(0.5F, true);
        this.q = new bmc();
        this.l = new bmc(1.0F, 0.0F, true);
        this.m = new bmc(0.5F, 0.0F, true);
        this.f = this.j;
        this.g = this.k;
    }

    protected int a(yr var1, int var2, float var3) {
        this.b(var1);
        return super.a(var1, var2, var3);
    }

    public void a(yr var1, double var2, double var4, double var6, float var8, float var9) {
        this.b(var1);
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(yr var1) {
        return var1.cc() ? o : n;
    }

    protected void a(yr var1, float var2) {
        this.b(var1);
        super.a(var1, var2);
    }

    private void b(yr var1) {
        if (var1.cc()) {
            this.h = this.q;
            this.f = this.l;
            this.g = this.m;
        } else {
            this.h = this.p;
            this.f = this.j;
            this.g = this.k;
        }

        this.a = (bld)this.h;
    }

    protected void a(yr var1, float var2, float var3, float var4) {
        if (var1.cd()) {
            var3 += (float)(Math.cos(var1.aa * 3.25) * Math.PI * 0.25);
        }

        super.a(var1, var2, var3, var4);
    }
}

