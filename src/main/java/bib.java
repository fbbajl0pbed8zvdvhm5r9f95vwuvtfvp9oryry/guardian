import com.google.common.collect.Lists;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bib extends bfc {
    private final int f = 666;
    private final int g = 667;
    private final bfc h;
    private final bic i;
    private volatile String r = "";
    private volatile boolean s;
    private volatile String t;
    private volatile boolean u;
    private int v;
    private bic w;
    private int x = 212;
    public static final String[] a = new String[]{
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ _ _ ▃ ▄ ▅ ▆ ▇ █",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "█ ▇ ▆ ▅ ▄ ▃ _ _ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _"
    };

    public bib(bby var1, bfc var2, bic var3) {
        this.n = Collections.synchronizedList(Lists.newArrayList());
        this.k = var1;
        this.h = var2;
        this.w = var3;
        var3.a(this);
        this.i = var3;
    }

    public void g() {
        bjf.a.submit(this.i);
    }

    @Override
    public void c() {
        super.c();
        this.v++;
        this.w.a();
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    public void t_() {
        this.w.d();
        this.n.add(new bdj(666, this.l / 2 - this.x / 2, 170, this.x, 20, bxe.a("gui.cancel")));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 666 || var1.k == 667) {
            this.u = true;
            this.k.a(this.h);
        }

        this.w.a(var1);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.r, this.l / 2, this.m / 2 - 50, 16777215);
        this.a(this.q, "", this.l / 2, this.m / 2 - 10, 16777215);
        if (!this.s) {
            this.a(this.q, a[this.v % a.length], this.l / 2, this.m / 2 + 15, 8421504);
        }

        if (this.s) {
            this.a(this.q, this.t, this.l / 2, this.m / 2 + 15, 16711680);
        }

        super.a(var1, var2, var3);
    }

    public void a(String var1) {
        this.s = true;
        this.t = var1;
        this.n.clear();
        this.n.add(new bdj(667, this.l / 2 - this.x / 2, this.m / 4 + 120 + 12, bxe.a("gui.back")));
    }

    public bby h() {
        return this.k;
    }

    public void b(String var1) {
        this.r = var1;
    }

    public boolean i() {
        return this.u;
    }
}

