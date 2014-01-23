import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bhz extends bfc {
    private final bia i;
    private final String r;
    private final String s;
    protected final bfc a;
    protected final String f;
    protected final String g;
    protected final int h;

    public bhz(bfc var1, bia var2, String var3, String var4, int var5) {
        this.a = var1;
        this.h = var5;
        this.i = var2;
        this.r = var3;
        this.s = var4;
        this.f = bxe.a("gui.yes");
        this.g = bxe.a("gui.no");
    }

    @Override
    public void t_() {
        this.n.add(new bdt(0, this.l / 2 - 155, this.m / 6 + 112, this.f));
        this.n.add(new bdt(1, this.l / 2 - 155 + 160, this.m / 6 + 112, this.g));
    }

    @Override
    protected void a(bdj var1) {
        this.a.a(var1.k == 0, this.h);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.i.d, this.l / 2, 70, this.i.c);
        this.a(this.q, this.r, this.l / 2, 90, 16777215);
        this.a(this.q, this.s, this.l / 2, 110, 16777215);
        super.a(var1, var2, var3);
    }
}

