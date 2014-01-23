import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bis implements Runnable {
    bis(bip var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        try {
            bda var1 = bip.f(this.a).M();
            cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
            var2.a(((cav)bip.d(this.a).get(bip.c(this.a))).a);
            bip.e(this.a);
        } catch (cbd var3) {
            bip.g().error("Couldn't accept invite");
        }
    }
}

