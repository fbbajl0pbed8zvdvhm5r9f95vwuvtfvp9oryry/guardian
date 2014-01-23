import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
class bck implements Callable {
    bck(bby var1) {
        this.a = var1;
    }

    public String a() {
        return Sys.getVersion();
    }
}

