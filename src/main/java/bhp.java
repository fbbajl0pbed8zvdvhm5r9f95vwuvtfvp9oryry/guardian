import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bhp extends bfc {
    private final bfc a;

    public bhp(bfc var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 120 + 12, "Back"));
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        String var4 = bxe.a("mco.client.outdated.title");
        String var5 = bxe.a("mco.client.outdated.msg");
        this.a(this.q, var4, this.l / 2, this.m / 2 - 50, 16711680);
        this.a(this.q, var5, this.l / 2, this.m / 2 - 30, 16777215);
        super.a(var1, var2, var3);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.k.a(this.a);
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 28 || var2 == 156) {
            this.k.a(this.a);
        }
    }
}

