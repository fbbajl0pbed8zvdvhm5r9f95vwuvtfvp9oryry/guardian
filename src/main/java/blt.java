import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class blt extends bmg {
    public blt() {
        this(0.0F);
    }

    public blt(float var1) {
        super(var1, 0.0F, 64, 32);
        this.f = new bmo(this, 40, 16);
        this.f.a(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.f.a(-5.0F, 2.0F, 0.0F);
        this.g = new bmo(this, 40, 16);
        this.g.i = true;
        this.g.a(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.g.a(5.0F, 2.0F, 0.0F);
        this.h = new bmo(this, 0, 16);
        this.h.a(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
        this.h.a(-2.0F, 12.0F, 0.0F);
        this.i = new bmo(this, 0, 16);
        this.i.i = true;
        this.i.a(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
        this.i.a(2.0F, 12.0F, 0.0F);
    }

    @Override
    public void a(sr var1, float var2, float var3, float var4) {
        this.m = ((ym)var1).cc() == 1;
        super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
    }
}

