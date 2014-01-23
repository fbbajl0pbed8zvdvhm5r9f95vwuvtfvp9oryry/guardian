import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bjr implements Runnable {
    bjr(bjq var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        try {
            bjq.b(this.a).i().a(bjq.a(this.a));
        } catch (UnknownHostException var2) {
            bjq.a(this.a).e = -1L;
            bjq.a(this.a).d = a.e + "Can't resolve hostname";
        } catch (Exception var3) {
            bjq.a(this.a).e = -1L;
            bjq.a(this.a).d = a.e + "Can't connect to server.";
        }
    }
}

