import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bgm extends bgn {
    private final int p;
    private final int q;

    public bgm(bgj var1, int var2, int var3, int var4, int var5, int var6) {
        super(var2, var3, var4, bgh.a, 0 + rp.a[var5].e() % 8 * 18, 198 + rp.a[var5].e() / 8 * 18);
        this.o = var1;
        this.p = var5;
        this.q = var6;
    }

    @Override
    public void b(int var1, int var2) {
        String var3 = bxe.a(rp.a[this.p].a());
        if (this.q >= 3 && this.p != rp.l.H) {
            var3 = var3 + " II";
        }

        bgj.a(this.o, var3, var1, var2);
    }
}

