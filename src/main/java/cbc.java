import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cbc extends RuntimeException {
    public cbc(String var1, Exception var2) {
        super(var1, var2);
    }
}

