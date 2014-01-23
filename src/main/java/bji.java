import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bji extends ThreadGroup {
    bji(bjh var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void uncaughtException(Thread var1, Throwable var2) {
        bjh.a().error("Uncaught in thread {}: {}", var1.getName(), var2);
    }
}

