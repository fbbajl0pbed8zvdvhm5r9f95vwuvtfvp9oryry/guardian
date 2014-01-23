import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsg extends bsb {
    private bri b = (bri)bqe.a.a(ajz.K);
    private brg c = (brg)bqe.a.a(ajz.J);

    public void a(aqu var1, double var2, double var4, double var6, float var8) {
        aju var9 = var1.a();
        if (var9.o() != ayc.a && !(var1.a(var8) >= 1.0F)) {
            bpw var10 = bpw.a;
            this.a(bvr.b);
            bbw.a();
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3042);
            GL11.glDisable(2884);
            if (bby.y()) {
                GL11.glShadeModel(7425);
            } else {
                GL11.glShadeModel(7424);
            }

            var10.b();
            cw var11 = var1.w();
            var10.b(
                (double)((float)var2 - var11.n() + var1.b(var8)),
                (double)((float)var4 - var11.o() + var1.c(var8)),
                (double)((float)var6 - var11.p() + var1.d(var8))
            );
            var10.b(1.0F, 1.0F, 1.0F);
            if (var9 == ajz.K && var1.a(var8) < 0.5F) {
                this.b.a(var9, var11, false);
            } else if (var1.d() && !var1.b()) {
                ajz.K.a(((aqp)var9).h());
                this.b.a(ajz.K, var11, var1.a(var8) < 0.5F);
                ajz.K.h();
                var10.b((double)((float)var2 - var11.n()), (double)((float)var4 - var11.o()), (double)((float)var6 - var11.p()));
                this.c.d(var9, var11);
            } else {
                bqe.a.a(var9, var11);
            }

            var10.b(0.0, 0.0, 0.0);
            var10.a();
            bbw.b();
        }
    }
}

