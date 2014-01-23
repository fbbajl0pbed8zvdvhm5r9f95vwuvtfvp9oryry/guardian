import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bii extends bic {
    private static final Logger a = LogManager.getLogger();
    private fa c;
    private final car d;
    private final bfc e;

    public bii(bfc var1, car var2) {
        this.e = var1;
        this.d = var2;
    }

    @Override
    public void run() {
        this.b(bxe.a("mco.connect.connecting"));
        bda var1 = this.b().M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
        boolean var3 = false;
        boolean var4 = false;
        int var5 = 5;
        cat var6 = null;
        boolean var7 = false;

        for (int var8 = 0; var8 < 10 && !this.c(); var8++) {
            try {
                var6 = var2.b(this.d.a);
                var3 = true;
            } catch (cbe var10) {
                var5 = var10.e;
            } catch (cbd var11) {
                if (var11.c == 6002) {
                    var7 = true;
                } else {
                    var4 = true;
                    this.a(var11.toString());
                    a.error("Couldn't connect to world", var11);
                }
                break;
            } catch (IOException var12) {
                a.error("Couldn't parse response connecting to world", var12);
            } catch (Exception var13) {
                var4 = true;
                a.error("Couldn't connect to world", var13);
                this.a(var13.getLocalizedMessage());
            }

            if (var3) {
                break;
            }

            this.a(var5);
        }

        if (var7) {
            this.b().a(new bje(this.e, this.d));
        } else if (!this.c() && !var4) {
            if (var3) {
                bnc var14 = bnc.a(var6.a);
                this.a(var14.a(), var14.b());
            } else {
                this.b().a(this.e);
            }
        }
    }

    private void a(int var1) {
        try {
            Thread.sleep(var1 * 1000);
        } catch (InterruptedException var3) {
            a.warn(var3.getLocalizedMessage());
        }
    }

    private void a(String var1, int var2) {
        bjf.a.submit(new bij(this, var1, var2));
    }

    @Override
    public void a() {
        if (this.c != null) {
            this.c.a();
        }
    }
}

