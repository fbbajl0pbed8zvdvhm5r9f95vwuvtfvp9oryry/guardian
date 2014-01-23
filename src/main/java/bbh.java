import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class bbh {
    private final bbm a;
    private final String b;
    private final bbr c;
    private String d;

    public bbh(bbm var1, String var2, bbr var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var2;
    }

    @Environment(EnvType.CLIENT)
    public bbm a() {
        return this.a;
    }

    public String b() {
        return this.b;
    }

    public bbr c() {
        return this.c;
    }

    public String d() {
        return this.d;
    }

    public void a(String var1) {
        this.d = var1;
        this.a.b(this);
    }
}

