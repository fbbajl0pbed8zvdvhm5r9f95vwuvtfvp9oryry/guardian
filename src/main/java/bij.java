import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bij implements Runnable {
    bij(bii var1, String var2, int var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    @Override
    public void run() {
        try {
            if (this.c.c()) {
                return;
            }

            bii.a(this.c, fa.a(InetAddress.getByName(this.a), this.b));
            if (this.c.c()) {
                return;
            }

            bii.a(this.c).a(new bmq(bii.a(this.c), this.c.b(), bii.b(this.c)));
            if (this.c.c()) {
                return;
            }

            bii.a(this.c).a(new kf(7, this.a, this.b, ff.d));
            if (this.c.c()) {
                return;
            }

            bii.a(this.c).a(new km(this.c.b().M().e()));
            this.c.b(bxe.a("mco.connect.authorizing"));
        } catch (UnknownHostException var2) {
            if (this.c.c()) {
                return;
            }

            bii.e().error("Couldn't connect to world", var2);
            this.c.b().a(new bhu(bii.b(this.c), "connect.failed", new gd("disconnect.genericReason", "Unknown host '" + this.a + "'")));
        } catch (Exception var3) {
            if (this.c.c()) {
                return;
            }

            bii.e().error("Couldn't connect to world", var3);
            this.c.b().a(new bhu(bii.b(this.c), "connect.failed", new gd("disconnect.genericReason", var3.toString())));
        }
    }
}

