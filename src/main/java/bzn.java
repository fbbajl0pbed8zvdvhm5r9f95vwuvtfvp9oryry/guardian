import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzn extends bzp {
    public bzn(sr var1, sr var2) {
        super("player_combat");
        this.a("player", var1.b_());
        if (var2 != null) {
            this.a("primary_opponent", var2.b_());
        }

        if (var2 != null) {
            this.a("Combat between " + var1.b_() + " and " + var2.b_());
        } else {
            this.a("Combat between " + var1.b_() + " and others");
        }
    }
}

