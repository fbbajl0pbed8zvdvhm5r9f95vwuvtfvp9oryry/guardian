import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bxg implements bwr {
    private static final Logger b = LogManager.getLogger();
    private final bxl c;
    private String d;
    protected static final bxh a = new bxh();
    private Map e = Maps.newHashMap();

    public bxg(bxl var1, String var2) {
        this.c = var1;
        this.d = var2;
        bxe.a(a);
    }

    public void a(List var1) {
        this.e.clear();

        for (bws var3 : var1) {
            try {
                bxt var4 = (bxt)var3.a(this.c, "language");
                if (var4 != null) {
                    for (bxf var6 : var4.a()) {
                        if (!this.e.containsKey(var6.a())) {
                            this.e.put(var6.a(), var6);
                        }
                    }
                }
            } catch (RuntimeException var7) {
                b.warn("Unable to parse metadata section of resourcepack: " + var3.b(), var7);
            } catch (IOException var8) {
                b.warn("Unable to parse metadata section of resourcepack: " + var3.b(), var8);
            }
        }
    }

    @Override
    public void a(bwq var1) {
        ArrayList var2 = Lists.newArrayList("en_US");
        if (!"en_US".equals(this.d)) {
            var2.add(this.d);
        }

        a.a(var1, var2);
        dx.a(a.a);
    }

    public boolean a() {
        return a.a();
    }

    public boolean b() {
        return this.c() != null && this.c().b();
    }

    public void a(bxf var1) {
        this.d = var1.a();
    }

    public bxf c() {
        return this.e.containsKey(this.d) ? (bxf)this.e.get(this.d) : (bxf)this.e.get("en_US");
    }

    public SortedSet d() {
        return Sets.newTreeSet(this.e.values());
    }
}

