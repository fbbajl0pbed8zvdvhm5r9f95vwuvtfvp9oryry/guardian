import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class beo extends bea {
    @Override
    public void t_() {
        super.t_();
        this.n.add(new bdj(1, this.l / 2 - 100, this.m - 40, bxe.a("multiplayer.stopSleeping")));
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 1) {
            this.g();
        } else if (var2 != 28 && var2 != 156) {
            super.a(var1, var2);
        } else {
            String var3 = this.a.b().trim();
            if (!var3.isEmpty()) {
                this.k.h.e(var3);
            }

            this.a.a("");
            this.k.r.b().d();
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 1) {
            this.g();
        } else {
            super.a(var1);
        }
    }

    private void g() {
        bms var1 = this.k.h.b;
        var1.a(new jx(this.k.h, jy.c));
    }
}

