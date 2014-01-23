import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bse extends bsb {
    private static final bwp b = new bwp("textures/entity/chest/ender.png");
    private bkv c = new bkv();

    public void a(aqd var1, double var2, double var4, double var6, float var8) {
        int var9 = 0;
        if (var1.u()) {
            var9 = var1.v();
        }

        this.a(b);
        GL11.glPushMatrix();
        GL11.glEnable(32826);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        short var10 = 0;
        if (var9 == 2) {
            var10 = 180;
        }

        if (var9 == 3) {
            var10 = 0;
        }

        if (var9 == 4) {
            var10 = 90;
        }

        if (var9 == 5) {
            var10 = -90;
        }

        GL11.glRotatef(var10, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        float var11 = var1.f + (var1.a - var1.f) * var8;
        var11 = 1.0F - var11;
        var11 = 1.0F - var11 * var11 * var11;
        this.c.a.f = -(var11 * (float) Math.PI / 2.0F);
        this.c.a();
        GL11.glDisable(32826);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

