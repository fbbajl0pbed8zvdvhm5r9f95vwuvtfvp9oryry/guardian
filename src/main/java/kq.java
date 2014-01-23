import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kq extends gf {
    private static final Gson a = new GsonBuilder()
        .registerTypeAdapter(kv.class, new kw())
        .registerTypeAdapter(ks.class, new kt())
        .registerTypeAdapter(kr.class, new ku())
        .registerTypeHierarchyAdapter(fv.class, new fw())
        .registerTypeHierarchyAdapter(fz.class, new gb())
        .registerTypeAdapterFactory(new pw())
        .create();
    private kr b;

    public kq() {
    }

    public kq(kr var1) {
        this.b = var1;
    }

    @Override
    public void a(fk var1) {
        this.b = a.fromJson(var1.c(32767), kr.class);
    }

    @Override
    public void b(fk var1) {
        var1.a(a.toJson(this.b));
    }

    public void a(ko var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public kr c() {
        return this.b;
    }

    @Override
    public boolean a() {
        return true;
    }
}

