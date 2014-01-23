import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class pc implements pd {
    @Environment(EnvType.CLIENT)
    @Override
    public String a(int var1) {
        return oy.n().format(var1 * 0.1);
    }
}

