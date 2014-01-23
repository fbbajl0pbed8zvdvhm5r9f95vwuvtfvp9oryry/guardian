import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bin implements Runnable {
    bin(bim var1, car var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void run() {
        try {
            bik.q().a(this.a);
        } catch (UnknownHostException var2) {
            bik.p().error("Pinger: Could not resolve host");
        }
    }
}

