import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum bia {
    a("Warning!", 16711680),
    b("Info!", 8226750);

    public final int c;
    public final String d;

    bia(String var3, int var4) {
        this.d = var3;
        this.c = var4;
    }
}

