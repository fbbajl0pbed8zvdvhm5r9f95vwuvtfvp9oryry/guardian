import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class mq implements Callable {
    mq(mm var1) {
        this.a = var1;
    }

    public String a() {
        return "Dedicated Server (map_server.txt)";
    }
}

