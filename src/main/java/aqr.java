import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqr extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;

    public aqr() {
        super(ayc.H);
        this.a(i);
        this.c(0.5F);
    }

    @Environment(EnvType.CLIENT)
    public void a(qu var1) {
        this.a = var1;
    }

    @Environment(EnvType.CLIENT)
    public void h() {
        this.a = null;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        if (var4.bE.d) {
            de var5 = b(var3);
            if (var5 != null) {
                cw var6 = var2.a(var5.c());
                aju var7 = var1.c(var6);
                if (var7 == ajz.J || var7 == ajz.F) {
                    var1.h(var6);
                }
            }
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        super.a(var1, var2, var3, var4);
        de var5 = b(var4);
        if (var5 != null) {
            de var6 = var5.c();
            var2 = var2.a(var6);
            aju var7 = var1.c(var2);
            if (var7 == ajz.J || var7 == ajz.F) {
                var4 = var1.g(var2);
                if (aqp.c(var4)) {
                    var7.b(var1, var2, var4, 0);
                    var1.h(var2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        de var3 = b(var2);
        if (var1 == var3) {
            if (this.a != null) {
                return this.a;
            } else {
                return (var2 & 8) != 0 ? aqp.e("piston_top_sticky") : aqp.e("piston_top_normal");
            }
        } else {
            return var3 != null && var1 == var3.c() ? aqp.e("piston_top_normal") : aqp.e("piston_side");
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }

    @Override
    public int b() {
        return 17;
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
    public boolean b(ahn var1, cw var2) {
        return false;
    }

    @Override
    public boolean a(ahn var1, cw var2, de var3) {
        return false;
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Override
    public void a(ahn var1, cw var2, bbd var3, List var4, ru var5) {
        int var6 = var1.g(var2);
        float var7 = 0.25F;
        float var8 = 0.375F;
        float var9 = 0.625F;
        float var10 = 0.25F;
        float var11 = 0.75F;
        de var12 = b(var6);
        if (var12 != null) {
            switch (var12) {
                case a:
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                    super.a(var1, var2, var3, var4, var5);
                    break;
                case b:
                    this.a(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                    super.a(var1, var2, var3, var4, var5);
                    break;
                case c:
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    break;
                case d:
                    this.a(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                    super.a(var1, var2, var3, var4, var5);
                    break;
                case e:
                    this.a(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    break;
                case f:
                    this.a(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    super.a(var1, var2, var3, var4, var5);
                    this.a(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
                    super.a(var1, var2, var3, var4, var5);
            }
        }

        this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void a(ahw var1, cw var2) {
        float var3 = 0.25F;
        de var4 = b(var1.g(var2));
        if (var4 != null) {
            switch (var4) {
                case a:
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    break;
                case b:
                    this.a(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case c:
                    this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    break;
                case d:
                    this.a(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    break;
                case e:
                    this.a(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    break;
                case f:
                    this.a(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        de var4 = b(var1.g(var2));
        if (var4 != null) {
            cw var5 = var2.a(var4.c());
            aju var6 = var1.c(var5);
            if (var6 != ajz.J && var6 != ajz.F) {
                var1.h(var2);
            } else {
                var6.a(var1, var5, var3);
            }
        }
    }

    public static de b(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : de.a(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        int var3 = var1.g(var2);
        return (var3 & 8) != 0 ? adm.a(ajz.F) : adm.a(ajz.J);
    }
}

