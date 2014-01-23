import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bil implements Runnable {
    bil(bik var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        try {
            car var1 = bik.a(this.a, bik.a(this.a));
            if (var1 != null) {
                bda var2 = bik.b(this.a).M();
                cai var3 = new cai(var2.a(), var2.c(), "14w04a", bby.B().O());
                bik.i().a(var1);
                bik.c(this.a).remove(var1);
                var3.c(var1.a);
                bik.i().a(var1);
                bik.c(this.a).remove(var1);
                bik.d(this.a);
            }
        } catch (cbd var4) {
            bik.p().error("Couldn't configure world");
            bik.e(this.a).a(new bjb(var4, this.a));
        }
    }
}

