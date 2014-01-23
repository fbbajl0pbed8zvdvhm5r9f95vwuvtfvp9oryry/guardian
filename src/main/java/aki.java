import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aki extends akv {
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
        return adp.bF;
    }

    @Override
    protected adm P() {
        return adp.bF;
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

