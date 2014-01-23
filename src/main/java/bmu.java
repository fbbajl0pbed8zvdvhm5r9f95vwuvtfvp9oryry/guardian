import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bmu implements aqw {
    private static final Logger a = LogManager.getLogger();
    private aqz b;
    private pu c = new pu();
    private List d = Lists.newArrayList();
    private ahn e;

    public bmu(ahn var1) {
        this.b = new aqy(var1, 0, 0);
        this.e = var1;
    }

    @Override
    public boolean a(int var1, int var2) {
        return true;
    }

    public void b(int var1, int var2) {
        aqz var3 = this.d(var1, var2);
        if (!var3.f()) {
            var3.d();
        }

        this.c.d(ahg.a(var1, var2));
        this.d.remove(var3);
    }

    @Override
    public aqz c(int var1, int var2) {
        aqz var3 = new aqz(this.e, var1, var2);
        this.c.a(ahg.a(var1, var2), var3);
        this.d.add(var3);
        var3.c(true);
        return var3;
    }

    @Override
    public aqz d(int var1, int var2) {
        aqz var3 = (aqz)this.c.a(ahg.a(var1, var2));
        return var3 == null ? this.b : var3;
    }

    @Override
    public boolean a(boolean var1, qb var2) {
        return true;
    }

    @Override
    public void c() {
    }

    @Override
    public boolean d() {
        long var1 = System.currentTimeMillis();

        for (aqz var4 : this.d) {
            var4.b(System.currentTimeMillis() - var1 > 5L);
        }

        if (System.currentTimeMillis() - var1 > 100L) {
            a.info("Warning: Clientside chunk ticking took {} ms", new Object[]{System.currentTimeMillis() - var1});
        }

        return false;
    }

    @Override
    public boolean e() {
        return false;
    }

    @Override
    public void a(aqw var1, int var2, int var3) {
    }

    @Override
    public String f() {
        return "MultiplayerChunkCache: " + this.c.a() + ", " + this.d.size();
    }

    @Override
    public List a(st var1, cw var2) {
        return null;
    }

    @Override
    public cw a(ahn var1, String var2, cw var3) {
        return null;
    }

    @Override
    public int g() {
        return this.d.size();
    }

    @Override
    public void e(int var1, int var2) {
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

