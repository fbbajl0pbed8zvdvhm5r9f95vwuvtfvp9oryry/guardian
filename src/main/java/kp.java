import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSource;

@Environment(EnvType.SERVER)
public class kp {
    public final String a;
    public final CommandSource b;

    public kp(String var1, CommandSource var2) {
        this.a = var1;
        this.b = var2;
    }
}

