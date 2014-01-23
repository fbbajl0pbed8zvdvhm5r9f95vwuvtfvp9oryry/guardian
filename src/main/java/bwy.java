import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bwy implements bwn {
    private static final Logger a = LogManager.getLogger();
    private static final Joiner b = Joiner.on(", ");
    private final Map c = Maps.newHashMap();
    private final List d = Lists.newArrayList();
    private final Set e = Sets.newLinkedHashSet();
    private final bxl f;

    public bwy(bxl var1) {
        this.f = var1;
    }

    public void a(bws var1) {
        for (String var3 : var1.c()) {
            this.e.add(var3);
            bwi var4 = (bwi)this.c.get(var3);
            if (var4 == null) {
                var4 = new bwi(this.f);
                this.c.put(var3, var4);
            }

            var4.a(var1);
        }
    }

    @Override
    public Set a() {
        return this.e;
    }

    @Override
    public bwo a(bwp var1) {
        bwq var2 = (bwq)this.c.get(var1.b());
        if (var2 != null) {
            return var2.a(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    @Override
    public List b(bwp var1) {
        bwq var2 = (bwq)this.c.get(var1.b());
        if (var2 != null) {
            return var2.b(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    private void b() {
        this.c.clear();
        this.e.clear();
    }

    @Override
    public void a(List var1) {
        this.b();
        a.info("Reloading ResourceManager: " + b.join(Iterables.transform(var1, new bwz(this))));

        for (bws var3 : var1) {
            this.a(var3);
        }

        this.c();
    }

    @Override
    public void a(bwr var1) {
        this.d.add(var1);
        var1.a(this);
    }

    private void c() {
        for (bwr var2 : this.d) {
            var2.a(this);
        }
    }
}

