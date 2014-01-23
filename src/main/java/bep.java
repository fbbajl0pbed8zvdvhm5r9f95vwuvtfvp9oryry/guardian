import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bep extends bfc {
    protected bfc a;
    private beq f;
    private final bcr g;
    private final bxg h;
    private bdt i;
    private bdt r;

    public bep(bfc var1, bcr var2, bxg var3) {
        this.a = var1;
        this.g = var2;
        this.h = var3;
    }

    @Override
    public void t_() {
        boolean var1 = false;
        if (this.i != null) {
        }

        this.n.add(this.i = new bdt(100, this.l / 2 - 155, this.m - 38, bcu.G, this.g.c(bcu.G)));
        this.n.add(this.r = new bdt(6, this.l / 2 - 155 + 160, this.m - 38, bxe.a("gui.done")));
        this.f = new beq(this);
        this.f.d(7, 8);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            switch (var1.k) {
                case 5:
                    break;
                case 6:
                    this.k.a(this.a);
                    break;
                case 100:
                    if (var1 instanceof bdt) {
                        this.g.a(((bdt)var1).c(), 1);
                        var1.j = this.g.c(bcu.G);
                        bdi var2 = new bdi(this.k, this.k.d, this.k.e);
                        int var3 = var2.a();
                        int var4 = var2.b();
                        this.a(this.k, var3, var4);
                    }
                    break;
                default:
                    this.f.a(var1);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.f.a(var1, var2, var3);
        this.a(this.q, bxe.a("options.language"), this.l / 2, 16, 16777215);
        this.a(this.q, "(" + bxe.a("options.languageWarning") + ")", this.l / 2, this.m - 56, 8421504);
        super.a(var1, var2, var3);
    }
}

