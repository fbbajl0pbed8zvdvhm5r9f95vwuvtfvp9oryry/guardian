import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class blg extends bli {
    public bmo a;

    public blg() {
        this(0, 0, 32, 32);
    }

    public blg(int var1, int var2, int var3, int var4) {
        this.r = var3;
        this.s = var4;
        this.a = new bmo(this, var1, var2);
        this.a.a(-3.0F, -6.0F, -3.0F, 6, 8, 6, 0.0F);
        this.a.a(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.a(var2, var3, var4, var5, var6, var7, var1);
        this.a.a(var7);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.a.g = var4 / (180.0F / (float)Math.PI);
        this.a.f = var5 / (180.0F / (float)Math.PI);
    }
}

