import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bec extends bfc {
    protected bfc a;
    protected String f;
    private String r;
    private final List s = Lists.newArrayList();
    protected String g;
    protected String h;
    protected int i;
    private int t;

    public bec(bfc var1, String var2, String var3, int var4) {
        this.a = var1;
        this.f = var2;
        this.r = var3;
        this.i = var4;
        this.g = bxe.a("gui.yes");
        this.h = bxe.a("gui.no");
    }

    public bec(bfc var1, String var2, String var3, String var4, String var5, int var6) {
        this.a = var1;
        this.f = var2;
        this.r = var3;
        this.g = var4;
        this.h = var5;
        this.i = var6;
    }

    @Override
    public void t_() {
        this.n.add(new bdt(0, this.l / 2 - 155, this.m / 6 + 96, this.g));
        this.n.add(new bdt(1, this.l / 2 - 155 + 160, this.m / 6 + 96, this.h));
        this.s.clear();
        this.s.addAll(this.q.c(this.r, this.l - 50));
    }

    @Override
    protected void a(bdj var1) {
        this.a.a(var1.k == 0, this.i);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.f, this.l / 2, 70, 16777215);
        int var4 = 90;

        for (String var6 : this.s) {
            this.a(this.q, var6, this.l / 2, var4, 16777215);
            var4 += this.q.a;
        }

        super.a(var1, var2, var3);
    }

    public void a(int var1) {
        this.t = var1;

        for (bdj var3 : this.n) {
            var3.l = false;
        }
    }

    @Override
    public void c() {
        super.c();
        if (--this.t == 0) {
            for (bdj var2 : this.n) {
                var2.l = true;
            }
        }
    }
}

