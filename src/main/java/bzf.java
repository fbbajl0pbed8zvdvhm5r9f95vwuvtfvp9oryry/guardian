import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bzf implements bwr, mk {
    private static final Logger b = LogManager.getLogger();
    private static final Gson c = new GsonBuilder().registerTypeAdapter(byf.class, new byi()).create();
    private static final ParameterizedType d = new bzg();
    public static final byy a = new byy(new bwp("meta:missing_sound"), 0.0, 0.0, false);
    private final bzj e = new bzj();
    private final byz f;
    private final bwq g;

    public bzf(bwq var1, bcr var2) {
        this.g = var1;
        this.f = new byz(this, var2);
    }

    @Override
    public void a(bwq var1) {
        this.f.a();
        this.e.c();

        for (String var3 : var1.a()) {
            try {
                List var4 = var1.b(new bwp(var3, "sounds.json"));

                for (int var5 = var4.size() - 1; var5 >= 0; var5--) {
                    bwo var6 = (bwo)var4.get(var5);

                    try {
                        Map var7 = c.fromJson(new InputStreamReader(var6.b()), d);

                        for (Entry var9 : var7.entrySet()) {
                            this.a(new bwp(var3, (String)var9.getKey()), (byf)var9.getValue());
                        }
                    } catch (RuntimeException var10) {
                        b.warn("Invalid sounds.json", var10);
                    }
                }
            } catch (IOException var11) {
            }
        }
    }

    private void a(bwp var1, byf var2) {
        bze var3;
        if (this.e.d(var1) && !var2.b()) {
            var3 = (bze)this.e.a(var1);
        } else {
            var3 = new bze(var1, 1.0, 1.0, var2.c());
            this.e.a(var3);
        }

        for (byg var5 : var2.a()) {
            String var6 = var5.a();
            bwp var7 = new bwp(var6);
            String var8 = var6.contains(":") ? var7.b() : var1.b();
            bzk var9;
            switch (var5.e()) {
                case a:
                    bwp var10 = new bwp(var8, "sounds/" + var7.a() + ".ogg");

                    try {
                        this.g.a(var10);
                    } catch (FileNotFoundException var12) {
                        b.warn("File {} does not exist, cannot add it to event {}", var10, var1);
                        continue;
                    } catch (IOException var13) {
                        b.warn("Could not load sound file " + var10 + ", cannot add it to event " + var1, var13);
                        continue;
                    }

                    var9 = new bzl(new byy(var10, var5.c(), var5.b(), var5.f()), var5.d());
                    break;
                case b:
                    var9 = new bzh(this, var8, var5);
                    break;
                default:
                    throw new IllegalStateException("IN YOU FACE");
            }

            var3.a(var9);
        }
    }

    public bze a(bwp var1) {
        return (bze)this.e.a(var1);
    }

    public void a(byj var1) {
        this.f.c(var1);
    }

    public void a(byj var1, int var2) {
        this.f.a(var1, var2);
    }

    public void a(zh var1, float var2) {
        this.f.a(var1, var2);
    }

    public void b() {
        this.f.e();
    }

    public void c() {
        this.f.c();
    }

    public void d() {
        this.f.b();
    }

    @Override
    public void a() {
        this.f.d();
    }

    public void e() {
        this.f.f();
    }

    public void a(bye var1, float var2) {
        if (var1 == bye.a && var2 <= 0.0F) {
            this.c();
        }

        this.f.a(var1, var2);
    }

    public void b(byj var1) {
        this.f.b(var1);
    }

    public bze a(bye... var1) {
        ArrayList var2 = Lists.newArrayList();

        for (bwp var4 : this.e.b()) {
            bze var5 = (bze)this.e.a(var4);
            if (ArrayUtils.contains(var1, var5.d())) {
                var2.add(var5);
            }
        }

        return var2.isEmpty() ? null : (bze)var2.get(new Random().nextInt(var2.size()));
    }

    public boolean c(byj var1) {
        return this.f.a(var1);
    }
}

