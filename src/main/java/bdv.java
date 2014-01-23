import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bdv implements bds {
    private final bby a = bby.B();
    private final bdj b;
    private final bdj c;

    public bdv(bdj var1, bdj var2) {
        this.b = var1;
        this.c = var2;
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        if (this.b != null) {
            this.b.i = var3;
            this.b.a(this.a, var7, var8);
        }

        if (this.c != null) {
            this.c.i = var3;
            this.c.a(this.a, var7, var8);
        }
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.b.c(this.a, var2, var3)) {
            if (this.b instanceof bdt) {
                this.a.u.a(((bdt)this.b).c(), 1);
                this.b.j = this.a.u.c(bcu.a(this.b.k));
            }

            return true;
        } else if (this.c != null && this.c.c(this.a, var2, var3)) {
            if (this.c instanceof bdt) {
                this.a.u.a(((bdt)this.c).c(), 1);
                this.c.j = this.a.u.c(bcu.a(this.c.k));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.b != null) {
            this.b.a(var2, var3);
        }

        if (this.c != null) {
            this.c.a(var2, var3);
        }
    }
}

