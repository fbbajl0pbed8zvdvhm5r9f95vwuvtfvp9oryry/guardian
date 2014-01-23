import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class pz {
    private static final Logger b = LogManager.getLogger();
    private final List c = Lists.newArrayList();
    private final List d = Lists.newArrayList();
    public boolean a;
    private String e = "";
    private final Map f = Maps.newHashMap();

    public void a() {
        this.f.clear();
        this.e = "";
        this.c.clear();
    }

    public void a(String var1) {
        if (this.a) {
            if (this.e.length() > 0) {
                this.e = this.e + ".";
            }

            this.e = this.e + var1;
            this.c.add(this.e);
            this.d.add(System.nanoTime());
        }
    }

    public void b() {
        if (this.a) {
            long var1 = System.nanoTime();
            long var3 = (Long)this.d.remove(this.d.size() - 1);
            this.c.remove(this.c.size() - 1);
            long var5 = var1 - var3;
            if (this.f.containsKey(this.e)) {
                this.f.put(this.e, (Long)this.f.get(this.e) + var5);
            } else {
                this.f.put(this.e, var5);
            }

            if (var5 > 100000000L) {
                b.warn("Something's taking too long! '" + this.e + "' took aprox " + var5 / 1000000.0 + " ms");
            }

            this.e = !this.c.isEmpty() ? (String)this.c.get(this.c.size() - 1) : "";
        }
    }

    public List b(String var1) {
        if (!this.a) {
            return null;
        }

        String var2 = var1;
        long var3 = this.f.containsKey("root") ? (Long)this.f.get("root") : 0L;
        long var5 = this.f.containsKey(var1) ? (Long)this.f.get(var1) : -1L;
        ArrayList var7 = Lists.newArrayList();
        if (var1.length() > 0) {
            var1 = var1 + ".";
        }

        long var8 = 0L;

        for (String var11 : this.f.keySet()) {
            if (var11.length() > var1.length() && var11.startsWith(var1) && var11.indexOf(".", var1.length() + 1) < 0) {
                var8 += this.f.get(var11);
            }
        }

        float var20 = (float)var8;
        if (var8 < var5) {
            var8 = var5;
        }

        if (var3 < var8) {
            var3 = var8;
        }

        for (String var12 : this.f.keySet()) {
            if (var12.length() > var1.length() && var12.startsWith(var1) && var12.indexOf(".", var1.length() + 1) < 0) {
                long var13 = (Long)this.f.get(var12);
                double var15 = var13 * 100.0 / var8;
                double var17 = var13 * 100.0 / var3;
                String var19 = var12.substring(var1.length());
                var7.add(new qa(var19, var15, var17));
            }
        }

        for (String var23 : this.f.keySet()) {
            this.f.put(var23, (Long)this.f.get(var23) * 999L / 1000L);
        }

        if ((float)var8 > var20) {
            var7.add(new qa("unspecified", ((float)var8 - var20) * 100.0 / var8, ((float)var8 - var20) * 100.0 / var3));
        }

        Collections.sort(var7);
        var7.add(0, new qa(var2, 100.0, var8 * 100.0 / var3));
        return var7;
    }

    public void c(String var1) {
        this.b();
        this.a(var1);
    }

    public String c() {
        return this.c.size() == 0 ? "[UNKNOWN]" : (String)this.c.get(this.c.size() - 1);
    }
}

