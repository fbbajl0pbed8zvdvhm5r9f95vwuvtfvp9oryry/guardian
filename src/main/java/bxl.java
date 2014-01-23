import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxl {
    private final dr a = new ds();
    private final GsonBuilder b = new GsonBuilder();
    private Gson c;

    public bxl() {
        this.b.registerTypeHierarchyAdapter(fv.class, new fw());
        this.b.registerTypeHierarchyAdapter(fz.class, new gb());
        this.b.registerTypeAdapterFactory(new pw());
    }

    public void a(bxk var1, Class var2) {
        this.a.a(var1.a(), new bxn(this, var1, var2, null));
        this.b.registerTypeAdapter(var2, var1);
        this.c = null;
    }

    public bxj a(String var1, JsonObject var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("Metadata section name cannot be null");
        } else if (!var2.has(var1)) {
            return null;
        } else if (!var2.get(var1).isJsonObject()) {
            throw new IllegalArgumentException("Invalid metadata for '" + var1 + "' - expected object, found " + var2.get(var1));
        } else {
            bxn var3 = (bxn)this.a.a(var1);
            if (var3 == null) {
                throw new IllegalArgumentException("Don't know how to handle metadata section '" + var1 + "'");
            } else {
                return this.a().fromJson(var2.getAsJsonObject(var1), var3.b);
            }
        }
    }

    private Gson a() {
        if (this.c == null) {
            this.c = this.b.create();
        }

        return this.c;
    }
}

