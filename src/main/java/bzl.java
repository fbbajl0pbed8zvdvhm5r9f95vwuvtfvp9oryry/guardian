import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzl implements bzk {
    private final byy a;
    private final int b;

    bzl(byy var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public int a() {
        return this.b;
    }

    public byy b() {
        return new byy(this.a);
    }
}

