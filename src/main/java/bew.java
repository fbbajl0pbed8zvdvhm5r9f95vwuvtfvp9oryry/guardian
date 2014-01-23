import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bew extends bfc {
    private static btp a = new btp();
    private static final List f = Lists.newArrayList();
    private final bef g;
    private String h;
    private String i;
    private String r;
    private bey s;
    private bdj t;
    private bdl u;

    public bew(bef var1) {
        this.g = var1;
    }

    @Override
    public void t_() {
        this.n.clear();
        Keyboard.enableRepeatEvents(true);
        this.h = bxe.a("createWorld.customize.presets.title");
        this.i = bxe.a("createWorld.customize.presets.share");
        this.r = bxe.a("createWorld.customize.presets.list");
        this.u = new bdl(this.q, 50, 40, this.l - 100, 20);
        this.s = new bey(this);
        this.u.f(1230);
        this.u.a(this.g.e());
        this.n.add(this.t = new bdj(0, this.l / 2 - 155, this.m - 28, 150, 20, bxe.a("createWorld.customize.presets.select")));
        this.n.add(new bdj(1, this.l / 2 + 5, this.m - 28, 150, 20, bxe.a("gui.cancel")));
        this.g();
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        this.u.a(var1, var2, var3);
        super.a(var1, var2, var3);
    }

    @Override
    protected void a(char var1, int var2) {
        if (!this.u.a(var1, var2)) {
            super.a(var1, var2);
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0 && this.p()) {
            this.g.a(this.u.b());
            this.k.a(this.g);
        } else if (var1.k == 1) {
            this.k.a(this.g);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.s.a(var1, var2, var3);
        this.a(this.q, this.h, this.l / 2, 8, 16777215);
        this.b(this.q, this.i, 50, 30, 10526880);
        this.b(this.q, this.r, 50, 70, 10526880);
        this.u.f();
        super.a(var1, var2, var3);
    }

    @Override
    public void c() {
        this.u.a();
        super.c();
    }

    public void g() {
        boolean var1 = this.p();
        this.t.l = var1;
    }

    private boolean p() {
        return this.s.k > -1 && this.s.k < f.size() || this.u.b().length() > 1;
    }

    private static void a(String var0, adm var1, aif var2, atw... var3) {
        a(var0, var1, var2, null, var3);
    }

    private static void a(String var0, adm var1, aif var2, List var3, atw... var4) {
        atv var5 = new atv();

        for (int var6 = var4.length - 1; var6 >= 0; var6--) {
            var5.c().add(var4[var6]);
        }

        var5.a(var2.az);
        var5.d();
        if (var3 != null) {
            for (String var7 : var3) {
                var5.b().put(var7, Maps.newHashMap());
            }
        }

        f.add(new bex(var1, var0, var5.toString()));
    }

    static {
        a("Classic Flat", adm.a(ajz.c), aif.p, Arrays.asList("village"), new atw(1, ajz.c), new atw(2, ajz.d), new atw(1, ajz.h));
        a(
            "Tunnelers' Dream",
            adm.a(ajz.b),
            aif.r,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new atw(1, ajz.c),
            new atw(5, ajz.d),
            new atw(230, ajz.b),
            new atw(1, ajz.h)
        );
        a(
            "Water World",
            adm.a(ajz.i),
            aif.p,
            Arrays.asList("village", "biome_1"),
            new atw(90, ajz.j),
            new atw(5, ajz.m),
            new atw(5, ajz.d),
            new atw(5, ajz.b),
            new atw(1, ajz.h)
        );
        a(
            "Overworld",
            adm.a(ajz.H),
            aif.p,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new atw(1, ajz.c),
            new atw(3, ajz.d),
            new atw(59, ajz.b),
            new atw(1, ajz.h)
        );
        a(
            "Snowy Kingdom",
            adm.a(ajz.aC),
            aif.A,
            Arrays.asList("village", "biome_1"),
            new atw(1, ajz.aC),
            new atw(1, ajz.c),
            new atw(3, ajz.d),
            new atw(59, ajz.b),
            new atw(1, ajz.h)
        );
        a("Bottomless Pit", adp.G, aif.p, Arrays.asList("village", "biome_1"), new atw(1, ajz.c), new atw(3, ajz.d), new atw(2, ajz.e));
        a(
            "Desert",
            adm.a(ajz.m),
            aif.q,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new atw(8, ajz.m),
            new atw(52, ajz.A),
            new atw(3, ajz.b),
            new atw(1, ajz.h)
        );
        a("Redstone Ready", adp.ax, aif.q, new atw(52, ajz.A), new atw(3, ajz.b), new atw(1, ajz.h));
    }
}

