import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfo extends Thread {
    bfo(bfn var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        bda var1 = this.a.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
        boolean var3 = false;

        for (int var4 = 0; var4 < 3; var4++) {
            try {
                Boolean var5 = var2.b();
                if (var5) {
                    bfn.a(this.a);
                }

                bfn.a(var5);
            } catch (cbe var7) {
                var3 = true;
            } catch (cbd var8) {
                bfn.g().error("Couldn't connect to Realms");
            } catch (IOException var9) {
                bfn.g().error("Couldn't parse response connecting to Realms");
            }

            if (!var3) {
                break;
            }

            try {
                Thread.sleep(10000L);
            } catch (InterruptedException var6) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

