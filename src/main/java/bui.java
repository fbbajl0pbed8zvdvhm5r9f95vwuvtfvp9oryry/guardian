import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bui extends bub {
    private static final bwp a = new bwp("textures/entity/sheep/sheep_fur.png");
    private static final bwp e = new bwp("textures/entity/sheep/sheep.png");

    public bui(bli var1, bli var2, float var3) {
        super(var1, var3);
        this.a(var2);
    }

    protected int a(wo var1, int var2, float var3) {
        if (var2 == 0 && !var1.cb()) {
            this.a(a);
            if (var1.bI() && "jeb_".equals(var1.bH())) {
                byte var9 = 25;
                int var5 = var1.aa / 25 + var1.A();
                int var6 = var5 % wo.br.length;
                int var7 = (var5 + 1) % wo.br.length;
                float var8 = (var1.aa % 25 + var3) / 25.0F;
                GL11.glColor3f(
                    wo.br[var6][0] * (1.0F - var8) + wo.br[var7][0] * var8,
                    wo.br[var6][1] * (1.0F - var8) + wo.br[var7][1] * var8,
                    wo.br[var6][2] * (1.0F - var8) + wo.br[var7][2] * var8
                );
            } else {
                int var4 = var1.ca();
                GL11.glColor3f(wo.br[var4][0], wo.br[var4][1], wo.br[var4][2]);
            }

            return 1;
        } else {
            return 0;
        }
    }

    protected bwp a(wo var1) {
        return e;
    }
}

