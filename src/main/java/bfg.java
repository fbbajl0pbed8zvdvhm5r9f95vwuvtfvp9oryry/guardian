import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bfg extends bfc {
    private final bfc a;
    private String f;

    public bfg(bfc var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        int var1 = 0;
        this.f = bxe.a("options.skinCustomisation.title");

        for (zl var5 : zl.values()) {
            this.n.add(new bfi(this, var5.b(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 + 24 * (var1 >> 1), 150, 20, var5, null));
            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.n.add(new bdj(200, this.l / 2 - 100, this.m / 6 + 24 * (var1 >> 1), bxe.a("gui.done")));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.a);
            } else if (var1 instanceof bfi) {
                zl var2 = bfi.a((bfi)var1);
                this.k.u.a(var2);
                var1.j = this.a(var2);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.f, this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }

    private String a(zl var1) {
        String var2;
        if (this.k.u.d().contains(var1)) {
            var2 = bxe.a("options.on");
        } else {
            var2 = bxe.a("options.off");
        }

        return var1.d().d() + ": " + var2;
    }
}

