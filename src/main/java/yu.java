import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class yu implements agw {
    private abe a;
    private zh b;
    private agy c;
    private fv d;

    public yu(zh var1, fv var2) {
        this.b = var1;
        this.d = var2;
        this.a = new abe(var1, this);
    }

    @Override
    public zh n_() {
        return this.b;
    }

    @Override
    public void a_(zh var1) {
    }

    @Override
    public agy b(zh var1) {
        return this.c;
    }

    @Override
    public void a(agy var1) {
        this.c = var1;
    }

    @Override
    public void a(agx var1) {
        var1.g();
    }

    @Override
    public void a_(ado var1) {
    }

    @Override
    public fv c_() {
        return this.d != null ? this.d : new gd("entity.Villager.name");
    }
}

