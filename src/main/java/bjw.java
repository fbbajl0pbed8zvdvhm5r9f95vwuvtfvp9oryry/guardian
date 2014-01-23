import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjw extends bju {
    private final bwx c;

    public bjw(bjt var1, bwx var2) {
        super(var1);
        this.c = var2;
    }

    @Override
    protected void c() {
        this.c.a(this.a.P());
    }

    @Override
    protected String a() {
        return this.c.e();
    }

    @Override
    protected String b() {
        return this.c.d();
    }

    public bwx i() {
        return this.c;
    }
}

