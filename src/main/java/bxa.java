import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class bxa implements bwo {
    private final Map a = Maps.newHashMap();
    private final bwp b;
    private final InputStream c;
    private final InputStream d;
    private final bxl e;
    private boolean f;
    private JsonObject g;

    public bxa(bwp var1, InputStream var2, InputStream var3, bxl var4) {
        this.b = var1;
        this.c = var2;
        this.d = var3;
        this.e = var4;
    }

    @Override
    public InputStream b() {
        return this.c;
    }

    @Override
    public boolean c() {
        return this.d != null;
    }

    @Override
    public bxj a(String var1) {
        if (!this.c()) {
            return null;
        }

        if (this.g == null && !this.f) {
            this.f = true;
            BufferedReader var2 = null;

            try {
                var2 = new BufferedReader(new InputStreamReader(this.d));
                this.g = new JsonParser().parse(var2).getAsJsonObject();
            } finally {
                IOUtils.closeQuietly(var2);
            }
        }

        bxj var6 = (bxj)this.a.get(var1);
        if (var6 == null) {
            var6 = this.e.a(var1, this.g);
        }

        return var6;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof bxa) {
            bxa var2 = (bxa)var1;
            return this.b != null ? this.b.equals(var2.b) : var2.b == null;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.b == null ? 0 : this.b.hashCode();
    }
}

