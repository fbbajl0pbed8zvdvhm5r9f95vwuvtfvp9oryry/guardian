import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvf {
    private static final Logger a = LogManager.getLogger();
    private static bvf b;

    public static void a() {
        b = new bvf();
    }

    public static bvf b() {
        return b;
    }

    private bvf() {
    }

    public void a(bva var1) {
        var1.f().b(var1);
        var1.e().b(var1);
        cbj.e(var1.h());
    }

    public int c() {
        int var1 = cbj.d();
        if (var1 <= 0) {
            throw new lv("Could not create shader program (returned program ID " + var1 + ")");
        } else {
            return var1;
        }
    }

    public void b(bva var1) {
        var1.f().a(var1);
        var1.e().a(var1);
        cbj.f(var1.h());
        int var2 = cbj.a(var1.h(), cbj.o);
        if (var2 == 0) {
            a.warn("Error encountered when linking program containing VS " + var1.e().a() + " and FS " + var1.f().a() + ". Log output:");
            a.warn(cbj.e(var1.h(), 32768));
        }
    }
}

