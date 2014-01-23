import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class blc extends bls {
    private final bmo b = new bmo(this, 32, 0);

    public blc() {
        super(0, 0, 64, 64);
        this.b.a(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.25F);
        this.b.a(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.b.a(var7);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.b.g = this.a.g;
        this.b.f = this.a.f;
    }
}

