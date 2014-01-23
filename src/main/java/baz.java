import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class baz extends bba {
    public baz() {
        super(null);
    }

    @Override
    public azu a(Class var1, String var2) {
        return (azu)this.a.get(var2);
    }

    @Override
    public void a(String var1, azu var2) {
        this.a.put(var1, var2);
    }

    @Override
    public void a() {
    }

    @Override
    public int a(String var1) {
        return 0;
    }
}

