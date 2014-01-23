import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class biq implements Runnable {
    biq(bip var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        bda var1 = bip.a(this.a).M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            bip.a(this.a, var2.g().a);
        } catch (cbd var4) {
            bip.g().error("Couldn't list invites");
        }
    }
}

