import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bee extends Thread {
    bee(bed var1, String var2, String var3, int var4) {
        super(var2);
        this.c = var1;
        this.a = var3;
        this.b = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            if (bed.a(this.c)) {
                return;
            }

            var1 = InetAddress.getByName(this.a);
            bed.a(this.c, fa.a(var1, this.b));
            bed.b(this.c).a(new bmq(bed.b(this.c), this.c.k, bed.c(this.c)));
            bed.b(this.c).a(new kf(7, this.a, this.b, ff.d));
            bed.b(this.c).a(new km(this.c.k.M().e()));
        } catch (UnknownHostException var5) {
            if (bed.a(this.c)) {
                return;
            }

            bed.e().error("Couldn't connect to server", var5);
            this.c.k.a(new bel(bed.c(this.c), "connect.failed", new gd("disconnect.genericReason", "Unknown host")));
        } catch (Exception var6) {
            if (bed.a(this.c)) {
                return;
            }

            bed.e().error("Couldn't connect to server", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.b;
                var3 = var3.replaceAll(var4, "");
            }

            this.c.k.a(new bel(bed.c(this.c), "connect.failed", new gd("disconnect.genericReason", var3)));
        }
    }
}

