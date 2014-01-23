import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum byk {
    a(0),
    b(2);

    private final int c;

    byk(int var3) {
        this.c = var3;
    }

    public int a() {
        return this.c;
    }
}

