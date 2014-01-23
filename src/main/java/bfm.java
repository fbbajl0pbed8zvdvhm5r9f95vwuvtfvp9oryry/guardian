import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bfm extends bdj {
    private final bye r;
    private final String s;
    public float o;
    public boolean p;

    public bfm(bfl var1, int var2, int var3, int var4, bye var5, boolean var6) {
        super(var2, var3, var4, var6 ? 310 : 150, 20, "");
        this.q = var1;
        this.o = 1.0F;
        this.r = var5;
        this.s = bxe.a("soundCategory." + var5.a());
        this.j = this.s + ": " + var1.a(var5);
        this.o = bfl.a(var1).a(var5);
    }

    @Override
    protected int a(boolean var1) {
        return 0;
    }

    @Override
    protected void b(bby var1, int var2, int var3) {
        if (this.m) {
            if (this.p) {
                this.o = (float)(var2 - (this.h + 4)) / (this.f - 8);
                if (this.o < 0.0F) {
                    this.o = 0.0F;
                }

                if (this.o > 1.0F) {
                    this.o = 1.0F;
                }

                var1.u.a(this.r, this.o);
                var1.u.b();
                this.j = this.s + ": " + this.q.a(this.r);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.b(this.h + (int)(this.o * (this.f - 8)), this.i, 0, 66, 4, 20);
            this.b(this.h + (int)(this.o * (this.f - 8)) + 4, this.i, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean c(bby var1, int var2, int var3) {
        if (super.c(var1, var2, var3)) {
            this.o = (float)(var2 - (this.h + 4)) / (this.f - 8);
            if (this.o < 0.0F) {
                this.o = 0.0F;
            }

            if (this.o > 1.0F) {
                this.o = 1.0F;
            }

            var1.u.a(this.r, this.o);
            var1.u.b();
            this.j = this.s + ": " + this.q.a(this.r);
            this.p = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void a(bzf var1) {
    }

    @Override
    public void a(int var1, int var2) {
        if (this.p) {
            if (this.r == bye.a) {
                float var10000 = 1.0F;
            } else {
                bfl.a(this.q).a(this.r);
            }

            this.q.k.X().a(byd.a(new bwp("gui.button.press"), 1.0F));
        }

        this.p = false;
    }
}

