import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class buw extends bub {
    private static final bwp a = new bwp("textures/entity/wolf/wolf.png");
    private static final bwp e = new bwp("textures/entity/wolf/wolf_tame.png");
    private static final bwp f = new bwp("textures/entity/wolf/wolf_angry.png");
    private static final bwp g = new bwp("textures/entity/wolf/wolf_collar.png");

    public buw(bli var1, bli var2, float var3) {
        super(var1, var3);
        this.a(var2);
    }

    protected float a(wu var1, float var2) {
        return var1.ci();
    }

    protected int a(wu var1, int var2, float var3) {
        if (var2 == 0 && var1.ch()) {
            float var5 = var1.c(var3) * var1.o(var3);
            this.a(a);
            GL11.glColor3f(var5, var5, var5);
            return 1;
        } else if (var2 == 1 && var1.ca()) {
            this.a(g);
            int var4 = var1.ck();
            GL11.glColor3f(wo.br[var4][0], wo.br[var4][1], wo.br[var4][2]);
            return 1;
        } else {
            return 0;
        }
    }

    protected bwp a(wu var1) {
        if (var1.ca()) {
            return e;
        } else {
            return var1.cj() ? f : a;
        }
    }
}

