import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class beg extends bdw {
    public int k;

    public beg(bef var1) {
        super(var1.k, var1.l, var1.m, 43, var1.m - 60, 24);
        this.l = var1;
        this.k = -1;
    }

    private void a(int var1, int var2, ado var3) {
        this.e(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        if (var3 != null && var3.b() != null) {
            bbw.c();
            bef.h().a(this.l.q, this.l.k.P(), var3, var1 + 2, var2 + 2);
            bbw.a();
        }

        GL11.glDisable(32826);
    }

    private void e(int var1, int var2) {
        this.c(var1, var2, 0, 0);
    }

    private void c(int var1, int var2, int var3, int var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.l.k.P().a(bde.c);
        float var5 = 0.0078125F;
        float var6 = 0.0078125F;
        byte var7 = 18;
        byte var8 = 18;
        bpw var9 = bpw.a;
        var9.b();
        var9.a(var1 + 0, var2 + 18, bef.a(this.l), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 18, bef.b(this.l), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 0, bef.c(this.l), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a(var1 + 0, var2 + 0, bef.d(this.l), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a();
    }

    @Override
    protected int b() {
        return bef.e(this.l).c().size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
        this.k = var1;
        this.l.g();
    }

    @Override
    protected boolean a(int var1) {
        return var1 == this.k;
    }

    @Override
    protected void a() {
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        atw var8 = (atw)bef.e(this.l).c().get(bef.e(this.l).c().size() - var1 - 1);
        adm var9 = adm.a(var8.b());
        ado var10 = var8.b() != ajz.a && var9 != null ? new ado(var9, 1, var8.c()) : null;
        String var11 = var10 == null ? "Air" : var9.n(var10);
        this.a(var2, var3, var10);
        this.l.q.b(var11, var2 + 18 + 5, var3 + 3, 16777215);
        String var12;
        if (var1 == 0) {
            var12 = bxe.a("createWorld.customize.flat.layer.top", var8.a());
        } else if (var1 == bef.e(this.l).c().size() - 1) {
            var12 = bxe.a("createWorld.customize.flat.layer.bottom", var8.a());
        } else {
            var12 = bxe.a("createWorld.customize.flat.layer", var8.a());
        }

        this.l.q.b(var12, var2 + 2 + 213 - this.l.q.a(var12), var3 + 3, 16777215);
    }

    @Override
    protected int d() {
        return this.a - 70;
    }
}

