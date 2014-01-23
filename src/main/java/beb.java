import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class beb extends bec {
    private String r;
    private String s;
    private String t;
    private boolean u = true;

    public beb(bfc var1, String var2, int var3, boolean var4) {
        super(var1, bxe.a(var4 ? "chat.link.confirmTrusted" : "chat.link.confirm"), var2, var3);
        this.g = bxe.a(var4 ? "chat.link.open" : "gui.yes");
        this.h = bxe.a(var4 ? "gui.cancel" : "gui.no");
        this.s = bxe.a("chat.copy");
        this.r = bxe.a("chat.link.warning");
        this.t = var2;
    }

    @Override
    public void t_() {
        this.n.add(new bdj(0, this.l / 3 - 83 + 0, this.m / 6 + 96, 100, 20, this.g));
        this.n.add(new bdj(2, this.l / 3 - 83 + 105, this.m / 6 + 96, 100, 20, this.s));
        this.n.add(new bdj(1, this.l / 3 - 83 + 210, this.m / 6 + 96, 100, 20, this.h));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 2) {
            this.e();
        }

        this.a.a(var1.k == 0, this.i);
    }

    public void e() {
        d(this.t);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        if (this.u) {
            this.a(this.q, this.r, this.l / 2, 110, 16764108);
        }
    }

    public void g() {
        this.u = false;
    }
}

