import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxx implements bxj {
    private final boolean a;
    private final boolean b;
    private final List c;

    public bxx(boolean var1, boolean var2, List var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    public boolean a() {
        return this.a;
    }

    public boolean b() {
        return this.b;
    }

    public List c() {
        return Collections.unmodifiableList(this.c);
    }
}

