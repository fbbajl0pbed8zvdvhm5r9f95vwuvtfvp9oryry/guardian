import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class nt implements kg {
    private final MinecraftServer a;
    private final fa b;

    public nt(MinecraftServer var1, fa var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(kf var1) {
        this.b.a(var1.c());
    }

    @Override
    public void a(fv var1) {
    }

    @Override
    public void a(ff var1, ff var2) {
        Validate.validState(var2 == ff.d || var2 == ff.c, "Unexpected protocol " + var2);
        switch (var2) {
            case d:
                this.b.a(new og(this.a, this.b));
            default:
                return;
            case c:
                throw new UnsupportedOperationException("NYI");
        }
    }

    @Override
    public void a() {
    }
}

