import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bht extends bic {
    private final String c;
    private final cba d;

    public bht(bhs var1, String var2, cba var3) {
        this.a = var1;
        this.c = var2;
        this.d = var3;
    }

    @Override
    public void run() {
        String var1 = bxe.a("mco.create.world.wait");
        this.b(var1);
        bda var2 = bhs.a(this.a).M();
        cai var3 = new cai(var2.a(), var2.c(), "14w04a", bby.B().O());

        try {
            if (this.d != null) {
                var3.a(this.c, this.d.a);
            } else {
                var3.a(this.c, "-1");
            }

            bhs.c(this.a).a(bhs.b(this.a));
        } catch (cbd var5) {
            bhs.g().error("Couldn't create world");
            this.a(var5.toString());
        } catch (UnsupportedEncodingException var6) {
            bhs.g().error("Couldn't create world");
            this.a(var6.getLocalizedMessage());
        } catch (IOException var7) {
            bhs.g().error("Could not parse response creating world");
            this.a(var7.getLocalizedMessage());
        } catch (Exception var8) {
            bhs.g().error("Could not create world");
            this.a(var8.getLocalizedMessage());
        }
    }
}

