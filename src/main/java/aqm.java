import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aqm extends app {
    public String[] a = new String[]{"", "", "", ""};
    public int f = -1;
    private boolean g = true;
    private zh h;

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Text1", this.a[0]);
        var1.a("Text2", this.a[1]);
        var1.a("Text3", this.a[2]);
        var1.a("Text4", this.a[3]);
    }

    @Override
    public void a(ea var1) {
        this.g = false;
        super.a(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            this.a[var2] = var1.j("Text" + (var2 + 1));
            if (this.a[var2].length() > 15) {
                this.a[var2] = this.a[var2].substring(0, 15);
            }
        }
    }

    @Override
    public gf s() {
        String[] var1 = new String[4];
        System.arraycopy(this.a, 0, var1, 0, 4);
        return new iw(this.c, var1);
    }

    public boolean a() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public void a(boolean var1) {
        this.g = var1;
        if (!var1) {
            this.h = null;
        }
    }

    public void a(zh var1) {
        this.h = var1;
    }

    public zh b() {
        return this.h;
    }
}

