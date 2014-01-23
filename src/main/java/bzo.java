import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzo extends bzp {
    public bzo(sr var1, sr var2) {
        super("player_death");
        if (var1 != null) {
            this.a("player", var1.b_());
        }

        if (var2 != null) {
            this.a("killer", var2.b_());
        }
    }
}

