import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adj extends adi {
    public adj(int var1, float var2, boolean var3) {
        super(var1, var2, var3);
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean e(ado var1) {
        return var1.k() > 0;
    }

    @Override
    public aeb f(ado var1) {
        return var1.k() == 0 ? aeb.c : aeb.d;
    }

    @Override
    protected void c(ado var1, ahn var2, zh var3) {
        if (!var2.C) {
            var3.c(new rq(rp.x.H, 2400, 0));
        }

        if (var1.k() > 0) {
            if (!var2.C) {
                var3.c(new rq(rp.l.H, 600, 4));
                var3.c(new rq(rp.m.H, 6000, 0));
                var3.c(new rq(rp.n.H, 6000, 0));
            }
        } else {
            super.c(var1, var2, var3);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
    }
}

