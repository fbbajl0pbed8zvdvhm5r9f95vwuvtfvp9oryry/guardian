import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bst extends bub {
    private static final bwp a = new bwp("textures/entity/bat.png");
    private int e = ((bkr)this.h).a();

    public bst() {
        super(new bkr(), 0.25F);
    }

    public void a(wd var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((bkr)this.h).a();
        if (var10 != this.e) {
            this.e = var10;
            this.h = new bkr();
        }

        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(wd var1) {
        return a;
    }

    protected void a(wd var1, float var2) {
        GL11.glScalef(0.35F, 0.35F, 0.35F);
    }

    protected void a(wd var1, float var2, float var3, float var4) {
        if (!var1.bQ()) {
            GL11.glTranslatef(0.0F, py.b(var2 * 0.3F) * 0.1F, 0.0F);
        } else {
            GL11.glTranslatef(0.0F, -0.1F, 0.0F);
        }

        super.a(var1, var2, var3, var4);
    }
}

