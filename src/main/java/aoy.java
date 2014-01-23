import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoy extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;
    @Environment(EnvType.CLIENT)
    private qu b;

    public aoy() {
        super(ayc.u);
        this.a(ace.d);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.a) {
            return this.b;
        } else {
            return var1 == de.b ? this.a : this.L;
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        if (var1.y(var2)) {
            this.b(var1, var2, 1);
            var1.h(var2);
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (var1.y(var2)) {
            this.b(var1, var2, 1);
            var1.h(var2);
        }
    }

    @Override
    public int a(Random var1) {
        return 1;
    }

    @Override
    public void a(ahn var1, cw var2, ahi var3) {
        if (!var1.C) {
            xx var4 = new xx(var1, var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, var3.c());
            var4.a = var1.r.nextInt(var4.a / 4) + var4.a / 8;
            var1.d(var4);
        }
    }

    @Override
    public void b(ahn var1, cw var2, int var3) {
        this.a(var1, var2, var3, null);
    }

    public void a(ahn var1, cw var2, int var3, sr var4) {
        if (!var1.C) {
            if ((var3 & 1) == 1) {
                xx var5 = new xx(var1, var2.n() + 0.5F, var2.o() + 0.5F, var2.p() + 0.5F, var4);
                var1.d(var5);
                var1.a(var5, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var3.bG() != null && var3.bG().b() == adp.d) {
            this.a(var1, var2, 1, var3);
            var1.h(var2);
            var3.bG().a(1, var3);
            return true;
        } else {
            return super.a(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public void a(ahn var1, cw var2, ru var3) {
        if (var3 instanceof zm && !var1.C) {
            zm var4 = (zm)var3;
            if (var4.am()) {
                this.a(var1, var2, 1, var4.c instanceof sr ? (sr)var4.c : null);
                var1.h(var2);
            }
        }
    }

    @Override
    public boolean a(ahi var1) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
        this.b = var1.a(this.N() + "_bottom");
    }
}

