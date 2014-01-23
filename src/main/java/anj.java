import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anj extends akv {
    @Environment(EnvType.CLIENT)
    private qu[] a;

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.a[var2 >> 1];
        } else {
            return this.a[3];
        }
    }

    @Override
    protected adm h() {
        return adp.bG;
    }

    @Override
    protected adm P() {
        return adp.bG;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
        super.a(var1, var2, var3, var4, var5);
        if (!var1.C) {
            if (var3 >= 7 && var1.r.nextInt(50) == 0) {
                this.a(var1, var2, new ado(adp.bI));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.a = new qu[4];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.a(this.N() + "_stage_" + var2);
        }
    }
}

