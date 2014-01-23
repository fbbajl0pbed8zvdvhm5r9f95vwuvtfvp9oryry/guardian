import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bic implements Runnable {
    protected bib b;

    public void a(bib var1) {
        this.b = var1;
    }

    public void a(String var1) {
        this.b.a(var1);
    }

    public void b(String var1) {
        this.b.b(var1);
    }

    public bby b() {
        return this.b.h();
    }

    public boolean c() {
        return this.b.i();
    }

    public void a() {
    }

    public void a(bdj var1) {
    }

    public void d() {
    }
}

