import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
enum bcv {
    bcv(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
    }

    @Override
    protected float f(float var1) {
        return py.b((int)var1);
    }
}

