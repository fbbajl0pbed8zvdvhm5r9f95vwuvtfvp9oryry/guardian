import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bif implements Runnable {
    bif(bie var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        bda var1 = bie.a(this.a).M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            bie.a(this.a, var2.e().a);
        } catch (cbd var4) {
            bie.g().error("Couldn't fetch templates");
        }
    }
}

