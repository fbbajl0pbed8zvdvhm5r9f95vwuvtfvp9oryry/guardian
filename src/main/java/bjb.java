import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjb extends bfc {
    private final cbd a;
    private final bfc f;
    private String g;
    private String h;

    public bjb(cbd var1, bfc var2) {
        this.a = var1;
        this.f = var2;
        this.a(var1);
    }

    private void a(cbd var1) {
        if (var1.c != -1) {
            this.g = "Realms (" + var1.c + "):";
            this.h = var1.d;
        } else {
            this.g = "An error occurred (" + var1.a + "):";
            this.h = var1.b;
        }
    }

    @Override
    public void t_() {
        this.n.clear();
        this.n.add(new bdj(10, this.l / 2 - 100, this.m - 52, 200, 20, "Ok"));
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 10) {
            this.k.a(this.f);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.g, this.l / 2, 80, 16777215);
        this.a(this.q, this.h, this.l / 2, 100, 16711680);
        super.a(var1, var2, var3);
    }
}

