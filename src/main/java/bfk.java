import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bfk extends bdw {
    public bfk(bfj var1) {
        super(var1.k, var1.l, var1.m, 80, var1.m - 40, var1.q.a + 1);
        this.k = var1;
    }

    @Override
    protected int b() {
        return bfj.a(this.k).size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean a(int var1) {
        return false;
    }

    @Override
    protected void a() {
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        this.k.q.b((String)bfj.a(this.k).get(var1), 10, var3, 16777215);
        this.k.q.b((String)bfj.b(this.k).get(var1), 230, var3, 16777215);
    }

    @Override
    protected int d() {
        return this.a - 10;
    }
}

