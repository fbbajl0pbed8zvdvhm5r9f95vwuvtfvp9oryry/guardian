import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjf {
    static final ExecutorService a = Executors.newFixedThreadPool(10, new bjh("Realms", null));
}

