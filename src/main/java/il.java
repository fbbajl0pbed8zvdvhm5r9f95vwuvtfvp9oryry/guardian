import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class il extends gf {
    private int a;
    private List b;

    public il() {
    }

    public il(int var1, ta var2, boolean var3) {
        this.a = var1;
        if (var3) {
            this.b = var2.c();
        } else {
            this.b = var2.b();
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.b();
        this.b = ta.b(var1);
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a);
        ta.a(this.b, var1);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public List c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int d() {
        return this.a;
    }
}

