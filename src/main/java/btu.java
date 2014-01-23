import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class btu extends btf {
    private adm a;
    private int e;

    public btu(adm var1, int var2) {
        this.a = var1;
        this.e = var2;
    }

    public btu(adm var1) {
        this(var1, 0);
    }

    @Override
    public void a(ru var1, double var2, double var4, double var6, float var8, float var9) {
        qu var10 = this.a.b_(this.e);
        if (var10 != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4, (float)var6);
            GL11.glEnable(32826);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.b(var1);
            bpw var11 = bpw.a;
            if (var10 == aea.b("bottle_splash")) {
                int var12 = aex.a(((zy)var1).j(), false);
                float var13 = (var12 >> 16 & 0xFF) / 255.0F;
                float var14 = (var12 >> 8 & 0xFF) / 255.0F;
                float var15 = (var12 & 0xFF) / 255.0F;
                GL11.glColor3f(var13, var14, var15);
                GL11.glPushMatrix();
                this.a(var11, aea.b("overlay"));
                GL11.glPopMatrix();
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
            }

            this.a(var11, var10);
            GL11.glDisable(32826);
            GL11.glPopMatrix();
        }
    }

    @Override
    protected bwp a(ru var1) {
        return bvr.c;
    }

    private void a(bpw var1, qu var2) {
        float var3 = var2.c();
        float var4 = var2.d();
        float var5 = var2.e();
        float var6 = var2.f();
        float var7 = 1.0F;
        float var8 = 0.5F;
        float var9 = 0.25F;
        GL11.glRotatef(180.0F - this.b.j, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.b.k, 1.0F, 0.0F, 0.0F);
        var1.b();
        var1.c(0.0F, 1.0F, 0.0F);
        var1.a(0.0F - var8, 0.0F - var9, 0.0, var3, var6);
        var1.a(var7 - var8, 0.0F - var9, 0.0, var4, var6);
        var1.a(var7 - var8, var7 - var9, 0.0, var4, var5);
        var1.a(0.0F - var8, var7 - var9, 0.0, var3, var5);
        var1.a();
    }
}

