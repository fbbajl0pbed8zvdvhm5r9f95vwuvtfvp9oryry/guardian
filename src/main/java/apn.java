import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class apn extends aju {
    protected apn() {
        super(ayc.r);
        this.a(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        this.a(true);
        this.a(ace.c);
        this.b(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return ajz.L.a(var1, var2);
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        byte var3 = 0;
        float var4 = 0.0625F;
        return new bbd(var2.n() + this.B, var2.o() + this.C, var2.p() + this.D, var2.n() + this.E, var2.o() + var3 * var4, var2.p() + this.G);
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
    public void f() {
        this.b(0);
    }

    @Override
    public void a(ahw var1, cw var2) {
        this.b(var1.g(var2));
    }

    protected void b(int var1) {
        byte var2 = 0;
        float var3 = 1 * (1 + var2) / 16.0F;
        this.a(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return super.b(var1, var2) && this.i(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        this.l(var1, var2);
    }

    private boolean l(ahn var1, cw var2) {
        if (!this.i(var1, var2)) {
            this.b(var1, var2, var1.g(var2), 0);
            var1.h(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean i(ahn var1, cw var2) {
        return !var1.d(var2.b());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(ahw var1, cw var2, de var3) {
        return var3 == de.b ? true : super.a(var1, var2, var3);
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }
}

