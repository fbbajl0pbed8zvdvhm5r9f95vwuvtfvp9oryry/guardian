import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bjk extends bic {
    private final long c;
    private final String d;
    private final cba e;

    public bjk(bjj var1, long var2, String var4, cba var5) {
        this.a = var1;
        this.c = var2;
        this.d = var4;
        this.e = var5;
    }

    @Override
    public void run() {
        bda var1 = bjj.a(this.a).M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
        String var3 = bxe.a("mco.reset.world.resetting.screen.title");
        this.b(var3);

        try {
            if (this.c()) {
                return;
            }

            if (this.e != null) {
                var2.e(this.c, this.e.a);
            } else {
                var2.d(this.c, this.d);
            }

            if (this.c()) {
                return;
            }

            bjj.c(this.a).a(bjj.b(this.a));
        } catch (cbd var5) {
            if (this.c()) {
                return;
            }

            bjj.g().error("Couldn't reset world");
            this.a(var5.toString());
        } catch (Exception var6) {
            if (this.c()) {
                return;
            }

            bjj.g().error("Couldn't reset world");
            this.a(var6.toString());
        }
    }
}

