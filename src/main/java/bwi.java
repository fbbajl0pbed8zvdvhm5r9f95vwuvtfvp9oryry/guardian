import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwi implements bwq {
    protected final List a = Lists.newArrayList();
    private final bxl b;

    public bwi(bxl var1) {
        this.b = var1;
    }

    public void a(bws var1) {
        this.a.add(var1);
    }

    @Override
    public Set a() {
        return null;
    }

    @Override
    public bwo a(bwp var1) {
        bws var2 = null;
        bwp var3 = c(var1);

        for (int var4 = this.a.size() - 1; var4 >= 0; var4--) {
            bws var5 = (bws)this.a.get(var4);
            if (var2 == null && var5.b(var3)) {
                var2 = var5;
            }

            if (var5.b(var1)) {
                InputStream var6 = null;
                if (var2 != null) {
                    var6 = var2.a(var3);
                }

                return new bxa(var1, var5.a(var1), var6, this.b);
            }
        }

        throw new FileNotFoundException(var1.toString());
    }

    @Override
    public List b(bwp var1) {
        ArrayList var2 = Lists.newArrayList();
        bwp var3 = c(var1);

        for (bws var5 : this.a) {
            if (var5.b(var1)) {
                InputStream var6 = var5.b(var3) ? var5.a(var3) : null;
                var2.add(new bxa(var1, var5.a(var1), var6, this.b));
            }
        }

        if (var2.isEmpty()) {
            throw new FileNotFoundException(var1.toString());
        } else {
            return var2;
        }
    }

    static bwp c(bwp var0) {
        return new bwp(var0.b(), var0.a() + ".mcmeta");
    }
}

