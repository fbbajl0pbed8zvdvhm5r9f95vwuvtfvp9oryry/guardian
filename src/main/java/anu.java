import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anu extends aju {
    private final boolean a;

    public anu(boolean var1) {
        super(ayc.t);
        this.a = var1;
        if (var1) {
            this.a(1.0F);
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        if (!var1.C) {
            if (this.a && !var1.y(var2)) {
                var1.d(var2, ajz.bu, 0, 2);
            } else if (!this.a && var1.y(var2)) {
                var1.d(var2, ajz.bv, 0, 2);
            }
        }
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        if (!var1.C) {
            if (this.a && !var1.y(var2)) {
                var1.a(var2, this, 4);
            } else if (!this.a && var1.y(var2)) {
                var1.d(var2, ajz.bv, 0, 2);
            }
        }
    }

    @Override
    public void b(ahn var1, cw var2, Random var3) {
        if (!var1.C && this.a && !var1.y(var2)) {
            var1.d(var2, ajz.bu, 0, 2);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adm.a(ajz.bu);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adm.a(ajz.bu);
    }

    @Override
    protected ado i(int var1) {
        return new ado(ajz.bu);
    }
}

