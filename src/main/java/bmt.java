import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bmt extends bfc {
    bmt(bms var1, String var2) {
        this.f = var1;
        this.a = var2;
    }

    @Override
    public void a(boolean var1, int var2) {
        this.k = bby.B();
        if (this.k.E() != null) {
            this.k.E().a(var1);
            bne.b(this.k.E());
        }

        if (var1) {
            this.k.R().a(this.a);
        }

        this.k.a((bfc)null);
    }
}

