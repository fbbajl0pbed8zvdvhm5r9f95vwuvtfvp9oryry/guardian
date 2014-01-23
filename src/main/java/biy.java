import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class biy implements Runnable {
    private biy(biu var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        if (biu.a(this.a)) {
            this.a();
        }
    }

    private void a() {
        try {
            bda var1 = bby.B().M();
            if (var1 != null) {
                cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
                List var3 = var2.a().a;
                if (var3 != null) {
                    biu.a(this.a, var3);
                    biu.b(this.a, var3);
                    biu.b(this.a).put(biz.a.toString(), true);
                }
            }
        } catch (cbd var4) {
            biu.g().error("Couldn't get server list", var4);
        } catch (IOException var5) {
            biu.g().error("Couldn't parse response from server getting list");
        }
    }
}

