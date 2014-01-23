import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ama extends aju {
    protected final boolean a;

    public ama(boolean var1, ayc var2) {
        super(var2);
        this.a = var1;
        if (var1) {
            this.q = true;
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.g(255);
    }

    @Override
    public void a(ahw var1, cw var2) {
        if (this.a) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            boolean var3 = (var1.g(var2) & 8) != 0;
            if (var3) {
                this.a(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
            }
        }
    }

    @Override
    public void f() {
        if (this.a) {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        this.a(var1, var2);
        super.a(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean c() {
        return this.a;
    }

    @Override
    public int a(ahn var1, cw var2, de var3, float var4, float var5, float var6, int var7) {
        if (this.a) {
            return var7;
        } else {
            return var3 != de.a && (var3 == de.b || !(var5 > 0.5)) ? var7 : var7 | 8;
        }
    }

    @Override
    public int a(Random var1) {
        return this.a ? 2 : 1;
    }

    @Override
    public int a(int var1) {
        return var1 & 7;
    }

    @Override
    public boolean d() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        if (this.a) {
            return super.a(var1, var2, var3);
        }

        if (var3 != de.b && var3 != de.a && !super.a(var1, var2, var3)) {
            return false;
        }

        cw var4 = var2.a(var3.c());
        boolean var5 = (var1.g(var4) & 8) != 0;
        if (var5) {
            if (var3 == de.a) {
                return true;
            } else {
                return var3 == de.b && super.a(var1, var2, var3) ? true : !a(var1.c(var2)) || (var1.g(var2) & 8) == 0;
            }
        } else if (var3 == de.b) {
            return true;
        } else {
            return var3 == de.a && super.a(var1, var2, var3) ? true : !a(var1.c(var2)) || (var1.g(var2) & 8) != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static boolean a(aju var0) {
        return var0 == ajz.U || var0 == ajz.bx;
    }

    public abstract String b(int i);

    @Override
    public int j(ahn var1, cw var2) {
        return super.j(var1, var2) & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        if (a(this)) {
            return adm.a(this);
        } else if (this == ajz.T) {
            return adm.a(ajz.U);
        } else {
            return this == ajz.bw ? adm.a(ajz.bx) : adm.a(ajz.U);
        }
    }
}

