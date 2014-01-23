import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buc extends bub {
    private static final bwp a = new bwp("textures/entity/cow/mooshroom.png");

    public buc(bli var1, float var2) {
        super(var1, var2);
    }

    public void a(wl var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(wl var1) {
        return a;
    }

    protected void a(wl var1, float var2) {
        super.c(var1, var2);
        if (!var1.g()) {
            this.a(bvr.b);
            GL11.glEnable(2884);
            GL11.glPushMatrix();
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.2F, 0.4F, 0.5F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            bqe.a.a(ajz.Q, 0, 1.0F);
            GL11.glTranslatef(0.1F, 0.0F, -0.6F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            bqe.a.a(ajz.Q, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            ((bln)this.h).a.c(0.0625F);
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, 0.75F, -0.2F);
            GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
            bqe.a.a(ajz.Q, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(2884);
        }
    }
}

