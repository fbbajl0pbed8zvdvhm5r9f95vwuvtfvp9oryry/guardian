import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bth extends btf {
    public bth() {
        this.c = 0.5F;
    }

    public void a(xi var1, double var2, double var4, double var6, float var8, float var9) {
        ahn var10 = var1.e();
        aju var11 = var1.f();
        cw var12 = new cw(var1);
        int var13 = var12.n();
        int var14 = var12.o();
        int var15 = var12.p();
        if (var11 != null && var11 != var10.c(var12)) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            this.b(var1);
            GL11.glDisable(2896);
            if (var11 instanceof ajm) {
                bqe.a.b(var10);
                bpz var16 = (bpz)bqe.a.a(ajz.bQ);
                bpw var17 = bpw.a;
                var17.b();
                var17.b((double)(-var13 - 0.5F), (double)(-var14 - 0.5F), (double)(-var15 - 0.5F));
                var16.a((ajm)var11, var12, var1.a);
                var17.b(0.0, 0.0, 0.0);
                var17.a();
                bqe.a.a();
            } else if (var11 instanceof alg) {
                bqe.a.b(var10);
                bqs var18 = (bqs)bqe.a.a(ajz.bt);
                bpw var19 = bpw.a;
                var19.b();
                var19.b((double)(-var13 - 0.5F), (double)(-var14 - 0.5F), (double)(-var15 - 0.5F));
                var18.a((alg)var11, var12);
                var19.b(0.0, 0.0, 0.0);
                var19.a();
                bqe.a.a();
            } else {
                bqe.a.a(var11).a(var11);
                bqe.a.a(var11).a(var11, var10, var12, var1.a);
            }

            GL11.glEnable(2896);
            GL11.glPopMatrix();
        }
    }

    protected bwp a(xi var1) {
        return bvr.b;
    }
}

