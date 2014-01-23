import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kc extends gf {
    private cw a;
    private String[] b;

    public kc() {
    }

    @Environment(EnvType.CLIENT)
    public kc(cw var1, String[] var2) {
        this.a = var1;
        this.b = new String[]{var2[0], var2[1], var2[2], var2[3]};
    }

    @Override
    public void a(fk var1) {
        this.a = var1.a();
        this.b = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.b[var2] = var1.c(15);
        }
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.a(this.b[var2]);
        }
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public cw c() {
        return this.a;
    }

    public String[] d() {
        return this.b;
    }
}

