import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class bjy extends bdr {
    protected final bby k;
    protected final List l;

    public bjy(bby var1, int var2, int var3, List var4) {
        super(var1, var2, var3, 32, var3 - 55 + 4, 36);
        this.k = var1;
        this.l = var4;
        this.i = false;
        this.a(true, (int)(var1.l.a * 1.5F));
    }

    @Override
    protected void a(int var1, int var2, bpw var3) {
        String var4 = a.t + "" + a.r + this.k();
        this.k.l.b(var4, var1 + this.a / 2 - this.k.l.a(var4) / 2, Math.min(this.b + 3, var2), 16777215);
    }

    protected abstract String k();

    public List l() {
        return this.l;
    }

    @Override
    protected int b() {
        return this.l().size();
    }

    public bju c(int var1) {
        return (bju)this.l().get(var1);
    }

    @Override
    public int c() {
        return this.a;
    }

    @Override
    protected int d() {
        return this.d - 6;
    }
}

