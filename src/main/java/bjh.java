import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
class bjh implements ThreadFactory {
    private static final Logger a = LogManager.getLogger();
    private final ThreadGroup b;
    private final String c;

    private bjh(String var1) {
        this.c = var1;
        this.b = new bji(this, var1 + "-threadgroup");
    }

    @Override
    public Thread newThread(Runnable var1) {
        return new Thread(this.b, var1, this.c);
    }
}

