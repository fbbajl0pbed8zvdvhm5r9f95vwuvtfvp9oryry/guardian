import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bus extends bub {
    private static final bwp e = new bwp("textures/entity/villager/villager.png");
    private static final bwp f = new bwp("textures/entity/villager/farmer.png");
    private static final bwp g = new bwp("textures/entity/villager/librarian.png");
    private static final bwp j = new bwp("textures/entity/villager/priest.png");
    private static final bwp k = new bwp("textures/entity/villager/smith.png");
    private static final bwp l = new bwp("textures/entity/villager/butcher.png");
    protected bmb a = (bmb)this.h;

    public bus() {
        super(new bmb(0.0F), 0.5F);
    }

    protected int a(yw var1, int var2, float var3) {
        return 0;
    }

    public void a(yw var1, double var2, double var4, double var6, float var8, float var9) {
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(yw var1) {
        switch (var1.ca()) {
            case 0:
                return f;
            case 1:
                return g;
            case 2:
                return j;
            case 3:
                return k;
            case 4:
                return l;
            default:
                return e;
        }
    }

    protected void a(yw var1, float var2) {
        float var3 = 0.9375F;
        if (var1.d() < 0) {
            var3 = (float)(var3 * 0.5);
            this.c = 0.25F;
        } else {
            this.c = 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

