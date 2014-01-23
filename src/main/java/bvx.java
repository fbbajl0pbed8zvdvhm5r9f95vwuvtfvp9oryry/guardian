import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvx implements bwb, bwr {
    private static final Logger a = LogManager.getLogger();
    private final Map b = Maps.newHashMap();
    private final Map c = Maps.newHashMap();
    private final List d = Lists.newArrayList();
    private final Map e = Maps.newHashMap();
    private bwq f;

    public bvx(bwq var1) {
        this.f = var1;
    }

    public void a(bwp var1) {
        bvz var2 = (bvz)this.b.get(var1);
        if (var2 == null) {
            var2 = new bvm(var1);
            this.a(var1, var2);
        }

        bwa.b(var2.b());
    }

    public bwp a(int var1) {
        return (bwp)this.c.get(var1);
    }

    public boolean a(bwp var1, bvr var2) {
        if (this.a(var1, (bwc)var2)) {
            this.c.put(var2.a(), var1);
            return true;
        } else {
            return false;
        }
    }

    public boolean a(bwp var1, bwc var2) {
        if (this.a(var1, (bvz)var2)) {
            this.d.add(var2);
            return true;
        } else {
            return false;
        }
    }

    public boolean a(bwp var1, bvz var2) {
        boolean var3 = true;

        try {
            var2.a(this.f);
        } catch (IOException var8) {
            a.warn("Failed to load texture: " + var1, var8);
            var2 = bwa.a;
            this.b.put(var1, var2);
            var3 = false;
        } catch (Throwable var9) {
            b var5 = b.a(var9, "Registering texture");
            j var6 = var5.a("Resource location being registered");
            bvz var7 = var2;
            var6.a("Resource location", var1);
            var6.a("Texture object class", new bvy(this, var7));
            throw new q(var5);
        }

        this.b.put(var1, var2);
        return var3;
    }

    public bvz b(bwp var1) {
        return (bvz)this.b.get(var1);
    }

    public bwp a(String var1, bvi var2) {
        Integer var3 = (Integer)this.e.get(var1);
        if (var3 == null) {
            var3 = 1;
        } else {
            var3 = var3 + 1;
        }

        this.e.put(var1, var3);
        bwp var4 = new bwp(String.format("dynamic/%s_%d", var1, var3));
        this.a(var4, var2);
        return var4;
    }

    @Override
    public void e() {
        for (bwb var2 : this.d) {
            var2.e();
        }
    }

    public void c(bwp var1) {
        bvz var2 = this.b(var1);
        if (var2 != null) {
            bwa.a(var2.b());
        }
    }

    @Override
    public void a(bwq var1) {
        for (Entry var3 : this.b.entrySet()) {
            this.a((bwp)var3.getKey(), (bvz)var3.getValue());
        }
    }
}

