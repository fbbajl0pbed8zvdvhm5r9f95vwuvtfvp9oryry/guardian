import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class gq extends gf {
    private Map a;

    public gq() {
    }

    public gq(Map var1) {
        this.a = var1;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        int var2 = var1.b();
        this.a = Maps.newHashMap();

        for (int var3 = 0; var3 < var2; var3++) {
            oy var4 = pg.a(var1.c(32767));
            int var5 = var1.b();
            if (var4 != null) {
                this.a.put(var4, var5);
            }
        }
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a.size());

        for (Entry var3 : this.a.entrySet()) {
            var1.a(((oy)var3.getKey()).e);
            var1.b((Integer)var3.getValue());
        }
    }

    @Override
    public String b() {
        return String.format("count=%d", this.a.size());
    }

    @Environment(EnvType.CLIENT)
    public Map c() {
        return this.a;
    }
}

