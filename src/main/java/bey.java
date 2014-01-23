import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bey extends bdw {
    public int k;

    public bey(bew var1) {
        super(var1.k, var1.l, var1.m, 80, var1.m - 37, 24);
        this.l = var1;
        this.k = -1;
    }

    private void a(int var1, int var2, adm var3) {
        this.e(var1 + 1, var2 + 1);
        GL11.glEnable(32826);
        bbw.c();
        bew.h().a(this.l.q, this.l.k.P(), new ado(var3, 1, 0), var1 + 2, var2 + 2);
        bbw.a();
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
        var9.a(var1 + 0, var2 + 18, bew.a(this.l), (var3 + 0) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 18, bew.b(this.l), (var3 + 18) * 0.0078125F, (var4 + 18) * 0.0078125F);
        var9.a(var1 + 18, var2 + 0, bew.c(this.l), (var3 + 18) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a(var1 + 0, var2 + 0, bew.d(this.l), (var3 + 0) * 0.0078125F, (var4 + 0) * 0.0078125F);
        var9.a();
    }

    @Override
    protected int b() {
        return bew.i().size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
        this.k = var1;
        this.l.g();
        bew.f(this.l).a(((bex)bew.i().get(bew.e(this.l).k)).c);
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
        bex var8 = (bex)bew.i().get(var1);
        this.a(var2, var3, var8.a);
        this.l.q.b(var8.b, var2 + 18 + 5, var3 + 6, 16777215);
    }
}

