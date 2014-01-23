import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ArrayUtils;

public class gw extends gf {
    private String[] a;

    public gw() {
    }

    public gw(String[] var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = new String[var1.b()];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.c(32767);
        }
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a.length);

        for (String var5 : this.a) {
            var1.a(var5);
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String[] c() {
        return this.a;
    }

    @Override
    public String b() {
        return String.format("candidates='%s'", ArrayUtils.toString(this.a));
    }
}

