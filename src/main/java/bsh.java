import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsh extends bsb {
    private static final bwp b = new bwp("textures/entity/sign.png");
    private final blq c = new blq();

    public void a(aqm var1, double var2, double var4, double var6, float var8) {
        aju var9 = var1.x();
        GL11.glPushMatrix();
        float var10 = 0.6666667F;
        if (var9 == ajz.an) {
            GL11.glTranslatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            float var11 = var1.v() * 360 / 16.0F;
            GL11.glRotatef(-var11, 0.0F, 1.0F, 0.0F);
            this.c.b.j = true;
        } else {
            int var16 = var1.v();
            float var12 = 0.0F;
            if (var16 == 2) {
                var12 = 180.0F;
            }

            if (var16 == 4) {
                var12 = 90.0F;
            }

            if (var16 == 5) {
                var12 = -90.0F;
            }

            GL11.glTranslatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            GL11.glRotatef(-var12, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
            this.c.b.j = false;
        }

        this.a(b);
        GL11.glPushMatrix();
        GL11.glScalef(var10, -var10, -var10);
        this.c.a();
        GL11.glPopMatrix();
        bdc var17 = this.b();
        float var18 = 0.016666668F * var10;
        GL11.glTranslatef(0.0F, 0.5F * var10, 0.07F * var10);
        GL11.glScalef(var18, -var18, var18);
        GL11.glNormal3f(0.0F, 0.0F, -1.0F * var18);
        GL11.glDepthMask(false);
        byte var13 = 0;

        for (int var14 = 0; var14 < var1.a.length; var14++) {
            String var15 = var1.a[var14];
            if (var14 == var1.f) {
                var15 = "> " + var15 + " <";
                var17.b(var15, -var17.a(var15) / 2, var14 * 10 - var1.a.length * 5, var13);
            } else {
                var17.b(var15, -var17.a(var15) / 2, var14 * 10 - var1.a.length * 5, var13);
            }
        }

        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

