import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdx extends bdj {
    private float p = 1.0F;
    public boolean o;
    private bcu q;
    private final float r;
    private final float s;

    public bdx(int var1, int var2, int var3, bcu var4) {
        this(var1, var2, var3, var4, 0.0F, 1.0F);
    }

    public bdx(int var1, int var2, int var3, bcu var4, float var5, float var6) {
        super(var1, var2, var3, 150, 20, "");
        this.q = var4;
        this.r = var5;
        this.s = var6;
        bby var7 = bby.B();
        this.p = var4.c(var7.u.a(var4));
        this.j = var7.u.c(var4);
    }

    @Override
    protected int a(boolean var1) {
        return 0;
    }

    @Override
    protected void b(bby var1, int var2, int var3) {
        if (this.m) {
            if (this.o) {
                this.p = (float)(var2 - (this.h + 4)) / (this.f - 8);
                if (this.p < 0.0F) {
                    this.p = 0.0F;
                }

                if (this.p > 1.0F) {
                    this.p = 1.0F;
                }

                float var4 = this.q.d(this.p);
                var1.u.a(this.q, var4);
                this.p = this.q.c(var4);
                this.j = var1.u.c(this.q);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.b(this.h + (int)(this.p * (this.f - 8)), this.i, 0, 66, 4, 20);
            this.b(this.h + (int)(this.p * (this.f - 8)) + 4, this.i, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean c(bby var1, int var2, int var3) {
        if (super.c(var1, var2, var3)) {
            this.p = (float)(var2 - (this.h + 4)) / (this.f - 8);
            if (this.p < 0.0F) {
                this.p = 0.0F;
            }

            if (this.p > 1.0F) {
                this.p = 1.0F;
            }

            var1.u.a(this.q, this.q.d(this.p));
            this.j = var1.u.c(this.q);
            this.o = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void a(int var1, int var2) {
        this.o = false;
    }
}

