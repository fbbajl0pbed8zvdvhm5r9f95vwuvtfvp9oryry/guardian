import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aof extends ajo {
    private Class a;
    private boolean b;

    protected aof(Class var1, boolean var2) {
        super(ayc.d);
        this.b = var2;
        this.a = var1;
        float var3 = 0.25F;
        float var4 = 1.0F;
        this.a(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return ajz.f.c(var1);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        return null;
    }

    @Override
    public void a(ahw var1, cw var2) {
        if (!this.b) {
            int var3 = var1.g(var2);
            float var4 = 0.28125F;
            float var5 = 0.78125F;
            float var6 = 0.0F;
            float var7 = 1.0F;
            float var8 = 0.125F;
            this.a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            if (var3 == 2) {
                this.a(var6, var4, 1.0F - var8, var7, var5, 1.0F);
            }

            if (var3 == 3) {
                this.a(var6, var4, 0.0F, var7, var5, var8);
            }

            if (var3 == 4) {
                this.a(1.0F - var8, var4, var6, 1.0F, var5, var7);
            }

            if (var3 == 5) {
                this.a(0.0F, var4, var6, var8, var5, var7);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbd f(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.f(var1, var2);
    }

    @Override
    public int b() {
        return -1;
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
    public boolean c() {
        return false;
    }

    @Override
    public app a(ahn var1, int var2) {
        try {
            return (app)this.a.newInstance();
        } catch (Exception var4) {
            throw new RuntimeException(var4);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.ap;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        boolean var4 = false;
        if (this.b) {
            if (!var1.c(var2.b()).o().a()) {
                var4 = true;
            }
        } else {
            int var5 = var1.g(var2);
            var4 = true;
            if (var5 == 2 && var1.c(var2.d()).o().a()) {
                var4 = false;
            }

            if (var5 == 3 && var1.c(var2.c()).o().a()) {
                var4 = false;
            }

            if (var5 == 4 && var1.c(var2.f()).o().a()) {
                var4 = false;
            }

            if (var5 == 5 && var1.c(var2.e()).o().a()) {
                var4 = false;
            }
        }

        if (var4) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
        }

        super.a(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.ap;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

