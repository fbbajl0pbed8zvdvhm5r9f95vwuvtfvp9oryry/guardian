import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzm extends bzp {
    public bzm(os var1) {
        super("achievement");
        this.a("achievement_id", var1.e);
        this.a("achievement_name", var1.e().c());
        this.a("achievement_description", var1.f());
        this.a("Achievement '" + var1.e().c() + "' obtained!");
    }
}

