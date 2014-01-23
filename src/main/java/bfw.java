import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfw extends bdw {
    public bfw(bft var1) {
        super(bft.a(var1), var1.l, var1.m, 32, var1.m - 64, 10);
        this.k = var1;
        this.a(false);
    }

    @Override
    protected int b() {
        return pg.c.size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean a(int var1) {
        return false;
    }

    @Override
    protected int e() {
        return this.b() * 10;
    }

    @Override
    protected void a() {
        this.k.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        oy var8 = (oy)pg.c.get(var1);
        this.k.b(bft.b(this.k), var8.e().c(), var2 + 2, var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192);
        String var9 = var8.a(bft.c(this.k).a(var8));
        this.k.b(bft.d(this.k), var9, var2 + 2 + 213 - bft.e(this.k).a(var9), var3 + 1, var1 % 2 == 0 ? 16777215 : 9474192);
    }
}

