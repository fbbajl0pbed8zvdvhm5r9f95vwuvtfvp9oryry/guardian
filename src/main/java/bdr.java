import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bdr extends bdw {
    public bdr(bby var1, int var2, int var3, int var4, int var5, int var6) {
        super(var1, var2, var3, var4, var5, var6);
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
        this.b(var1).a(var1, var2, var3, this.c(), var4, var5, var6, var7, this.c(var6, var7) == var1);
    }

    public boolean a(int var1, int var2, int var3) {
        if (this.e(var2)) {
            int var4 = this.c(var1, var2);
            if (var4 >= 0) {
                int var5 = this.e + this.a / 2 - this.c() / 2 + 2;
                int var6 = this.b + 4 - this.g() + var4 * this.f + this.j;
                int var7 = var1 - var5;
                int var8 = var2 - var6;
                if (this.b(var4).a(var4, var1, var2, var3, var7, var8)) {
                    this.b(false);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean b(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.b(); var4++) {
            int var5 = this.e + this.a / 2 - this.c() / 2 + 2;
            int var6 = this.b + 4 - this.g() + var4 * this.f + this.j;
            int var7 = var1 - var5;
            int var8 = var2 - var6;
            this.b(var4).b(var4, var1, var2, var3, var7, var8);
        }

        this.b(true);
        return false;
    }

    public abstract bds b(int i);
}

