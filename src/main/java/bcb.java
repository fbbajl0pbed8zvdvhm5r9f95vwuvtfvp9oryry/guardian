import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bcb implements Callable {
    bcb(bby var1) {
        this.a = var1;
    }

    public String a() {
        return this.a.u.l.toString();
    }
}

