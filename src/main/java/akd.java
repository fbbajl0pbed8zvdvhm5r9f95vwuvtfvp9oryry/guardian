import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akd extends aju {
    protected akd(ayc var1) {
        super(var1);
        this.a(true);
        float var2 = 0.2F;
        this.a(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var2 * 3.0F, 0.5F + var2);
        this.a(ace.c);
    }

    protected akd() {
        this(ayc.k);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return super.b(var1, var2) && this.a(var1.c(var2.b()));
    }

    protected boolean a(aju var1) {
        return var1 == ajz.c || var1 == ajz.d || var1 == ajz.ak;
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        super.a(var1, var2, var3);
        this.l(var1, var2);
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        this.l(var1, var2);
    }

    protected void l(ahn var1, cw var2) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.d(var2, ajz.a, 0, 2);
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return this.a(var1.c(var2.b()));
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
    public int b() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }
}

