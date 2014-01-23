import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bio {
    private final int g;
    private final int h;
    private final int i;
    private final int j;
    List a = Lists.newArrayList();
    String[] b;
    String[] c;
    String[][] d;
    int e;
    int f;

    public bio(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.g = var1;
        this.h = var2;
        this.i = var3;
        this.j = var4;
        this.e = var5;
        this.f = var6;
        this.a();
    }

    private void a() {
        this.b();
        this.a.add(new bdj(5005, this.i, this.j + 1, 212, 20, this.c()));
        this.a.add(new bdj(5006, this.i, this.j + 25, 212, 20, this.d()));
    }

    private void b() {
        this.b = new String[]{
            bxe.a("options.difficulty.peaceful"), bxe.a("options.difficulty.easy"), bxe.a("options.difficulty.normal"), bxe.a("options.difficulty.hard")
        };
        this.c = new String[]{bxe.a("selectWorld.gameMode.survival"), bxe.a("selectWorld.gameMode.creative"), bxe.a("selectWorld.gameMode.adventure")};
        this.d = new String[][]{
            {bxe.a("selectWorld.gameMode.survival.line1"), bxe.a("selectWorld.gameMode.survival.line2")},
            {bxe.a("selectWorld.gameMode.creative.line1"), bxe.a("selectWorld.gameMode.creative.line2")},
            {bxe.a("selectWorld.gameMode.adventure.line1"), bxe.a("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String c() {
        String var1 = bxe.a("options.difficulty");
        return var1 + ": " + this.b[this.e];
    }

    private String d() {
        String var1 = bxe.a("selectWorld.gameMode");
        return var1 + ": " + this.c[this.f];
    }

    void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 5005) {
                this.e = (this.e + 1) % this.b.length;
                var1.j = this.c();
            } else if (var1.k == 5006) {
                this.f = (this.f + 1) % this.c.length;
                var1.j = this.d();
            }
        }
    }

    public void a(bfc var1, bdc var2) {
        var1.b(var2, this.d[this.f][0], this.i, this.j + 50, 10526880);
        var1.b(var2, this.d[this.f][1], this.i, this.j + 60, 10526880);
    }
}

