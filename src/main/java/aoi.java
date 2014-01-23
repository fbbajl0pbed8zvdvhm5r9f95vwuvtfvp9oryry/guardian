import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoi extends amb {
    public aoi() {
        super("slime", ayc.B, false);
        this.a(ace.c);
        this.K = 0.8F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.d;
    }

    @Override
    public int b() {
        return 42;
    }

    @Override
    public void a(ahn var1, cw var2, ru var3, float var4) {
        var3.e(var4, 0.0F);
    }

    @Override
    public void a(ahn var1, ru var2) {
        if (var2.w < 0.0) {
            var2.w = -var2.w;
        }
    }

    @Override
    public void b(ahn var1, cw var2, ru var3) {
        if (Math.abs(var3.w) < 0.1) {
            double var4 = 0.4 + Math.abs(var3.w) * 0.2;
            var3.v *= var4;
            var3.x *= var4;
        }

        super.b(var1, var2, var3);
    }
}

