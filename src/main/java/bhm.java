import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bhm extends bic {
    private final cap c;

    private bhm(bhj var1, cap var2) {
        this.a = var1;
        this.c = var2;
    }

    @Override
    public void run() {
        this.b(bxe.a("mco.backup.restoring"));

        try {
            if (this.c()) {
                return;
            }

            bda var1 = bhj.c(this.a).M();
            cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
            var2.c(bhj.b(this.a), this.c.a);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }

            if (this.c()) {
                return;
            }

            this.b().a(bhj.d(this.a));
        } catch (cbd var5) {
            if (this.c()) {
                return;
            }

            bhj.g().error("Couldn't restore backup");
            bhj.e(this.a).a(new bjb(var5, bhj.d(this.a)));
        } catch (Exception var6) {
            if (this.c()) {
                return;
            }

            bhj.g().error("Couldn't restore backup");
            this.a(var6.getLocalizedMessage());
        }
    }
}

