import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bti extends btf {
    private float a;

    public bti(float var1) {
        this.a = var1;
    }

    public void a(zo var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        this.b(var1);
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        float var10 = this.a;
        GL11.glScalef(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
        qu var11 = adp.bz.b_(0);
        bpw var12 = bpw.a;
        float var13 = var11.c();
        float var14 = var11.d();
        float var15 = var11.e();
        float var16 = var11.f();
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.25F;
        GL11.glRotatef(180.0F - this.b.j, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.b.k, 1.0F, 0.0F, 0.0F);
        var12.b();
        var12.c(0.0F, 1.0F, 0.0F);
        var12.a(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var12.a(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var12.a(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var12.a(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var12.a();
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    protected bwp a(zo var1) {
        return bvr.c;
    }
}

