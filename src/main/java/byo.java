import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class byo implements Callable {
    byo(byn var1) {
        this.a = var1;
    }

    public String a() {
        return "Integrated Server (map_client.txt)";
    }
}

