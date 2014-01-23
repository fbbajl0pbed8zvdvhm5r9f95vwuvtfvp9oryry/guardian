import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bun extends bub {
    private static final bwp a = new bwp("textures/entity/spider_eyes.png");
    private static final bwp e = new bwp("textures/entity/spider/spider.png");

    public bun() {
        super(new blx(), 1.0F);
        this.a(new blx());
    }

    protected float b(yo var1) {
        return 180.0F;
    }

    protected int a(yo var1, int var2, float var3) {
        if (var2 != 0) {
            return 0;
        }

        this.a(a);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        if (var1.aq()) {
            GL11.glDepthMask(false);
        } else {
            GL11.glDepthMask(true);
        }

        char var4 = '\uf0f0';
        int var5 = var4 % 65536;
        int var6 = var4 / 65536;
        cbj.a(cbj.c, var5 / 1.0F, var6 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return 1;
    }

    protected bwp a(yo var1) {
        return e;
    }
}

