import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class lv extends IOException {
    private final List a = Lists.newArrayList();
    private final String b;

    public lv(String var1) {
        this.a.add(new lx(null));
        this.b = var1;
    }

    public lv(String var1, Throwable var2) {
        super(var2);
        this.a.add(new lx(null));
        this.b = var1;
    }

    public void a(String var1) {
        lx.a((lx)this.a.get(0), var1);
    }

    public void b(String var1) {
        lx.b((lx)this.a.get(0), var1);
        this.a.add(0, new lx(null));
    }

    @Override
    public String getMessage() {
        return "Invalid " + ((lx)this.a.get(this.a.size() - 1)).toString() + ": " + this.b;
    }

    public static lv a(Exception var0) {
        if (var0 instanceof lv) {
            return (lv)var0;
        }

        String var1 = var0.getMessage();
        if (var0 instanceof FileNotFoundException) {
            var1 = "File not found";
        }

        return new lv(var1, var0);
    }
}

