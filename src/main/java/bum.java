import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bum extends bub {
    private static final bwp a = new bwp("textures/entity/snowman.png");
    private blw e = (blw)this.h;

    public bum() {
        super(new blw(), 0.5F);
        this.a(this.e);
    }

    protected void a(wq var1, float var2) {
        super.c(var1, var2);
        ado var3 = new ado(ajz.aK, 1);
        if (var3.b() instanceof abs) {
            GL11.glPushMatrix();
            this.e.c.c(0.0625F);
            if (bqe.a(aju.a(var3.b()).b())) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, -0.34375F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, -var4);
            }

            this.b.f.a(var1, var3, 0);
            GL11.glPopMatrix();
        }
    }

    protected bwp a(wq var1) {
        return a;
    }
}

