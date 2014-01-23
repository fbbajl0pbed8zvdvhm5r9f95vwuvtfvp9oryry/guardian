import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aox extends aju {
    private final String a;
    private final boolean b;
    private final String M;
    @Environment(EnvType.CLIENT)
    private qu N;

    protected aox(String var1, String var2, ayc var3, boolean var4) {
        super(var3);
        this.a = var2;
        this.b = var4;
        this.M = var1;
        this.a(ace.c);
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return !this.b ? null : super.a(var1, var2, var3);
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
    public int b() {
        return this.J == ayc.s ? 41 : 18;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var1.c(var2) == this ? false : super.a(var1, var2, var3);
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        boolean var6 = this.a(var1.c(var2.c()));
        boolean var7 = this.a(var1.c(var2.d()));
        boolean var8 = this.a(var1.c(var2.e()));
        boolean var9 = this.a(var1.c(var2.f()));
        if ((!var8 || !var9) && (var8 || var9 || var6 || var7)) {
            if (var8 && !var9) {
                this.a(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.a(var1, var2, var3, var4, var5);
            } else if (!var8 && var9) {
                this.a(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.a(var1, var2, var3, var4, var5);
            }
        } else {
            this.a(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.a(var1, var2, var3, var4, var5);
        }

        if ((!var6 || !var7) && (var8 || var9 || var6 || var7)) {
            if (var6 && !var7) {
                this.a(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.a(var1, var2, var3, var4, var5);
            } else if (!var6 && var7) {
                this.a(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.a(var1, var2, var3, var4, var5);
            }
        } else {
            this.a(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.a(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public void f() {
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void a(ahw var1, cw var2) {
        float var3 = 0.4375F;
        float var4 = 0.5625F;
        float var5 = 0.4375F;
        float var6 = 0.5625F;
        boolean var7 = this.a(var1.c(var2.c()));
        boolean var8 = this.a(var1.c(var2.d()));
        boolean var9 = this.a(var1.c(var2.e()));
        boolean var10 = this.a(var1.c(var2.f()));
        if ((!var9 || !var10) && (var9 || var10 || var7 || var8)) {
            if (var9 && !var10) {
                var3 = 0.0F;
            } else if (!var9 && var10) {
                var4 = 1.0F;
            }
        } else {
            var3 = 0.0F;
            var4 = 1.0F;
        }

        if ((!var7 || !var8) && (var9 || var10 || var7 || var8)) {
            if (var7 && !var8) {
                var5 = 0.0F;
            } else if (!var7 && var8) {
                var6 = 1.0F;
            }
        } else {
            var5 = 0.0F;
            var6 = 1.0F;
        }

        this.a(var3, 0.0F, var5, var4, 1.0F, var6);
    }

    public final boolean a(aju var1) {
        return var1.j() || var1 == this || var1 == ajz.w || var1 == ajz.co || var1 == ajz.cp || var1 instanceof aox;
    }

    @Environment(EnvType.CLIENT)
    public qu h() {
        return this.N;
    }

    @Override
    protected boolean E() {
        return true;
    }

    @Override
    protected ado i(int var1) {
        return new ado(adm.a(this), 1, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.M);
        this.N = var1.a(this.a);
    }
}

