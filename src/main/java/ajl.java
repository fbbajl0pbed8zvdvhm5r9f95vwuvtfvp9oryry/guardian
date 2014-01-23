import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ajl extends aju {
    protected ajl() {
        super(ayc.a);
    }

    @Override
    public int b() {
        return -1;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean a(int var1, boolean var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (var1.s.j() && var3.nextInt(8) > var2.o()) {
            var1.a("depthsuspend", var2.n() + var3.nextFloat(), var2.o() + var3.nextFloat(), var2.p() + var3.nextFloat(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
    }
}

