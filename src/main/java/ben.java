import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ben extends bfc {
    private String a;
    private String f;

    public ben(String var1, String var2) {
        this.a = var1;
        this.f = var2;
    }

    @Override
    public void t_() {
        super.t_();
        this.n.add(new bdj(0, this.l / 2 - 100, 140, bxe.a("gui.cancel")));
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.a(0, 0, this.l, this.m, -12574688, -11530224);
        this.a(this.q, this.a, this.l / 2, 90, 16777215);
        this.a(this.q, this.f, this.l / 2, 110, 16777215);
        super.a(var1, var2, var3);
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    protected void a(bdj var1) {
        this.k.a((bfc)null);
    }
}

