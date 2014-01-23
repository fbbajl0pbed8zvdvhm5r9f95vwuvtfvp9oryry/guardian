import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bzp {
    private static final Gson a = new Gson();
    private final String b;
    private String c;
    private Map d;

    public bzp(String var1, String var2) {
        this.b = var1;
        this.c = var2;
    }

    public bzp(String var1) {
        this(var1, null);
    }

    public void a(String var1) {
        this.c = var1;
    }

    public String a() {
        return this.c == null ? this.b : this.c;
    }

    public void a(String var1, String var2) {
        if (this.d == null) {
            this.d = Maps.newHashMap();
        }

        if (this.d.size() > 50) {
            throw new IllegalArgumentException("Metadata payload is full, cannot add more to it!");
        }

        if (var1 == null) {
            throw new IllegalArgumentException("Metadata payload key cannot be null!");
        }

        if (var1.length() > 255) {
            throw new IllegalArgumentException("Metadata payload key is too long!");
        }

        if (var2 == null) {
            throw new IllegalArgumentException("Metadata payload value cannot be null!");
        }

        if (var2.length() > 255) {
            throw new IllegalArgumentException("Metadata payload value is too long!");
        }

        this.d.put(var1, var2);
    }

    public String b() {
        return this.d != null && !this.d.isEmpty() ? a.toJson(this.d) : null;
    }

    public String c() {
        return this.b;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("name", this.b).add("description", this.c).add("data", this.b()).toString();
    }
}

