import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class bgz extends bgh {
    private boolean u;

    public bgz(aac var1) {
        super(var1);
    }

    @Override
    public void t_() {
        super.t_();
        if (!this.k.h.aS().isEmpty()) {
            this.i = 160 + (this.l - this.f - 200) / 2;
            this.u = true;
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        if (this.u) {
            this.g();
        }
    }

    private void g() {
        int var1 = this.i - 124;
        int var2 = this.r;
        short var3 = 166;
        Collection var4 = this.k.h.aS();
        if (!var4.isEmpty()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            int var5 = 33;
            if (var4.size() > 5) {
                var5 = 132 / (var4.size() - 1);
            }

            for (rq var7 : this.k.h.aS()) {
                rp var8 = rp.a[var7.a()];
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.k.P().a(a);
                this.b(var1, var2, 0, 166, 140, 32);
                if (var8.d()) {
                    int var9 = var8.e();
                    this.b(var1 + 6, var2 + 7, 0 + var9 % 8 * 18, 198 + var9 / 8 * 18, 18, 18);
                }

                String var11 = bxe.a(var8.a());
                if (var7.c() == 1) {
                    var11 = var11 + " " + bxe.a("enchantment.level.2");
                } else if (var7.c() == 2) {
                    var11 = var11 + " " + bxe.a("enchantment.level.3");
                } else if (var7.c() == 3) {
                    var11 = var11 + " " + bxe.a("enchantment.level.4");
                }

                this.q.a(var11, var1 + 10 + 18, var2 + 6, 16777215);
                String var10 = rp.a(var7);
                this.q.a(var10, var1 + 10 + 18, var2 + 6 + 10, 8355711);
                var2 += var5;
            }
        }
    }
}

