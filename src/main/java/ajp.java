import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ajp extends aju {
    private final String a;

    protected ajp(String var1, ayc var2) {
        super(var2);
        this.a = var1;
        this.a(ace.d);
        this.a(true);
        this.b(this.d(15));
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.b(var1.g(var2));
    }

    protected void b(int var1) {
        boolean var2 = this.c(var1) > 0;
        float var3 = 0.0625F;
        if (var2) {
            this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.03125F, 0.9375F);
        } else {
            this.a(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.0625F, 0.9375F);
        }
    }

    @Override
    public int a(ahn var1) {
        return 20;
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean b(ahw var1, cw var2) {
        return true;
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        cw var3 = var2.b();
        return ahn.a(var1, var3) || alq.a(var1.c(var3));
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        cw var4 = var2.b();
        if (!ahn.a(var1, var4) && !alq.a(var1.c(var4))) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C) {
            int var4 = this.c(var1.g(var2));
            if (var4 > 0) {
                this.a(var1, var2, var4);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (!var1.C) {
            int var4 = this.c(var1.g(var2));
            if (var4 == 0) {
                this.a(var1, var2, var4);
            }
        }
    }

    protected void a(ahn var1, cw var2, int var3) {
        int var4 = this.d(var1, var2);
        boolean var5 = var3 > 0;
        boolean var6 = var4 > 0;
        if (var3 != var4) {
            var1.a(var2, this.d(var4), 2);
            this.a_(var1, var2);
            var1.b(var2, var2);
        }

        if (!var6 && var5) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.click", 0.3F, 0.5F);
        } else if (var6 && !var5) {
            var1.a(var2.n() + 0.5, var2.o() + 0.1, var2.p() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (var6) {
            var1.a(var2, this, this.a(var1));
        }
    }

    protected bbd a(cw var1) {
        float var2 = 0.125F;
        return new bbd(var1.n() + 0.125F, var1.o(), var1.p() + 0.125F, var1.n() + 1 - 0.125F, var1.o() + 0.25, var1.p() + 1 - 0.125F);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if (this.c(var4) > 0) {
            this.a_(var1, var2);
        }

        super.a(var1, var2, var3, var4);
    }

    protected void a_(ahn var1, cw var2) {
        var1.d(var2, this);
        var1.d(var2.b(), this);
    }

    @Override
    public int b(ahw var1, cw var2, de var3) {
        return this.c(var1.g(var2));
    }

    @Override
    public int c(ahw var1, cw var2, de var3) {
        return var3 == de.b ? this.c(var1.g(var2)) : 0;
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public void f() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.a(0.0F, 0.375F, 0.0F, 1.0F, 0.625F, 1.0F);
    }

    @Override
    public int g() {
        return 1;
    }

    protected abstract int d(ahn var1, cw comparable);

    protected abstract int c(int i);

    protected abstract int d(int i);

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.a);
    }
}

