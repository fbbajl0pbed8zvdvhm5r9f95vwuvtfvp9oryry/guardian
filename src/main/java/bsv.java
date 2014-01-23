import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsv extends btf {
    private static final bwp e = new bwp("textures/entity/boat.png");
    protected bli a;

    public bsv() {
        this.c = 0.5F;
        this.a = new bkt();
    }

    public void a(xh var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        float var10 = var1.f() - var9;
        float var11 = var1.e() - var9;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var10 > 0.0F) {
            GL11.glRotatef(py.a(var10) * var10 * var11 / 10.0F * var1.g(), 1.0F, 0.0F, 0.0F);
        }

        float var12 = 0.75F;
        GL11.glScalef(var12, var12, var12);
        GL11.glScalef(1.0F / var12, 1.0F / var12, 1.0F / var12);
        this.b(var1);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        this.a.a(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    protected bwp a(xh var1) {
        return e;
    }
}

