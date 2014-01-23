import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bhk implements Runnable {
    bhk(bhj var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        bda var1 = bhj.a(this.a).M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            bhj.a(this.a, var2.d(bhj.b(this.a)).a);
        } catch (cbd var4) {
            bhj.g().error("Couldn't request backups", var4);
        }
    }
}

