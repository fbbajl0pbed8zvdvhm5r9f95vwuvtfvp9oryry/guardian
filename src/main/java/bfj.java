import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bfj extends bfc {
    private final bfc a;
    private final bcr f;
    private final List g = Lists.newArrayList();
    private final List h = Lists.newArrayList();
    private String i;
    private String[] r;
    private bfk s;
    private bdj t;

    public bfj(bfc var1, bcr var2) {
        this.a = var1;
        this.f = var2;
    }

    @Override
    public void t_() {
        this.i = bxe.a("options.snooper.title");
        String var1 = bxe.a("options.snooper.desc");
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.q.c(var1, this.l - 30)) {
            var2.add(var4);
        }

        this.r = var2.toArray(new String[0]);
        this.g.clear();
        this.h.clear();
        this.n.add(this.t = new bdj(1, this.l / 2 - 152, this.m - 30, 150, 20, this.f.c(bcu.w)));
        this.n.add(new bdj(2, this.l / 2 + 2, this.m - 30, 150, 20, bxe.a("gui.done")));
        boolean var6 = this.k.H() != null && this.k.H().am() != null;

        for (Entry var5 : new TreeMap(this.k.J().c()).entrySet()) {
            this.g.add((var6 ? "C " : "") + (String)var5.getKey());
            this.h.add(this.q.a((String)var5.getValue(), this.l - 220));
        }

        if (var6) {
            for (Entry var9 : new TreeMap(this.k.H().am().c()).entrySet()) {
                this.g.add("S " + (String)var9.getKey());
                this.h.add(this.q.a((String)var9.getValue(), this.l - 220));
            }
        }

        this.s = new bfk(this);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 2) {
                this.f.b();
                this.f.b();
                this.k.a(this.a);
            }

            if (var1.k == 1) {
                this.f.a(bcu.w, 1);
                this.t.j = this.f.c(bcu.w);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.s.a(var1, var2, var3);
        this.a(this.q, this.i, this.l / 2, 8, 16777215);
        int var4 = 22;

        for (String var8 : this.r) {
            this.a(this.q, var8, this.l / 2, var4, 8421504);
            var4 += this.q.a;
        }

        super.a(var1, var2, var3);
    }
}

