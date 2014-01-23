import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ams extends ajo {
    protected ams() {
        super(ayc.e);
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqj();
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, var5);
        int var6 = 15 + var1.r.nextInt(15) + var1.r.nextInt(15);
        this.c(var1, var2, var6);
    }

    @Override
    public boolean c() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.d(0);
    }
}

