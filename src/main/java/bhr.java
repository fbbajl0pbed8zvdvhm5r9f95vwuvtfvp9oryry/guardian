import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bhr extends bih {
    public bhr(bhq var1) {
        super(bhq.a(var1), bhq.b(var1), bhq.a(var1, 2), bhq.c(var1) - 8, bhq.a(var1, 10) - bhq.a(var1, 2) - 4, 13);
        this.a = var1;
    }

    @Override
    protected int a() {
        return bhq.d(this.a).f.size() + 1;
    }

    @Override
    protected void a(int var1, boolean var2) {
        if (var1 < bhq.d(this.a).f.size()) {
            bhq.b(this.a, var1);
            bhq.e(this.a).l = !bhq.d(this.a).h && bhq.f(this.a) >= 0;
        }
    }

    @Override
    protected boolean a(int var1) {
        return var1 == bhq.f(this.a);
    }

    @Override
    protected int b() {
        return this.a() * 12;
    }

    @Override
    protected void c() {
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5) {
        if (var1 < bhq.d(this.a).f.size()) {
            this.b(var1, var2, var3, var4, var5);
        }
    }

    private void b(int var1, int var2, int var3, int var4, bpw var5) {
        String var6 = (String)bhq.d(this.a).f.get(var1);
        this.a.b(bhq.g(this.a), var6, var2 + 2 + 12, var3 + 1, 16777215);
        bwp var7 = bov.c(var6);
        bov.a(var7, var6);
        bhq.h(this.a).P().a(var7);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bde.a(var2 + 2, var3 + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
    }
}

