import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bja implements Runnable {
    private bja(biu var1) {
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
                biu.a(this.a, var2.d());
                biu.b(this.a).put(biz.c.toString(), true);
            }
        } catch (cbd var3) {
            biu.g().error("Couldn't get token count", var3);
            biu.a(this.a, 0);
        }
    }
}

