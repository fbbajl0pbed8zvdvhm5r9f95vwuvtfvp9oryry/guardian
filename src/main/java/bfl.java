import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bfl extends bfc {
    private final bfc f;
    private final bcr g;
    protected String a = "Options";
    private String h;

    public bfl(bfc var1, bcr var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void t_() {
        int var1 = 0;
        this.a = bxe.a("options.sounds.title");
        this.h = bxe.a("options.off");
        this.n.add(new bfm(this, bye.a.b(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 - 12 + 24 * (var1 >> 1), bye.a, true));
        var1 += 2;

        for (bye var5 : bye.values()) {
            if (var5 != bye.a) {
                this.n.add(new bfm(this, var5.b(), this.l / 2 - 155 + var1 % 2 * 160, this.m / 6 - 12 + 24 * (var1 >> 1), var5, false));
                var1++;
            }
        }

        this.n.add(new bdj(200, this.l / 2 - 100, this.m / 6 + 168, bxe.a("gui.done")));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 200) {
                this.k.u.b();
                this.k.a(this.f);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.a, this.l / 2, 15, 16777215);
        super.a(var1, var2, var3);
    }

    protected String a(bye var1) {
        float var2 = this.g.a(var1);
        return var2 == 0.0F ? this.h : (int)(var2 * 100.0F) + "%";
    }
}

