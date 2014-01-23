import com.google.gson.JsonParseException;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bjv extends bju {
    private static final Logger c = LogManager.getLogger();
    private final bws d = this.a.R().b;
    private final bwp e;

    public bjv(bjt var1) {
        super(var1);

        bvi var2;
        try {
            var2 = new bvi(this.d.a());
        } catch (IOException var4) {
            var2 = bwa.a;
        }

        this.e = this.a.P().a("texturepackicon", var2);
    }

    @Override
    protected String a() {
        try {
            bxv var1 = (bxv)this.d.a(this.a.R().c, "pack");
            if (var1 != null) {
                return var1.a().d();
            }
        } catch (JsonParseException var2) {
            c.error("Couldn't load metadata info", var2);
        } catch (IOException var3) {
            c.error("Couldn't load metadata info", var3);
        }

        return a.m + "Missing " + "pack.mcmeta" + " :(";
    }

    @Override
    protected boolean e() {
        return false;
    }

    @Override
    protected boolean f() {
        return false;
    }

    @Override
    protected boolean g() {
        return false;
    }

    @Override
    protected boolean h() {
        return false;
    }

    @Override
    protected String b() {
        return "Default";
    }

    @Override
    protected void c() {
        this.a.P().a(this.e);
    }

    @Override
    protected boolean d() {
        return false;
    }
}

