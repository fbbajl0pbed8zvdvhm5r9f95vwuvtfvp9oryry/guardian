import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class pb implements pd {
    @Environment(EnvType.CLIENT)
    @Override
    public String a(int var1) {
        double var2 = var1 / 100.0;
        double var4 = var2 / 1000.0;
        if (var4 > 0.5) {
            return oy.n().format(var4) + " km";
        } else {
            return var2 > 0.5 ? oy.n().format(var2) + " m" : var1 + " cm";
        }
    }
}

