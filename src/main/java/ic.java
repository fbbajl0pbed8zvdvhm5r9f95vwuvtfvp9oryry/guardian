import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ic extends gf {
    private String a;
    private boolean b;
    private int c;

    public ic() {
    }

    public ic(String var1, boolean var2, int var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(16);
        this.b = var1.readBoolean();
        this.c = var1.b();
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        var1.writeBoolean(this.b);
        var1.b(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public boolean d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public int e() {
        return this.c;
    }
}

