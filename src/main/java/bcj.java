import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bcj implements Callable {
    bcj(bby var1) {
        this.a = var1;
    }

    public String a() {
        return bby.a(this.a);
    }
}

