import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bca implements Callable {
    bca(bby var1) {
        this.a = var1;
    }

    public String a() {
        return "Client (map_client.txt)";
    }
}

