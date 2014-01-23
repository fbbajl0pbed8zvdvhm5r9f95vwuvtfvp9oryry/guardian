import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzj extends ds {
    private Map a;

    @Override
    protected Map a() {
        this.a = Maps.newHashMap();
        return this.a;
    }

    public void a(bze var1) {
        this.a(var1.c(), var1);
    }

    public void c() {
        this.a.clear();
    }
}

