import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bgn extends bdj {
    private final bwp o;
    private final int p;
    private final int q;
    private boolean r;

    protected bgn(int var1, int var2, int var3, bwp var4, int var5, int var6) {
        super(var1, var2, var3, 22, 22, "");
        this.o = var4;
        this.p = var5;
        this.q = var6;
    }

    @Override
    public void a(bby var1, int var2, int var3) {
        if (this.m) {
            var1.P().a(bgj.g());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.n = var2 >= this.h && var3 >= this.i && var2 < this.h + this.f && var3 < this.i + this.g;
            short var4 = 219;
            int var5 = 0;
            if (!this.l) {
                var5 += this.f * 2;
            } else if (this.r) {
                var5 += this.f * 1;
            } else if (this.n) {
                var5 += this.f * 3;
            }

            this.b(this.h, this.i, var5, var4, this.f, this.g);
            if (!bgj.g().equals(this.o)) {
                var1.P().a(this.o);
            }

            this.b(this.h + 2, this.i + 2, this.p, this.q, 18, 18);
        }
    }

    public boolean c() {
        return this.r;
    }

    public void b(boolean var1) {
        this.r = var1;
    }
}

