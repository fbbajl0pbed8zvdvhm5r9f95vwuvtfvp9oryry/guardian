import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bel extends bfc {
    private String a;
    private fv f;
    private List g;
    private final bfc h;

    public bel(bfc var1, String var2, fv var3) {
        this.h = var1;
        this.a = bxe.a(var2);
        this.f = var3;
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    public void t_() {
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.toMenu")));
        this.g = this.q.c(this.f.d(), this.l - 50);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.k.a(this.h);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.a, this.l / 2, this.m / 2 - 50, 11184810);
        int var4 = this.m / 2 - 30;
        if (this.g != null) {
            for (String var6 : this.g) {
                this.a(this.q, var6, this.l / 2, var4, 16777215);
                var4 += this.q.a;
            }
        }

        super.a(var1, var2, var3);
    }
}

