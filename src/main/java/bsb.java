import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bsb {
    protected bsa a;

    public abstract void a(app var1, double d, double e, double f, float g);

    protected void a(bwp var1) {
        bvx var2 = this.a.e;
        if (var2 != null) {
            var2.a(var1);
        }
    }

    public void a(bsa var1) {
        this.a = var1;
    }

    public void a(ahn var1) {
    }

    public bdc b() {
        return this.a.a();
    }
}

